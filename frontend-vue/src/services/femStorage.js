const STORAGE_KEY = 'fem_db_v1'

const SEED_DATA = {
  cargos: [
    { id_cargo: 1, nombre: 'Ingeniero de Software Senior', salario: 7500000 },
    { id_cargo: 2, nombre: 'Analista de Datos', salario: 5200000 },
    { id_cargo: 3, nombre: 'Gerente del Fondo', salario: 9500000 },
    { id_cargo: 4, nombre: 'Especialista de Soporte Cloud', salario: 4400000 },
    { id_cargo: 5, nombre: 'Coordinador Administrativo', salario: 3800000 }
  ],
  empleados: [
    {
      id_empleado: 1,
      documento: '1049612345',
      nombres: 'Carlos Andrés',
      apellidos: 'Gómez Pérez',
      celular: '3104567890',
      correo: 'carlos.gomez@fem-empresa.com',
      direccion: 'Calle 15 # 10-24, Sogamoso',
      fecha_nacimiento: '1991-04-18',
      cargo_id: 1,
      salario: 7500000,
      activo: true
    },
    {
      id_empleado: 2,
      documento: '1049623456',
      nombres: 'Laura Sofía',
      apellidos: 'Martínez Rojas',
      celular: '3115678901',
      correo: 'laura.martinez@fem-empresa.com',
      direccion: 'Carrera 11 # 22-40, Duitama',
      fecha_nacimiento: '1994-09-12',
      cargo_id: 2,
      salario: 5200000,
      activo: true
    },
    {
      id_empleado: 3,
      documento: '52890123',
      nombres: 'Marta Lucía',
      apellidos: 'Cárdenas Ruiz',
      celular: '3209876543',
      correo: 'gerencia@fem-empresa.com',
      direccion: 'Av. Oriental # 8-15, Tunja',
      fecha_nacimiento: '1983-02-25',
      cargo_id: 3,
      salario: 9500000,
      activo: true
    },
    {
      id_empleado: 4,
      documento: '1049634567',
      nombres: 'Diego Fernando',
      apellidos: 'Torres Vargas',
      celular: '3126789012',
      correo: 'diego.torres@fem-empresa.com',
      direccion: 'Calle 7 # 14-33, Sogamoso',
      fecha_nacimiento: '1996-11-03',
      cargo_id: 4,
      salario: 4400000,
      activo: true
    },
    {
      id_empleado: 5,
      documento: '1049645678',
      nombres: 'Valentina',
      apellidos: 'Herrera Díaz',
      celular: '3137890123',
      correo: 'valentina.herrera@fem-empresa.com',
      direccion: 'Carrera 9 # 18-05, Sogamoso',
      fecha_nacimiento: '1995-06-30',
      cargo_id: 5,
      salario: 3800000,
      activo: true
    },
    {
      id_empleado: 6,
      documento: '1049656789',
      nombres: 'Jorge Enrique',
      apellidos: 'Salazar Moreno',
      celular: '3148901234',
      correo: 'jorge.salazar@fem-empresa.com',
      direccion: 'Calle 20 # 5-19, Paipa',
      fecha_nacimiento: '1989-12-14',
      cargo_id: 1,
      salario: 7500000,
      activo: true
    }
  ],
  afiliaciones: [
    {
      id_afiliacion: 1,
      id_empleado: 1,
      fecha_afiliacion: '2025-01-15',
      aporte_mensual: 350000,
      saldo_ahorro: 4200000,
      historial_aportes: [
        { fecha: '2026-10-30', periodo: '2026-10', valor: 350000 },
        { fecha: '2026-11-30', periodo: '2026-11', valor: 350000 }
      ]
    },
    {
      id_afiliacion: 2,
      id_empleado: 2,
      fecha_afiliacion: '2025-03-10',
      aporte_mensual: 250000,
      saldo_ahorro: 2750000,
      historial_aportes: [
        { fecha: '2026-11-30', periodo: '2026-11', valor: 250000 }
      ]
    },
    {
      id_afiliacion: 3,
      id_empleado: 4,
      fecha_afiliacion: '2025-06-01',
      aporte_mensual: 200000,
      saldo_ahorro: 1800000,
      historial_aportes: []
    }
  ],
  tipos_prestamo: [
    { id_tipo: 1, nombre: 'Vehiculo', monto_max: 80000000, plazo_max: 60, tasa: 1.2 },
    { id_tipo: 2, nombre: 'Libre', monto_max: 20000000, plazo_max: 36, tasa: 1.8 },
    { id_tipo: 3, nombre: 'Educativo', monto_max: 15000000, plazo_max: 48, tasa: 0.9 },
    { id_tipo: 4, nombre: 'Libranza', monto_max: 10000000, plazo_max: 24, tasa: 1.5 }
  ],
  prestamos: [],
  planes_pago: [],
  actualizaciones_datos: [],
  firmas: [],
  descuentos_nomina: [],
  whatsapp_logs: []
}

export function getDB() {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(SEED_DATA))
    return JSON.parse(JSON.stringify(SEED_DATA))
  }
  return JSON.parse(raw)
}

export function saveDB(db) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(db))
}

export function resetDB() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(SEED_DATA))
  return getDB()
}

export function nextId(collection, key) {
  if (!collection || collection.length === 0) return 1
  return Math.max(...collection.map(item => Number(item[key]) || 0)) + 1
}
