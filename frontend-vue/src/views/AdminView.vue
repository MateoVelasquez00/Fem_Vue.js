<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-top">
        <div class="brand">
          <div class="brand-mark">
            <span class="material-symbols-outlined">account_balance</span>
          </div>
          <div>
            <strong>Sistema FEM</strong>
            <span>Portal Administrativo</span>
          </div>
        </div>

        <nav class="sidebar-nav" aria-label="Navegacion principal">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            class="nav-item"
            :class="{ active: tabActiva === tab.id }"
            @click="tabActiva = tab.id"
          >
            <span class="material-symbols-outlined">{{ tab.icon }}</span>
            <span>{{ tab.label }}</span>
          </button>
        </nav>
      </div>

      <div class="sidebar-profile">
        <div class="profile-avatar">{{ inicialUsuario }}</div>
        <div class="profile-copy">
          <strong>{{ sesionState.usuario?.nombre || 'Responsable FEM' }}</strong>
          <span>Administradora General</span>
        </div>
        <button class="profile-logout" type="button" aria-label="Cerrar sesion" @click="salir">
          <span class="material-symbols-outlined">logout</span>
        </button>
      </div>
    </aside>

    <div class="admin-main">
      <AdminHeader @sincronizar="refrescarTodo(true)" />

      <main class="main-admin">
        <ModuloEmpleados
          v-show="tabActiva === 'empleados'"
          ref="refEmpleados"
          @notificar="mostrarAlerta"
          @abrir-otp="firmaActiva = $event"
          @actualizado="refrescarTodo(false)"
        />

        <ModuloAfiliacion
          v-show="tabActiva === 'afiliacion'"
          ref="refAfiliacion"
          @notificar="mostrarAlerta"
          @actualizado="refrescarTodo(false)"
        />

        <ModuloPrestamos
          v-show="tabActiva === 'prestamos'"
          ref="refPrestamos"
          @notificar="mostrarAlerta"
          @abrir-otp="firmaActiva = $event"
        />

        <ModuloNominaReportes
          v-show="tabActiva === 'nomina'"
          ref="refNomina"
          @notificar="mostrarAlerta"
          @actualizado="refrescarTodo(false)"
        />
      </main>
    </div>

    <ModalFirmaOTP
      :firma="firmaActiva"
      @cerrar="firmaActiva = null"
      @validar="procesarValidacionOTP"
      @reenviar="procesarReenvioOTP"
    />

  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import Swal from 'sweetalert2'
import { useRouter } from 'vue-router'
import AdminHeader from '@/components/AdminHeader.vue'
import ModuloEmpleados from '@/components/ModuloEmpleados.vue'
import ModuloAfiliacion from '@/components/ModuloAfiliacion.vue'
import ModuloPrestamos from '@/components/ModuloPrestamos.vue'
import ModuloNominaReportes from '@/components/ModuloNominaReportes.vue'
import ModalFirmaOTP from '@/components/ModalFirmaOTP.vue'
import { verificarYFirmarOTP, reenviarCodigoOTP } from '@/services/femService'
import { notificarSwal } from '@/utils/swal'
import { sesionState, cerrarSesion } from '@/sesion'

const tabs = [
  { id: 'empleados', label: 'Empleados', icon: 'groups' },
  { id: 'afiliacion', label: 'Afiliación y ahorro', icon: 'savings' },
  { id: 'prestamos', label: 'Préstamos y firmas', icon: 'account_balance_wallet' },
  { id: 'nomina', label: 'Nómina y reportes', icon: 'description' }
]

const tabActiva = ref('empleados')
const firmaActiva = ref(null)

const refEmpleados = ref(null)
const refAfiliacion = ref(null)
const refPrestamos = ref(null)
const refNomina = ref(null)
const router = useRouter()
const inicialUsuario = computed(() => {
  const nombre = sesionState.usuario?.nombre || 'Responsable FEM'
  return nombre.split(/\s+/).slice(0, 2).map(p => p[0]).join('').toUpperCase()
})

async function salir() {
  const res = await Swal.fire({
    icon: 'question',
    title: '¿Cerrar sesión?',
    text: 'Saldrás del panel administrativo de Sistema FEM.',
    showCancelButton: true,
    confirmButtonText: 'Sí, salir',
    cancelButtonText: 'Cancelar',
    confirmButtonColor: '#7c4dff',
    cancelButtonColor: '#99a4c7'
  })
  if (res.isConfirmed) {
    cerrarSesion()
    router.push('/login')
  }
}

function mostrarAlerta(payload) {
  notificarSwal(payload)
}

