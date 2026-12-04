import React, { useState } from 'react';

// Formulario compartido por los módulos de gestión.
export default function Formulario({ fields, initial = {}, onSave, onCancel }) {
  const [values, setValues] = useState(initial);

  function handleSubmit(event) {
    event.preventDefault();
    // Eliminar espacios accidentales antes de guardar.
    const clean = Object.fromEntries(Object.entries(values).map(
      ([key, value]) => [key, typeof value === 'string' ? (['placa','moto'].includes(key) ? value.trim().toUpperCase() : value.trim()) : value]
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
            min={key === 'anio' ? 1900 : key === 'cilindraje' ? 1 : type === 'number' ? 0 : undefined}
            max={key === 'anio' ? new Date().getFullYear() + 1 : undefined}
            step={type === 'number' ? (['valor','costo','distancia'].includes(key) ? '0.01' : '1') : undefined}
            pattern={key === 'placa' || key === 'moto' ? '[A-Za-z]{3}[0-9]{2}[A-Za-z0-9]' : type === 'text' ? '.*\\S.*' : undefined}
            title={key === 'placa' || key === 'moto' ? 'Formato de placa colombiana: ABC12D o ABC123' : undefined}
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
