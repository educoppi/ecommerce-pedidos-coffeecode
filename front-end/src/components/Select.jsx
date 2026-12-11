import './Input.css'

/* Mesmo visual do Input, para campos de seleção. */
export default function Select({ label, id, value, onChange, children, ...props }) {
  return (
    <div className="input-wrapper">
      <label htmlFor={id} className="input-label">
        {label}
      </label>
      <select id={id} value={value} onChange={onChange} className="input-field" {...props}>
        {children}
      </select>
    </div>
  );
}
