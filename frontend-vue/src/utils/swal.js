import Swal from 'sweetalert2'

export const Toast = Swal.mixin({
  toast: true,
  position: 'top-end',
  showConfirmButton: false,
  timer: 3400,
  timerProgressBar: true,
  customClass: {
    popup: 'fem-swal-toast'
  }
})

export function notificarSwal({ mensaje, tipo = 'info', titulo = '' }) {
  if (tipo === 'error') {
    return Swal.fire({
      icon: 'error',
      title: titulo || 'Atención',
      text: mensaje,
      confirmButtonText: 'Entendido',
      confirmButtonColor: '#0f172a'
    })
  }
  if (tipo === 'warning') {
    return Swal.fire({
      icon: 'warning',
      title: titulo || 'Verifique los datos',
      text: mensaje,
      confirmButtonText: 'Aceptar',
      confirmButtonColor: '#0f172a'
    })
  }
  return Toast.fire({
    icon: tipo === 'success' ? 'success' : 'info',
    title: mensaje
  })
}

export async function confirmarAccion({ titulo, texto, confirmText = 'Sí, continuar', icon = 'question' }) {
  const res = await Swal.fire({
    icon,
    title: titulo,
    text: texto,
    showCancelButton: true,
    confirmButtonText: confirmText,
    cancelButtonText: 'Cancelar',
    confirmButtonColor: '#0f4c81',
    cancelButtonColor: '#64748b',
    reverseButtons: true
  })
  return res.isConfirmed
}
