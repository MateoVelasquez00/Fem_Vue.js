<template>
  <div class="modulo-grid">
    <div class="card">
      <div class="section-head">
        <h3>Cargos y Escala Salarial (RF-02)</h3>
        <button class="btn btn-outline btn-sm" @click="mostrarFormCargo = !mostrarFormCargo">
          {{ mostrarFormCargo ? 'Cerrar' : '+ Nuevo Cargo' }}
        </button>
      </div>

      <form v-if="mostrarFormCargo" @submit.prevent="guardarCargo" class="form-grid mb-1">
        <div class="form-group">
          <label>Nombre del Cargo</label>
          <input v-model="formCargo.nombre" required placeholder="Ej. Arquitecto Cloud" />
        </div>
        <div class="form-group">
          <label>Salario Base ($)</label>
          <input v-model.number="formCargo.salario" type="number" min="1" required />
        </div>
        <div class="form-group" style="justify-content: flex-end">
          <button type="submit" class="btn btn-primary">Guardar Cargo</button>
        </div>
      </form>

      <div class="chips-cargos">
        <span v-for="c in cargos" :key="c.id_cargo" class="cargo-chip">
          {{ c.nombre }} — <strong>${{ Number(c.salario).toLocaleString('es-CO') }}</strong>
        </span>
      </div>
    </div>

    <div class="card">
      <h3>Registrar Nuevo Empleado (RF-01)</h3>
      <form @submit.prevent="crearNuevoEmpleado" class="form-grid mt-1">
        <div class="form-group"><label>Documento *</label><input v-model="formNuevo.documento" required /></div>
        <div class="form-group"><label>Nombres *</label><input v-model="formNuevo.nombres" required /></div>
        <div class="form-group"><label>Apellidos *</label><input v-model="formNuevo.apellidos" required /></div>
        <div class="form-group"><label>Celular WhatsApp *</label><input v-model="formNuevo.celular" required /></div>
        <div class="form-group"><label>Correo</label><input v-model="formNuevo.correo" type="email" /></div>
        <div class="form-group"><label>Dirección</label><input v-model="formNuevo.direccion" /></div>
        <div class="form-group"><label>Fecha de Nacimiento *</label><input v-model="formNuevo.fecha_nacimiento" type="date" required /></div>
        <div class="form-group">
          <label>Cargo *</label>
          <select v-model="formNuevo.cargo_id" @change="alCambiarCargoNuevo" required>
            <option value="" disabled>Seleccione cargo...</option>
            <option v-for="c in cargos" :key="c.id_cargo" :value="c.id_cargo">
              {{ c.nombre }} (${{ Number(c.salario).toLocaleString('es-CO') }})
            </option>
          </select>
        </div>
        <div class="form-group"><label>Salario Mensual ($)</label><input v-model.number="formNuevo.salario" type="number" min="1" required /></div>
        <div class="form-group" style="justify-content: flex-end">
          <button type="submit" class="btn btn-primary">Registrar Empleado</button>
        </div>
      </form>
    </div>

    <div class="card">
      <div class="section-head">
        <h3>Directorio de Empleados (RF-03 / RF-04)</h3>
        <input v-model="busqueda" type="search" placeholder="Buscar por documento o apellido..." class="search-input" />
      </div>

      <div class="table-wrap mt-1">
        <table>
          <thead>
            <tr>
              <th>Documento</th><th>Nombre Completo</th><th>Celular</th><th>Cargo</th>
              <th>Salario</th><th>Fondo</th><th>Estado</th><th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="emp in empleadosFiltrados" :key="emp.id_empleado">
              <td>{{ emp.documento }}</td>
              <td>{{ emp.nombres }} {{ emp.apellidos }}</td>
              <td>{{ emp.celular }}</td>
              <td>{{ emp.cargo_nombre }}</td>
              <td>${{ Number(emp.salario).toLocaleString('es-CO') }}</td>
              <td><span class="badge" :class="emp.afiliado ? 'badge-info' : 'badge-neutral'">{{ emp.afiliado ? 'Afiliado' : 'No afiliado' }}</span></td>
              <td><span class="badge" :class="emp.activo ? 'badge-success' : 'badge-danger'">{{ emp.activo ? 'Activo' : 'Inactivo' }}</span></td>
              <td class="actions-cell">
                <button class="btn btn-outline btn-sm" @click="abrirEdicionOTP(emp)">Editar (OTP)</button>
                <button class="btn btn-sm" :class="emp.activo ? 'btn-danger' : 'btn-success'" @click="toggleActivo(emp)">
                  {{ emp.activo ? 'Inactivar' : 'Activar' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="empleadoEditando" class="card border-highlight">
      <div class="section-head">
        <h3>Solicitar Actualización de Datos (Requiere Firma OTP del Empleado - RF-13)</h3>
        <button class="btn btn-outline btn-sm" @click="empleadoEditando = null">Cancelar</button>
      </div>
      <form @submit.prevent="enviarSolicitudCambio" class="form-grid mt-1">
        <div class="form-group"><label>Nombres</label><input v-model="formEdit.nombres" required /></div>
        <div class="form-group"><label>Apellidos</label><input v-model="formEdit.apellidos" required /></div>
        <div class="form-group"><label>Celular WhatsApp</label><input v-model="formEdit.celular" required /></div>
        <div class="form-group"><label>Correo</label><input v-model="formEdit.correo" type="email" /></div>
        <div class="form-group"><label>Dirección</label><input v-model="formEdit.direccion" /></div>
        <div class="form-group">
          <label>Cargo</label>
          <select v-model="formEdit.cargo_id">
            <option v-for="c in cargos" :key="c.id_cargo" :value="c.id_cargo">{{ c.nombre }}</option>
          </select>
        </div>
        <div class="form-group"><label>Salario ($)</label><input v-model.number="formEdit.salario" type="number" required /></div>
        <div class="form-group" style="justify-content: flex-end">
          <button type="submit" class="btn btn-whatsapp">Guardar como Pendiente y Enviar OTP</button>
        </div>
      </form>
    </div>

    <div class="card">
      <h3>Solicitudes de Actualización de Datos y Firmas OTP (RF-15 / RF-16)</h3>
      <div v-if="actualizaciones.length === 0" class="empty-msg">Aún no hay solicitudes de actualización registradas.</div>
      <div v-else class="table-wrap mt-1">
        <table>
          <thead>
            <tr>
              <th>ID</th><th>Empleado</th><th>Estado Cambio</th><th>Estado Firma</th><th>Fecha Firma</th><th>Acción</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="act in actualizaciones" :key="act.id_actualizacion">
              <td>#{{ act.id_actualizacion }}</td>
              <td>{{ act.empleado_nombre }}</td>
              <td><span class="badge" :class="act.estado === 'aplicado' ? 'badge-success' : 'badge-warning'">{{ act.estado.toUpperCase() }}</span></td>
              <td><span class="badge" :class="act.firma?.estado === 'firmado' ? 'badge-success' : 'badge-warning'">{{ act.firma?.estado || 'pendiente' }}</span></td>
              <td>{{ act.firma?.firmado_el || 'Pendiente' }}</td>
              <td>
                <button v-if="act.firma && act.firma.estado !== 'firmado'" class="btn btn-whatsapp btn-sm" @click="$emit('abrir-otp', act.firma)">
                  Ingresar OTP
                </button>
                <span v-else class="badge badge-info">Código {{ act.firma?.codigo_otp }}</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { confirmarAccion } from '@/utils/swal'
import {
  listarCargos, crearCargo, listarEmpleados, registrarEmpleado,
  cambiarEstadoEmpleado, solicitarActualizacionEmpleado, listarActualizacionesPendientes
} from '@/services/femService'

const emit = defineEmits(['notificar', 'abrir-otp', 'actualizado'])

const cargos = ref([])
const busqueda = ref('')
const empleados = ref([])
const actualizaciones = ref([])
const mostrarFormCargo = ref(false)
const formCargo = ref({ nombre: '', salario: 3500000 })
const formNuevo = ref({
  documento: '', nombres: '', apellidos: '', celular: '', correo: '',
  direccion: '', fecha_nacimiento: '', cargo_id: '', salario: 0
})
const empleadoEditando = ref(null)
const formEdit = ref({})

const empleadosFiltrados = computed(() => {
  const q = busqueda.value.trim().toLowerCase()
  if (!q) return empleados.value
  return empleados.value.filter(
    e => e.documento.toLowerCase().includes(q) || e.apellidos.toLowerCase().includes(q) || e.nombres.toLowerCase().includes(q)
  )
})

async function recargar() {
  try {
    const [c, e, a] = await Promise.all([listarCargos(), listarEmpleados(), listarActualizacionesPendientes()])
    cargos.value = c
    empleados.value = e
    actualizaciones.value = a
  } catch (err) {
    emit('notificar', { mensaje: 'Error conectando con backend Java: ' + err.message, tipo: 'error' })
  }
}

onMounted(recargar)
defineExpose({ recargar })

function alCambiarCargoNuevo() {
  const c = cargos.value.find(item => item.id_cargo === Number(formNuevo.value.cargo_id))
  if (c) formNuevo.value.salario = c.salario
}

async function guardarCargo() {
  try {
    await crearCargo(formCargo.value)
    formCargo.value = { nombre: '', salario: 3500000 }
    mostrarFormCargo.value = false
    await recargar()
    emit('notificar', { mensaje: 'Cargo creado exitosamente.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

async function crearNuevoEmpleado() {
  try {
    await registrarEmpleado(formNuevo.value)
    formNuevo.value = {
      documento: '', nombres: '', apellidos: '', celular: '', correo: '',
      direccion: '', fecha_nacimiento: '', cargo_id: '', salario: 0
    }
    await recargar()
    emit('actualizado')
    emit('notificar', { mensaje: 'Empleado registrado en MySQL.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

async function toggleActivo(emp) {
  const accion = emp.activo ? 'inactivar' : 'reactivar'
  const ok = await confirmarAccion({
    titulo: `¿Desea ${accion} a ${emp.nombres} ${emp.apellidos}?`,
    texto: emp.activo
      ? 'Un empleado inactivo no podrá solicitar préstamos ni liquidar aportes.'
      : 'El empleado volverá a estar habilitado en el sistema.',
    confirmText: `Sí, ${accion}`,
    icon: emp.activo ? 'warning' : 'question'
  })
  if (!ok) return

  try {
    await cambiarEstadoEmpleado(emp.id_empleado, !emp.activo)
    await recargar()
    emit('actualizado')
    emit('notificar', { mensaje: `Empleado ${emp.activo ? 'inactivado' : 'reactivado'} correctamente.`, tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

function abrirEdicionOTP(emp) {
  empleadoEditando.value = emp
  formEdit.value = {
    nombres: emp.nombres, apellidos: emp.apellidos, celular: emp.celular,
    correo: emp.correo, direccion: emp.direccion, cargo_id: emp.cargo_id, salario: emp.salario
  }
}

async function enviarSolicitudCambio() {
  try {
    const { firma } = await solicitarActualizacionEmpleado(empleadoEditando.value.id_empleado, formEdit.value)
    empleadoEditando.value = null
    await recargar()
    emit('abrir-otp', firma)
    emit('notificar', { mensaje: 'Cambio pendiente de firma OTP.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}
</script>

<style scoped>
.modulo-grid { display: flex; flex-direction: column; gap: 1.25rem; }
.section-head { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 0.75rem; }
.chips-cargos { display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 0.75rem; }
.cargo-chip {
  background: #ffffff;
  color: #0f172a;
  border: 1px solid #e2e8f0;
  padding: 0.35rem 0.75rem;
  border-radius: 999px;
  font-size: 0.84rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}
.search-input { padding: 0.45rem 0.75rem; border: 1px solid var(--color-border); border-radius: var(--radius-sm); min-width: 260px; }
.actions-cell { display: flex; gap: 0.4rem; }
.border-highlight { border: 2px solid var(--color-whatsapp); }
.mt-1 { margin-top: 0.9rem; }
.mb-1 { margin-bottom: 0.9rem; }
.empty-msg { color: var(--color-text-muted); margin-top: 0.6rem; font-size: 0.9rem; }
</style>
