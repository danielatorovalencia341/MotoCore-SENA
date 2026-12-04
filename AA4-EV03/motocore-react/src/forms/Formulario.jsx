import React,{useState} from 'react';
export default function Formulario({fields,initial={},onSave,onCancel}) {
 const [values,setValues]=useState(initial);
 return <form onSubmit={e=>{e.preventDefault();onSave(values)}}>{fields.map(([key,label,type='text'])=><label key={key}>{label}<input required type={type} min={type==='number'?0:undefined} value={values[key]??''} onChange={e=>setValues({...values,[key]:e.target.value})}/></label>)}<button type="submit">Guardar</button><button type="button" onClick={onCancel}>Cancelar</button></form>
}
