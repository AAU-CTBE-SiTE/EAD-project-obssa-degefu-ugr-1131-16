package com.restaurant.order_service.service;

import com.restaurant.order_service.client.BranchClientResponse;
import com.restaurant.order_service.client.BranchMenuItemClientResponse;
import com.restaurant.order_service.client.CustomerClient;
import com.restaurant.order_service.client.RestaurantClient;
import com.restaurant.order_service.client.SavedAddressClientResponse;
import com.restaurant.order_service.dto.DeliveryAddressRequest;
import com.restaurant.order_service.dto.OrderItemRequest;
import com.restaurant.order_service.dto.OrderResponse;
import com.restaurant.order_service.dto.PlaceOrderRequest;
import com.restaurant.order_service.dto.PlaceOrderResult;
import com.restaurant.order_service.entity.Order;
import com.restaurant.order_service.entity.Order.FulfillmentType;
import com.restaurant.order_service.entity.Order.PaymentStatus;
import com.restaurant.order_service.entity.Order.Status;
import com.restaurant.order_service.entity.OrderItem;
import com.restaurant.order_service.exception.BadRequestException;
import com.restaurant.order_service.exception.ConflictException;
import com.restaurant.order_service.repository.OrderRepository;
import com.restaurant.order_service.security.AccessTokenResolver;
import com.restaurant.order_service.security.JwtUsers;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderPlacementService {

    private static final ZoneId ADDIS_ABABA = ZoneId.of("Africa/Addis_Ababa");

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final CustomerClient customerClient;
    private final AccessTokenResolver accessTokenResolver;
    private final IdempotencySupport idempotencySupport;
    private final OrderPlacementWriter orderPlacementWriter;
    private final BigDecimal deliveryFee;

    public OrderPlacementService(
            OrderRepository orderRepository,
            RestaurantClient restaurantClient,
            CustomerClient customerClient,
            AccessTokenResolver accessTokenResolver,
            IdempotencySupport idempotencySupport,
            OrderPlacementWriter orderPlacementWriter,
            @Value("${order.delivery-fee}") BigDecimal deliveryFee
    ) {
        this.orderRepository = orderRepository;
        this.restaurantClient = restaurantClient;
        this.customerClient = customerClient;
        this.accessTokenResolver = accessTokenResolver;
        this.idempotencySupport = idempotencySupport;
        this.orderPlacementWriter = orderPlacementWriter;
        this.deliveryFee = deliveryFee.setScale(2, RoundingMode.HALF_UP);
    }

    public PlaceOrderResult place(Jwt jwt, PlaceOrderRequest request, String idempotencyKeyHeader) {
        Long customerUserId = JwtUsers.userId(jwt);
        String idempotencyKey = idempotencySupport.requireKey(idempotencyKeyHeader);
        String requestHash = idempotencySupport.hashRequest(request);

        var existing = orderRepository.findByCustomerUserIdAndIdempotencyKeyWithItems(customerUserId, idempotencyKey);
        if (existing.isPresent()) {
            return replayOrConflict(existing.get(), requestHash);
        }

        BranchClientResponse branch = restaurantClient.getBranch(request.branchId());
        validateBranch(branch, request.fulfillmentType());
        validateItems(request.items());

        Map<Long, BranchMenuItemClientResponse> menuByFoodItemId = restaurantClient.getBranchMenu(branch.branchId())
                .stream()
                .collect(Collectors.toMap(BranchMenuItemClientResponse::foodItemId, Function.identity()));

        Order order = new Order();
        order.setCustomerUserId(customerUserId);
        order.setBranchId(branch.branchId());
        order.setFulfillmentType(request.fulfillmentType());
        order.setStatus(Status.PENDING);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        applyDeliveryDetails(order, request);

        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (OrderItemRequest itemRequest : request.items()) {
            BranchMenuItemClientResponse menuItem = menuByFoodItemId.get(itemRequest.foodItemId());
            if (menuItem == null) {
                throw new ConflictException("Food item " + itemRequest.foodItemId() + " is not on the menu for branch " + branch.branchId());
            }
            if (!menuItem.available()) {
                throw new ConflictException("Food item " + itemRequest.foodItemId() + " is currently unavailable at branch " + branch.branchId());
            }

            BigDecimal unitPrice = menuItem.price().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity())).setScale(2, RoundingMode.HALF_UP);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setFoodItemId(menuItem.foodItemId());
            item.setSku(menuItem.sku());
            item.setName(menuItem.name());
            item.setUnitPrice(unitPrice);
            item.setQuantity(itemRequest.quantity());
            item.setLineTotal(lineTotal);
            order.getItems().add(item);
            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal fee = request.fulfillmentType() == FulfillmentType.DELIVERY
                ? deliveryFee
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        order.setSubtotal(subtotal);
        order.setDeliveryFee(fee);
        order.setTotal(subtotal.add(fee));
        order.setIdempotencyKey(idempotencyKey);
        order.setIdempotencyRequestHash(requestHash);

        try {
            return orderPlacementWriter.saveNew(order);
        } catch (DataIntegrityViolationException exception) {
            Order raced = orderRepository.findByCustomerUserIdAndIdempotencyKeyWithItems(customerUserId, idempotencyKey)
                    .orElseThrow(() -> exception);
            return replayOrConflict(raced, requestHash);
        }
    }

    private PlaceOrderResult replayOrConflict(Order order, String requestHash) {
        if (!requestHash.equals(order.getIdempotencyRequestHash())) {
            throw new ConflictException("Idempotency-Key was already used with a different request");
        }
        return new PlaceOrderResult(OrderResponse.from(order), false);
    }

    private void validateBranch(BranchClientResponse branch, FulfillmentType fulfillmentType) {
        if (!branch.active()) {
            throw new ConflictException("Branch " + branch.branchId() + " is not accepting orders");
        }
        LocalTime now = LocalTime.now(ADDIS_ABABA);
        if (now.isBefore(branch.openTime()) || !now.isBefore(branch.closeTime())) {
            throw new ConflictException("Branch " + branch.branchId() + " is closed");
        }
        if (fulfillmentType == FulfillmentType.DELIVERY && !branch.deliveryEnabled()) {
            throw new ConflictException("Branch " + branch.branchId() + " does not offer delivery");
        }
    }

    private void validateItems(List<OrderItemRequest> items) {
        Set<Long> foodItemIds = new HashSet<>();
        for (OrderItemRequest item : items) {
            if (!foodItemIds.add(item.foodItemId())) {
                throw new BadRequestException("Food item " + item.foodItemId() + " is listed more than once");
            }
        }
    }

    private void applyDeliveryDetails(Order order, PlaceOrderRequest request) {
        if (request.fulfillmentType() == FulfillmentType.PICKUP) {
            if (request.savedAddressId() != null || request.deliveryAddress() != null) {
                throw new BadRequestException("Pickup orders cannot include a delivery address");
            }
            return;
        }

        boolean hasSavedAddress = request.savedAddressId() != null;
        boolean hasInlineAddress = request.deliveryAddress() != null;
        if (hasSavedAddress == hasInlineAddress) {
            throw new BadRequestException("Delivery orders need either a saved address id or a one-time delivery address");
        }

        if (hasSavedAddress) {
            SavedAddressClientResponse address = customerClient.getSavedAddress(
                    accessTokenResolver.currentToken(),
                    request.savedAddressId()
            );
            order.setSavedAddressId(address.id());
            order.setDeliveryStreetAddress(address.streetAddress());
            order.setDeliverySubCity(address.subCity());
            order.setDeliveryLatitude(address.latitude());
            order.setDeliveryLongitude(address.longitude());
            return;
        }

        DeliveryAddressRequest address = request.deliveryAddress();
        order.setDeliveryStreetAddress(address.streetAddress().trim());
        order.setDeliverySubCity(address.subCity().trim());
        order.setDeliveryLatitude(address.latitude());
        order.setDeliveryLongitude(address.longitude());
    }
}
