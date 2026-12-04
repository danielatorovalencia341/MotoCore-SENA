const {chromium}=require('playwright');
const fs=require('fs');
const assert=require('node:assert/strict');
(async()=>{
 fs.mkdirSync('evidencias',{recursive:true});
 const browser=await chromium.launch({args:['--no-sandbox']});
 const context=await browser.newContext({viewport:{width:1000,height:1000},recordVideo:{dir:'evidencias',size:{width:1000,height:1000}}});
 const p=await context.newPage();
 const results=[];
 async function capture(id,description){await p.screenshot({path:'evidencias/'+id+'.png',fullPage:true});results.push({id,description,result:'Aprobado'});await p.waitForTimeout(1800);}
 async function fill(brand,model,plate,mileage){await p.locator('#brand').fill(brand);await p.locator('#model').fill(model);await p.locator('#plate').fill(plate);await p.locator('#mileage').fill(mileage);}
 async function save(){await p.getByRole('button',{name:'Guardar motocicleta'}).click();}
 await p.goto('http://localhost:8080/motorcycles');
 await p.getByRole('heading',{name:'Mis motos'}).waitFor();
 await capture('CP01','Consulta inicial');
 await fill('Yamaha','FZ','ABC123','100');await save();await p.locator('article').filter({hasText:'ABC123'}).waitFor();await capture('CP02','Registro correcto');
 await p.getByRole('link',{name:'Editar'}).click();await p.locator('#mileage').fill('200');await save();await p.locator('article').filter({hasText:'200 km'}).waitFor();await capture('CP03','Edición');
 await fill('Honda','CB','ABC123','10');await save();await p.getByText('La placa ya está registrada').waitFor();await capture('CP04','Placa duplicada');
 await p.goto('http://localhost:8080/motorcycles');await fill('Honda','CB','XYZ123','-1');await save();assert.equal(await p.locator('#mileage').evaluate(e=>e.validity.rangeUnderflow),true);await capture('CP05','Kilometraje negativo bloqueado');
 await p.goto('http://localhost:8080/motorcycles');p.once('dialog',d=>d.accept());await p.getByRole('button',{name:'Eliminar'}).click();await p.getByText('Aún no tienes motocicletas registradas.').waitFor();await capture('CP06','Eliminación');
 await fill('','CB','XYZ123','10');await save();assert.equal(await p.locator('#brand').evaluate(e=>e.validity.valueMissing),true);await capture('CP07','Marca obligatoria');
 await fill('Honda','CB','A@!','10');await save();await p.locator('small').filter({hasText:/debe coincidir|must match/}).waitFor();await capture('CP08','Placa con caracteres inválidos');
 await p.goto('http://localhost:8080/motorcycles');await fill('A'.repeat(81),'CB','XYZ123','10');assert.equal((await p.locator('#brand').inputValue()).length,80);await capture('CP09','Longitud máxima de marca');
 await p.locator('#mileage').fill('');await p.locator('#mileage').pressSequentially('abc');assert.equal(await p.locator('#mileage').inputValue(),'');await save();await capture('CP10','Entrada no numérica bloqueada');
 await fill('Honda','CB','XYZ123','0');await save();await p.locator('article').filter({hasText:'0 km'}).waitFor();await capture('CP11','Kilometraje cero aceptado');
 const video=p.video();await context.close();await video.saveAs('evidencias/demostracion.webm');await browser.close();
 fs.writeFileSync('evidencias/resultados.json',JSON.stringify(results,null,2));
})().catch(e=>{console.error(e);process.exit(1)});