async function refrescarTodo(notificar = false) {
  await Promise.all([
    refEmpleados.value?.recargar(),
    refAfiliacion.value?.recargar(),
    refPrestamos.value?.recargar(),
    refNomina.value?.recargar()
  ])
  if (notificar) {
    notificarSwal({ mensaje: 'Datos sincronizados con el servidor.', tipo: 'success' })
  }
}

async function procesarValidacionOTP({ id_firma, codigo }) {
  try {
    await verificarYFirmarOTP(id_firma, codigo)
    firmaActiva.value = null
    await refrescarTodo(false)
    await Swal.fire({
      icon: 'success',
      title: '¡Documento Firmado!',
      text: 'La firma digital OTP fue validada y registrada correctamente.',
      confirmButtonColor: '#7c4dff'
    })
  } catch (err) {
    await refrescarTodo(false)
    Swal.fire({
      icon: 'error',
      title: 'Validación OTP fallida',
      text: err.message,
      confirmButtonColor: '#7c4dff'
    })
  }
}

async function procesarReenvioOTP(id_firma) {
  try {
    const actualizada = await reenviarCodigoOTP(id_firma)
    firmaActiva.value = { ...actualizada }
    await refrescarTodo(false)
    notificarSwal({
      mensaje: 'Nuevo código OTP enviado al WhatsApp vía Twilio.',
      tipo: 'success'
    })
  } catch (err) {
    notificarSwal({ mensaje: err.message, tipo: 'error' })
  }
}
</script>

<style scoped>
.admin-layout {
  min-height: 100vh;
  display: flex;
  background: #050817;
}
.admin-sidebar {
  width: 256px;
  min-height: 100vh;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 24px 16px;
  background: #070b20;
  border-right: 1px solid #29345f;
}
.sidebar-top {
  display: flex;
  flex-direction: column;
  gap: 32px;
}
.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 4px;
}
.brand-mark {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: linear-gradient(135deg, #ec3ec8, #7c4dff);
  color: #ffffff;
  flex-shrink: 0;
}
.brand-mark .material-symbols-outlined {
  font-size: 22px;
}
.brand div:last-child {
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.brand strong {
  color: #f5f7ff;
  font-size: 18px;
  line-height: 1.2;
}
.brand span {
  color: #99a4c7;
  font-size: 12px;
}
.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.nav-item {
  width: 100%;
  min-height: 44px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: #99a4c7;
  font-size: 14px;
  font-weight: 600;
  text-align: left;
  cursor: pointer;
  transition: background 150ms ease, color 150ms ease;
}
.nav-item:hover {
  background: #111a3d;
  color: #f5f7ff;
}
.nav-item.active {
  background: linear-gradient(135deg, #ec3ec8, #7c4dff 62%, #4f7cff);
  color: #ffffff;
  box-shadow: 0 6px 18px rgba(124, 77, 255, 0.32);
}
.nav-item .material-symbols-outlined {
  font-size: 19px;
}
.sidebar-profile {
  display: flex;
  align-items: center;
  gap: 8px;
  padding-top: 16px;
  border-top: 1px solid #29345f;
}
.profile-avatar {
  width: 40px;
  height: 40px;
  display: grid;
  place-items: center;
  border-radius: 999px;
  background: #111a3d;
  color: #a78bfa;
  font-size: 13px;
  font-weight: 800;
  flex-shrink: 0;
}
.profile-copy {
  min-width: 0;
  display: flex;
  flex: 1;
  flex-direction: column;
}
.profile-copy strong,
.profile-copy span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.profile-copy strong {
  color: #f5f7ff;
  font-size: 13px;
}
.profile-copy span {
  color: #99a4c7;
  font-size: 11px;
}
.profile-logout {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border: 1px solid #29345f;
  border-radius: 8px;
  background: #111a3d;
  color: #99a4c7;
  cursor: pointer;
}
.profile-logout:hover {
  color: #b91c1c;
  background: #fff1f2;
  border-color: #fecdd3;
}
.profile-logout .material-symbols-outlined {
  font-size: 18px;
}
.admin-main {
  min-width: 0;
  flex: 1;
}
.main-admin {
  max-width: 1280px;
  margin: 0 auto;
  padding: 32px;
}

@media (max-width: 900px) {
  .admin-layout {
    flex-direction: column;
  }
  .admin-sidebar {
    width: 100%;
    min-height: auto;
    position: relative;
    border-right: 0;
    border-bottom: 1px solid #29345f;
  }
  .sidebar-top {
    gap: 16px;
  }
  .sidebar-nav {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .sidebar-profile {
    display: none;
  }
  .main-admin {
    padding: 20px 16px 32px;
  }
}
</style>
