import { chromium } from 'playwright';
import assert from 'node:assert/strict';
import {mkdir} from 'node:fs/promises';
await mkdir('capturas',{recursive:true});
const browser=await chromium.launch({headless:true});
try {
 const page=await browser.newPage({viewport:{width:390,height:844}});
 await page.goto('http://localhost:4173');
 await page.screenshot({path:'capturas/login.png',fullPage:true});
 await page.getByLabel('Correo electrónico').fill('demo@example.com');
 await page.getByLabel('Contraseña').fill('demo123');
 await page.getByRole('button',{name:'Ingresar'}).click();
 await page.getByRole('heading',{name:'Panel de control'}).waitFor();
 await page.screenshot({path:'capturas/dashboard.png',fullPage:true});
 for(const name of ['Motocicletas','Mantenimientos','Gastos','Viajes','Alertas','Proveedores']){
  await page.getByRole('button',{name,exact:true}).click();
  await page.getByRole('heading',{name,exact:true}).waitFor();
  await page.getByRole('button',{name:'Nuevo registro'}).click();
  const inputs=page.locator('form input');
  for(let i=0;i<await inputs.count();i++){
   const input=inputs.nth(i),type=await input.getAttribute('type');
   const label=await input.locator('..').innerText();
   const examples={'Marca':'Yamaha','Modelo':'FZ 2.0','Placa':'ABC12D','Placa de motocicleta':'ABC12D','Año':'2024','Cilindraje (cc)':'149','Kilometraje':'12500','Tipo':'Cambio de aceite','Descripción':name==='Gastos'?'Tanqueo de gasolina':'Cambio de aceite y revisión general','Costo COP':'65000','Notas':'Revisar en el próximo servicio','Categoría':'Combustible','Valor COP':'35000','Origen':'Santa Rosa de Cabal','Destino':'Pereira','Distancia (km)':'28','Recordatorio':'Próximo cambio de aceite','Kilometraje objetivo':'15000','Nombre':'Taller Moto Centro (demo)','Servicio':'Mantenimiento preventivo','Dirección':'Sector centro','Contacto adicional':'Recepción del taller'};
   await input.fill(examples[label.trim()] ?? (type==='number'?'100':type==='date'?'2026-12-04':type==='tel'?'3000000000':'Registro de demostración'));
  }
  await page.getByRole('button',{name:'Guardar'}).click();
  await page.getByRole('button',{name:'Editar'}).waitFor();
  await page.screenshot({path:'capturas/'+name+'.png',fullPage:true});
  await page.getByRole('button',{name:'Editar'}).click();
  const editInput=page.locator('form input').first();
  const editLabel=await editInput.locator('..').innerText();
  const edited=editLabel.includes('Placa')?'XYZ34E':name==='Motocicletas'?'Honda':'Taller Moto Centro - actualizado';
  await editInput.fill(edited);
  await page.getByRole('button',{name:'Guardar'}).click();
  await page.getByText(edited,{exact:false}).first().waitFor();
  await page.getByRole('button',{name:'Eliminar'}).click();
  await page.getByRole('button',{name:'Confirmar'}).click();
  await page.getByText('No hay registros todavía.').waitFor();
 }
 assert.equal(await page.evaluate(()=>Object.values(JSON.parse(localStorage.getItem('motocore-v1'))).every(a=>a.length===0)),true);
 await page.setViewportSize({width:1440,height:900});
 await page.getByRole('button',{name:'Dashboard',exact:true}).click();
 await page.screenshot({path:'capturas/dashboard-escritorio.png',fullPage:true});
 console.log('Pruebas de navegación y CRUD completadas');
} finally {await browser.close()}
