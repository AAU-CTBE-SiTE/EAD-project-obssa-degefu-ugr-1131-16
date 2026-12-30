"use client";

export function QuantityStepper({
  quantity,
  onChange,
}: {
  quantity: number;
  onChange: (quantity: number) => void;
}) {
  return (
    <div className="qty-stepper">
      <button type="button" aria-label="Decrease quantity" onClick={() => onChange(quantity - 1)}>
        −
      </button>
      <span className="min-w-4 text-center text-sm">{quantity}</span>
      <button type="button" aria-label="Increase quantity" onClick={() => onChange(quantity + 1)}>
        +
      </button>
    </div>
  );
}
