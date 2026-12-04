import React, { useState } from 'react';

// Formulario compartido por los módulos de gestión.
export default function Formulario({ fields, initial = {}, onSave, onCancel }) {
  const [values, setValues] = useState(initial);

  function handleSubmit(event) {
    event.preventDefault();
    // Eliminar espacios accidentales antes de guardar.
    const clean = Object.fromEntries(Object.entries(values).map(
      ([key, value]) => [key, typeof value === 'string' ? value.trim() : value]
    ));
    onSave(clean);
  }

  return (
    <form onSubmit={handleSubmit}>
      {fields.map(([key, label, type = 'text']) => (
        <label key={key}>
          {label}
          <input
            required
            type={type}
            min={type === 'number' ? 0 : undefined}
            pattern={type === 'text' ? '.*\\S.*' : undefined}
            value={values[key] ?? ''}
            onChange={event => setValues(previous => ({
              ...previous, [key]: event.target.value
            }))}
          />
        </label>
      ))}
      <button type="submit">Guardar</button>
      <button type="button" onClick={onCancel}>Cancelar</button>
    </form>
  );
}
