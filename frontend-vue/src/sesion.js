import { reactive } from 'vue'

const SESSION_KEY = 'fem_sesion_activa'

function cargarSesion() {
  try {
    const raw = localStorage.getItem(SESSION_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const sesionState = reactive({
  usuario: cargarSesion()
})

export function iniciarSesion(usuario) {
  sesionState.usuario = usuario
  localStorage.setItem(SESSION_KEY, JSON.stringify(usuario))
}

export function cerrarSesion() {
  sesionState.usuario = null
  localStorage.removeItem(SESSION_KEY)
}

export function estaAutenticado() {
  return Boolean(sesionState.usuario)
}
