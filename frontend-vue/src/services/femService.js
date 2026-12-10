const API_BASE = import.meta.env.VITE_API_URL || '/api'

async function apiFetch(endpoint, options = {}) {
  const resp = await fetch(`${API_BASE}${endpoint}`, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  })
  const data = await resp.json().catch(() => ({}))
  if (!resp.ok) {
    throw new Error(data.error || `Error HTTP ${resp.status}`)
  }
  return data
}

// --- AUTENTICACIÓN ---
export function loginBackend(usuario, password) {
  return apiFetch('/auth', {
    method: 'POST',
    body: JSON.stringify({ usuario, password })
  })
}

// --- MÓDULO 1: CARGOS Y EMPLEADOS ---
export function listarCargos() {
  return apiFetch('/cargos')
}

export function crearCargo(datos) {
  return apiFetch('/cargos', {
    method: 'POST',
    body: JSON.stringify(datos)
  })
}

export function listarEmpleados(filtro = '') {
  const q = encodeURIComponent(filtro || '')
  return apiFetch(`/empleados?q=${q}`)
}

export function registrarEmpleado(datos) {
  return apiFetch('/empleados', {
    method: 'POST',
    body: JSON.stringify(datos)
  })
}

export function cambiarEstadoEmpleado(id_empleado, activo) {
  return apiFetch(`/empleados/${id_empleado}/estado`, {
    method: 'PUT',
    body: JSON.stringify({ activo })
  })
}

// --- MÓDULO 4: ACTUALIZACIÓN DE DATOS CON FIRMA OTP ---
export function solicitarActualizacionEmpleado(id_empleado, nuevosDatos) {
  return apiFetch(`/empleados/${id_empleado}/actualizaciones`, {
    method: 'POST',
    body: JSON.stringify(nuevosDatos)
  })
}

export function listarActualizacionesPendientes() {
  return apiFetch('/empleados/actualizaciones')
}

// --- MÓDULO 2: AFILIACIÓN Y AHORRO ---
export function afiliarEmpleado(datos) {
  return apiFetch('/afiliaciones', {
    method: 'POST',
    body: JSON.stringify(datos)
  })
}

export function registrarAporteMensual({ id_afiliacion, valor = 0 }) {
  return apiFetch(`/afiliaciones/${id_afiliacion}/aportes`, {
    method: 'POST',
    body: JSON.stringify({ valor })
  })
}

export function listarAfiliaciones() {
  return apiFetch('/afiliaciones')
}

// --- MÓDULO 3 Y 5: PRÉSTAMOS Y AMORTIZACIÓN ---
export function listarTiposPrestamo() {
  return apiFetch('/tipos-prestamo')
}

export function actualizarTipoPrestamo(id_tipo, datos) {
  return apiFetch(`/tipos-prestamo/${id_tipo}`, {
    method: 'PUT',
    body: JSON.stringify({ ...datos, id_tipo })
  })
}

export function calcularAmortizacion(monto, tasaMensualPct, plazoMeses) {
  const P = Number(monto)
  const n = Number(plazoMeses)
  const i = Number(tasaMensualPct) / 100
  if (P <= 0 || n <= 0 || i <= 0) return { cuota_mensual: 0, plan: [] }
  const cuota_mensual = Math.round(((P * i) / (1 - Math.pow(1 + i, -n))) * 100) / 100
  return { cuota_mensual, plan: [] }
}

export function solicitarPrestamo(datos) {
  return apiFetch('/prestamos', {
    method: 'POST',
    body: JSON.stringify(datos)
  })
}

export function listarPrestamos() {
  return apiFetch('/prestamos')
}

export function alternarLibranzaPrestamo(id_prestamo) {
  return apiFetch(`/prestamos/${id_prestamo}/libranza`, {
    method: 'PUT'
  })
}

// --- FIRMA DIGITAL OTP ---
export function verificarYFirmarOTP(id_firma, codigo) {
  return apiFetch(`/firmas/${id_firma}/validar`, {
    method: 'POST',
    body: JSON.stringify({ codigo })
  })
}

export function reenviarCodigoOTP(id_firma) {
  return apiFetch(`/firmas/${id_firma}/reenviar`, {
    method: 'POST'
  })
}

// --- MÓDULO 6: NÓMINA Y REPORTES ---
export function generarDescuentosNomina(periodo) {
  return apiFetch('/nomina', {
    method: 'POST',
    body: JSON.stringify({ periodo })
  })
}

export function obtenerReporteNomina(periodo = '') {
  const q = encodeURIComponent(periodo || '')
  return apiFetch(`/nomina?periodo=${q}`)
}

export function obtenerReportePrestamosPorTipoYEstado() {
  return apiFetch('/nomina/reporte-prestamos')
}

export function listarLogsWhatsApp() {
  return apiFetch('/nomina/whatsapp-logs')
}
