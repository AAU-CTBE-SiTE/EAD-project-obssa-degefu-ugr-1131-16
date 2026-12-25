package com.restaurant.customer_service.service;

import com.restaurant.customer_service.dto.AddressRequest;
import com.restaurant.customer_service.dto.AddressResponse;
import com.restaurant.customer_service.entity.SavedAddress;
import com.restaurant.customer_service.exception.ResourceNotFoundException;
import com.restaurant.customer_service.repository.SavedAddressRepository;
import com.restaurant.customer_service.security.JwtUsers;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SavedAddressService {

    private final SavedAddressRepository savedAddressRepository;

    public SavedAddressService(SavedAddressRepository savedAddressRepository) {
        this.savedAddressRepository = savedAddressRepository;
    }

    public List<AddressResponse> list(Jwt jwt) {
        return savedAddressRepository.findByUserIdOrderByIdAsc(JwtUsers.userId(jwt)).stream()
                .map(AddressResponse::from)
                .toList();
    }

    @Transactional
    public AddressResponse create(Jwt jwt, AddressRequest request) {
        Long userId = JwtUsers.userId(jwt);
        boolean firstAddress = savedAddressRepository.countByUserId(userId) == 0;
        boolean makeDefault = firstAddress || Boolean.TRUE.equals(request.defaultAddress());
        if (makeDefault) {
            savedAddressRepository.clearDefaultForUser(userId);
        }

        SavedAddress address = new SavedAddress();
        address.setUserId(userId);
        apply(address, request, makeDefault);
        return AddressResponse.from(savedAddressRepository.save(address));
    }

    @Transactional
    public AddressResponse update(Jwt jwt, Long addressId, AddressRequest request) {
        Long userId = JwtUsers.userId(jwt);
        SavedAddress address = getOwned(addressId, userId);
        boolean makeDefault = Boolean.TRUE.equals(request.defaultAddress()) || address.isDefaultAddress();
        if (Boolean.TRUE.equals(request.defaultAddress())) {
            savedAddressRepository.clearDefaultForUser(userId);
        }
        apply(address, request, makeDefault);
        return AddressResponse.from(address);
    }

    @Transactional
    public void delete(Jwt jwt, Long addressId) {
        Long userId = JwtUsers.userId(jwt);
        SavedAddress address = getOwned(addressId, userId);
        boolean wasDefault = address.isDefaultAddress();
        savedAddressRepository.delete(address);
        savedAddressRepository.flush();
        if (wasDefault) {
            savedAddressRepository.findByUserIdOrderByIdAsc(userId).stream()
                    .findFirst()
                    .ifPresent(next -> next.setDefaultAddress(true));
        }
    }

    private SavedAddress getOwned(Long addressId, Long userId) {
        return savedAddressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address " + addressId + " was not found"));
    }

    private void apply(SavedAddress address, AddressRequest request, boolean defaultAddress) {
        address.setLabel(request.label().trim());
        address.setStreetAddress(request.streetAddress().trim());
        address.setSubCity(request.subCity().trim());
        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setDefaultAddress(defaultAddress);
    }
}
