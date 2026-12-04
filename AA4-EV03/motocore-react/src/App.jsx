import React,{useState,useEffect} from 'react';
import {Header,Navbar,Footer,Notificacion,Loading} from './components/Layout.jsx';
import Login from './pages/Login.jsx';
import Registro from './pages/Registro.jsx';
import Dashboard from './pages/Dashboard.jsx';
const schemas={
 Motocicletas:[['marca','Marca'],['modelo','Modelo'],['placa','Placa'],['anio','Año','number'],['cilindraje','Cilindraje (cc)','number'],['km','Kilometraje','number']],
 Mantenimientos:[['moto','Placa de motocicleta'],['tipo','Tipo'],['fecha','Fecha','date'],['km','Kilometraje','number'],['descripcion','Descripción'],['costo','Costo COP','number'],['notas','Notas']],
 Gastos:[['moto','Placa de motocicleta'],['categoria','Categoría'],['fecha','Fecha','date'],['valor','Valor COP','number'],['descripcion','Descripción']],
 Viajes:[['moto','Placa de motocicleta'],['fecha','Fecha','date'],['origen','Origen'],['destino','Destino'],['distancia','Distancia (km)','number'],['notas','Notas']],
 Alertas:[['moto','Placa de motocicleta'],['mensaje','Recordatorio'],['fecha','Fecha','date'],['km','Kilometraje objetivo','number']],
 Proveedores:[['nombre','Nombre'],['servicio','Servicio'],['telefono','Teléfono','tel'],['direccion','Dirección'],['contacto','Contacto adicional']]
};
export default function App(){
 const [email,setEmail]=useState('');const [page,setPage]=useState('Dashboard');const [notice,setNotice]=useState('');const [ready,setReady]=useState(false);
 const [data,setData]=useState(()=>{try{return JSON.parse(localStorage.getItem('motocore-v1'))||{}}catch{return {}}});
 // Persistencia provisional para la evidencia de front-end.
 useEffect(()=>{setReady(true)},[]);
 useEffect(()=>{try{localStorage.setItem('motocore-v1',JSON.stringify(data))}catch{setNotice('No se pudo guardar en el dispositivo')}},[data]);
 if(!ready)return <Loading/>;
 if(!email)return <Login onLogin={setEmail}/>;
 return <><Header onLogout={()=>{setEmail('');setPage('Dashboard')}}/><Navbar pages={['Dashboard',...Object.keys(schemas)]} current={page} onNavigate={p=>{setPage(p);setNotice('')}}/><main><Notificacion message={notice}/>{page==='Dashboard'?<Dashboard data={data} email={email}/>:<Registro key={page} title={page} fields={schemas[page]} items={data[page]||[]} onChange={items=>setData(prev=>({...prev,[page]:items}))} onNotice={setNotice}/>}</main><Footer/></>
}
