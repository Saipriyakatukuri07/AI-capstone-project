interface Props {
  title: string
  quantity: number
  onChange: (quantity: number) => void
  onRemove: () => void
}

const MAX_QUANTITY = 20

export default function QuantityStepper({ title, quantity, onChange, onRemove }: Props) {
  return (
    <div className="quantity-stepper">
      <span className="quantity-value" aria-label={`Quantity of ${title}`}>
        {quantity}
      </span>
      <button
        type="button"
        aria-label={`Decrease quantity of ${title}`}
        disabled={quantity <= 1}
        onClick={() => onChange(quantity - 1)}
      >
        −
      </button>
      <button
        type="button"
        aria-label={`Increase quantity of ${title}`}
        disabled={quantity >= MAX_QUANTITY}
        onClick={() => onChange(quantity + 1)}
      >
        +
      </button>
      <button type="button" className="link-button" onClick={onRemove}>
        Remove
      </button>
    </div>
  )
}
