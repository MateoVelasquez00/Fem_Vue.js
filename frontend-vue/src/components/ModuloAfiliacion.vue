<template>
  <div class="modulo-grid">
    <div class="card">
      <h3>Afiliar Empleado al Fondo FEM (RF-05)</h3>
      <form @submit.prevent="procesarAfiliacion" class="form-grid mt-1">
        <div class="form-group">
          <label>Empleado Activo No Afiliado</label>
          <select v-model="formAfiliar.id_empleado" required>
            <option value="" disabled>Seleccione empleado...</option>
            <option v-for="e in empleadosDisponibles" :key="e.id_empleado" :value="e.id_empleado">
              {{ e.documento }} — {{ e.nombres }} {{ e.apellidos }}
            </option>
          </select>
        </div>
        <div class="form-group">
          <label>Fecha de Afiliación</label>
          <input v-model="formAfiliar.fecha_afiliacion" type="date" required />
        </div>
        <div class="form-group">
          <label>Aporte Mensual Pactado ($)</label>
          <input v-model.number="formAfiliar.aporte_mensual" type="number" min="10000" step="5000" required />
        </div>
        <div class="form-group" style="justify-content: flex-end">
          <button type="submit" class="btn btn-primary">Afiliar al Fondo</button>
        </div>
      </form>
    </div>

    <div class="card">
      <h3>Afiliados, Saldo de Ahorro y Estado de Cuenta (RF-06 / RF-07)</h3>
      <div class="table-wrap mt-1">
        <table>
          <thead>
            <tr>
              <th>Afiliado</th><th>Documento</th><th>Fecha Afiliación</th>
              <th>Aporte Mensual</th><th>Saldo de Ahorro</th><th>Préstamos Vigentes</th><th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="af in afiliaciones" :key="af.id_afiliacion">
              <td>{{ af.empleado?.nombres }} {{ af.empleado?.apellidos }}</td>
              <td>{{ af.empleado?.documento }}</td>
              <td>{{ af.fecha_afiliacion }}</td>
              <td>${{ Number(af.aporte_mensual).toLocaleString('es-CO') }}</td>
              <td><strong>${{ Number(af.saldo_ahorro).toLocaleString('es-CO') }}</strong></td>
              <td>{{ af.prestamosVigentes?.length || 0 }}</td>
              <td class="actions-cell">
                <button class="btn btn-success btn-sm" @click="abonarAporte(af)">+ Registrar Aporte</button>
                <button class="btn btn-outline btn-sm" @click="estadoCuentaSeleccionado = af">Estado de Cuenta</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="estadoCuentaSeleccionado" class="card border-info">
      <div class="section-head">
        <h3>Estado de Cuenta: {{ estadoCuentaSeleccionado.empleado?.nombres }} {{ estadoCuentaSeleccionado.empleado?.apellidos }}</h3>
        <button class="btn btn-outline btn-sm" @click="estadoCuentaSeleccionado = null">Cerrar</button>
      </div>
      <div class="stats-row mt-1">
        <div class="stat-box"><span>Saldo Acumulado de Ahorro</span><strong>${{ Number(estadoCuentaSeleccionado.saldo_ahorro).toLocaleString('es-CO') }}</strong></div>
        <div class="stat-box"><span>Aporte Mensual</span><strong>${{ Number(estadoCuentaSeleccionado.aporte_mensual).toLocaleString('es-CO') }}</strong></div>
        <div class="stat-box"><span>Salario Base</span><strong>${{ Number(estadoCuentaSeleccionado.empleado?.salario || 0).toLocaleString('es-CO') }}</strong></div>
      </div>
      <h4 class="mt-1">Préstamos Asociados</h4>
      <p v-if="!estadoCuentaSeleccionado.prestamosVigentes?.length" class="empty-msg">No tiene préstamos vigentes actualmente.</p>
      <ul v-else class="lista-prestamos">
        <li v-for="p in estadoCuentaSeleccionado.prestamosVigentes" :key="p.id_prestamo">
          Préstamo #{{ p.id_prestamo }} — Monto: ${{ Number(p.monto).toLocaleString('es-CO') }} | Cuota: ${{ Number(p.cuota_mensual).toLocaleString('es-CO') }} | Estado: <strong>{{ p.estado.toUpperCase() }}</strong>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { listarEmpleados, listarAfiliaciones, afiliarEmpleado, registrarAporteMensual } from '@/services/femService'

const emit = defineEmits(['notificar', 'actualizado'])
const empleados = ref([])
const afiliaciones = ref([])
const estadoCuentaSeleccionado = ref(null)
const formAfiliar = ref({ id_empleado: '', fecha_afiliacion: new Date().toISOString().slice(0, 10), aporte_mensual: 200000 })

const empleadosDisponibles = computed(() => empleados.value.filter(e => e.activo && !e.afiliado))

async function recargar() {
  const [e, a] = await Promise.all([listarEmpleados(), listarAfiliaciones()])
  empleados.value = e
  afiliaciones.value = a
}

onMounted(recargar)
defineExpose({ recargar })

async function procesarAfiliacion() {
  try {
    await afiliarEmpleado(formAfiliar.value)
    formAfiliar.value = { id_empleado: '', fecha_afiliacion: new Date().toISOString().slice(0, 10), aporte_mensual: 200000 }
    await recargar()
    emit('actualizado')
    emit('notificar', { mensaje: 'Empleado afiliado exitosamente.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

async function abonarAporte(af) {
  try {
    await registrarAporteMensual({ id_afiliacion: af.id_afiliacion })
    await recargar()
    if (estadoCuentaSeleccionado.value?.id_afiliacion === af.id_afiliacion) {
      estadoCuentaSeleccionado.value = afiliaciones.value.find(a => a.id_afiliacion === af.id_afiliacion)
    }
    emit('notificar', { mensaje: 'Aporte mensual acreditado al saldo de ahorro.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}
</script>

<style scoped>
.modulo-grid { display: flex; flex-direction: column; gap: 1.25rem; }
.section-head { display: flex; justify-content: space-between; align-items: center; }
.actions-cell { display: flex; gap: 0.4rem; }
.mt-1 { margin-top: 0.9rem; }
.border-info { border: 2px solid var(--color-primary); }
.stats-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(190px, 1fr)); gap: 0.85rem; }
.stat-box { background: var(--color-bg); padding: 0.85rem; border-radius: var(--radius-sm); display: flex; flex-direction: column; }
.stat-box span { font-size: 0.8rem; color: var(--color-text-muted); }
.stat-box strong { font-size: 1.15rem; color: var(--color-primary-dark); }
.lista-prestamos { margin-top: 0.5rem; padding-left: 1.2rem; }
.empty-msg { color: var(--color-text-muted); font-size: 0.9rem; margin-top: 0.4rem; }
</style>
