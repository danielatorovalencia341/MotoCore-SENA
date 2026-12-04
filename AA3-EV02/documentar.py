import json, pathlib
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
p=pathlib.Path('evidencias')
r=json.loads((p/'resultados.json').read_text())
assert len(r)==11 and all(x['result']=='Aprobado' for x in r)
d=Document()
s=d.sections[0]
s.page_width=Inches(8.5);s.page_height=Inches(11)
s.top_margin=s.bottom_margin=s.left_margin=s.right_margin=Inches(1)
for name in ['Normal','Heading 1','Heading 2']:
 st=d.styles[name];st.font.name='Times New Roman';st.font.size=Pt(12);st.font.color.rgb=RGBColor(0,0,0)
 st.paragraph_format.line_spacing=2
 st.paragraph_format.space_after=Pt(0)
h=s.header.paragraphs[0];h.alignment=WD_ALIGN_PARAGRAPH.RIGHT
f=OxmlElement('w:fldSimple');f.set(qn('w:instr'),'PAGE');h._p.append(f)
def center(t,b=False):
 a=d.add_paragraph();a.alignment=WD_ALIGN_PARAGRAPH.CENTER;a.add_run(t).bold=b
for i in range(3):d.add_paragraph()
center('Módulos de software stand-alone, web y móvil codificados y probados',True)
center('MotoCore: pruebas del módulo de motocicletas')
center('GA7-220501096-AA3-EV02')
d.add_paragraph()
center('Daniela Toro Valencia')
center('Servicio Nacional de Aprendizaje (SENA)')
center('Análisis y Desarrollo de Software')
center('2026')
d.add_page_break()
d.add_heading('Introducción',1)
d.add_paragraph('MotoCore es un proyecto orientado a la gestión de motocicletas. Este informe verifica el módulo web desarrollado en la evidencia AA3-EV01 mediante operaciones de consulta, registro, modificación y eliminación, además de las restricciones de entrada. Se utilizaron datos ficticios y una base de datos temporal para evitar afectar información real.')
d.add_heading('Objetivo general',1)
d.add_paragraph('Verificar el funcionamiento del módulo de motocicletas mediante pruebas reproducibles de sus operaciones y validaciones, documentando los resultados con capturas reales.')
d.add_heading('Metodología y alcance',1)
d.add_paragraph('Se ejecutaron pruebas automatizadas con Playwright y Chromium sobre la aplicación Spring Boot, con Java 17 y H2. Se verificaron las funciones de consulta y registro (RF-05 y RF-06), así como edición y eliminación disponibles en el módulo. Las fechas no aplican porque el formulario no contiene campos de fecha. Las pruebas de interfaz no equivalen a una auditoría integral de seguridad.')
d.add_heading('Resultados consolidados',1)
d.add_paragraph('Tabla 1').runs[0].bold=True
d.add_paragraph('Resumen de ejecución').runs[0].italic=True
t=d.add_table(rows=1,cols=3);t.style='Light Shading Accent 1'
for c,v in zip(t.rows[0].cells,['Caso','Validación','Resultado']):c.text=v
for x in r:
 for c,v in zip(t.add_row().cells,[x['id'],x['description'],x['result']]):c.text=v
cases=[
('Consultar motocicletas','Abrir el listado sin registros','La interfaz de consulta se carga.','Se verificó la carga del encabezado del módulo.'),
('Registrar motocicleta','Yamaha, FZ, ABC123, 100 km','El registro aparece en el listado.','Se encontró la placa ABC123 en una tarjeta.'),
('Editar motocicleta','Cambiar kilometraje a 200','La tarjeta muestra 200 km.','Se encontró la tarjeta actualizada.'),
('Evitar duplicados','Honda, CB, ABC123, 10 km','Se rechaza la placa repetida.','Se mostró el mensaje de placa ya registrada.'),
('Validar kilometraje negativo','Honda, CB, XYZ123, -1','El navegador bloquea el valor inferior a cero.','Se comprobó la restricción rangeUnderflow.'),
('Eliminar motocicleta','Confirmar eliminación de ABC123','El listado queda vacío.','Se verificó el mensaje de ausencia de motocicletas.'),
('Validar campo obligatorio','Marca vacía, CB, XYZ123, 10','El navegador impide el envío.','Se comprobó la restricción valueMissing.'),
('Validar caracteres de placa','Honda, CB, A@!, 10','Se rechaza la placa inválida.','Se detectó el mensaje de validación del patrón.'),
('Validar longitud de texto','Marca de 81 caracteres A','El campo admite máximo 80 caracteres.','Se comprobó una longitud efectiva de 80.'),
('Validar entrada numérica','Escribir abc en kilometraje','El campo no admite letras.','Se comprobó que el campo permaneció vacío.'),
('Aceptar kilometraje cero','Honda, CB, XYZ123, 0','El registro aparece con 0 km.','Se encontró una tarjeta con 0 km.')]
for i,(x,case) in enumerate(zip(r,cases),1):
 d.add_page_break();d.add_heading(x['id']+' — '+case[0],1)
 for label,value in zip(['Datos y acción','Resultado esperado','Resultado obtenido'],case[1:]):
  a=d.add_paragraph();a.add_run(label+': ').bold=True;a.add_run(value)
 d.add_paragraph('Figura '+str(i)).runs[0].bold=True
 d.add_paragraph(case[0]).runs[0].italic=True
 d.add_picture(str(p/(x['id']+'.png')),width=Inches(4.65))
 d.paragraphs[-1].alignment=WD_ALIGN_PARAGRAPH.CENTER
 d.add_paragraph('Nota. Captura de la aplicación durante la ejecución automatizada. Resultado: aprobado.')
d.add_page_break();d.add_heading('Conclusiones',1)
d.add_paragraph('Los once casos automatizados finalizaron satisfactoriamente (11/11). El módulo permitió gestionar registros y aplicar las restricciones evaluadas. Las validaciones nativas del navegador se distinguen de los mensajes de la aplicación. Se recomienda ampliar las pruebas a otros módulos, navegadores y escenarios de seguridad en futuras iteraciones.')
d.add_heading('Referencias',1)
d.add_paragraph('Servicio Nacional de Aprendizaje. (s. f.). Guía de aprendizaje 7 [Material de formación].')
d.add_paragraph('Toro Valencia, D. (2026). MotoCore-SENA [Repositorio de código fuente]. GitHub. https://github.com/danielatorovalencia341/MotoCore-SENA')
d.save('Informe_AA3_EV02.docx')
