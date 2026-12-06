export const modules=[
  {
    "key": "maintenance",
    "label": "Mantenimientos",
    "scope": "moto",
    "fields": [
      [
        "category",
        "Categoría",
        "text",
        "Aceite"
      ],
      [
        "description",
        "Descripción",
        "text",
        "Cambio preventivo"
      ],
      [
        "serviceDate",
        "Fecha",
        "date",
        "2026-12-05"
      ],
      [
        "odometerKm",
        "Kilometraje",
        "number",
        12000
      ],
      [
        "cost",
        "Costo (COP)",
        "number",
        85000
      ]
    ]
  },
  {
    "key": "expenses",
    "label": "Gastos y combustible",
    "scope": "moto",
    "fields": [
      [
        "category",
        "Categoría",
        "text",
        "Combustible"
      ],
      [
        "description",
        "Descripción",
        "text",
        "Tanqueada"
      ],
      [
        "expenseDate",
        "Fecha",
        "date",
        "2026-12-05"
      ],
      [
        "amount",
        "Valor (COP)",
        "number",
        45000
      ]
    ]
  },
  {
    "key": "trips",
    "label": "Viajes y rutas",
    "scope": "moto",
    "fields": [
      [
        "origin",
        "Origen",
        "text",
        "Santa Rosa de Cabal"
      ],
      [
        "destination",
        "Destino",
        "text",
        "Pereira"
      ],
      [
        "tripDate",
        "Fecha",
        "date",
        "2026-12-05"
      ],
      [
        "distanceKm",
        "Distancia (km)",
        "number",
        20
      ],
      [
        "durationMinutes",
        "Duración (min)",
        "number",
        40
      ]
    ]
  },
  {
    "key": "reminders",
    "label": "Recordatorios",
    "scope": "moto",
    "fields": [
      [
        "title",
        "Título",
        "text",
        "Cambio de aceite"
      ],
      [
        "dueDate",
        "Fecha límite",
        "date",
        "2027-01-05"
      ],
      [
        "dueOdometerKm",
        "Kilometraje límite",
        "number",
        15000
      ],
      [
        "completed",
        "Completado",
        "checkbox",
        false
      ]
    ]
  },
  {
    "key": "providers",
    "label": "Proveedores",
    "scope": "user",
    "fields": [
      [
        "name",
        "Nombre",
        "text",
        "Taller de prueba"
      ],
      [
        "service",
        "Servicio",
        "text",
        "Mantenimiento"
      ],
      [
        "phone",
        "Teléfono",
        "text",
        "3000000000"
      ],
      [
        "address",
        "Dirección",
        "text",
        "Dirección de ejemplo"
      ]
    ]
  },
  {
    "key": "motorcycles",
    "label": "Motocicletas",
    "scope": "user",
    "fields": [
      [
        "brand",
        "Marca",
        "text",
        "Yamaha"
      ],
      [
        "model",
        "Modelo",
        "text",
        "FZ"
      ],
      [
        "modelYear",
        "Año",
        "number",
        2022
      ],
      [
        "plate",
        "Placa",
        "text",
        "MC1234"
      ],
      [
        "odometerKm",
        "Kilometraje",
        "number",
        12000
      ]
    ]
  }
];
export function pathFor(module,motoId){if(module.scope==="moto"){if(!motoId)throw new Error("Selecciona una motocicleta");return "/api/motorcycles/"+encodeURIComponent(motoId)+"/"+module.key;}return "/api/"+module.key;}
export function emptyValues(module){return Object.fromEntries(module.fields.map(([key,,type])=>[key,type==="checkbox"?false:""]));}
export function payload(module,values){return Object.fromEntries(module.fields.map(([key,,type])=>[key,type==="number"?Number(values[key]):type==="checkbox"?Boolean(values[key]):String(values[key]).trim()]));}
