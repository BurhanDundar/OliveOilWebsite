interface FilterOption {
  value: string
  label: string
  checked: boolean
  disabled?: boolean
}

interface FilterGroupProps {
  title: string
  options: FilterOption[]
  onToggle: (value: string) => void
}

export const FilterGroup = ({ title, options, onToggle }: FilterGroupProps) => (
  <fieldset className="filter-group">
    <legend className="filter-group__title">{title}</legend>
    {options.map((option) => (
      <label key={option.value} className="filter-group__option">
        <input
          type="checkbox"
          checked={option.checked}
          disabled={option.disabled}
          onChange={() => onToggle(option.value)}
        />
        <span>{option.label}</span>
      </label>
    ))}
  </fieldset>
)
