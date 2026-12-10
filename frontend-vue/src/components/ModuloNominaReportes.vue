<template>
  <div class="modulo-grid">
    <div class="card">
      <h3>Generar Descuentos por Nómina del Período (RF-21 / RN-09)</h3>
      <p class="hint">Incluye el aporte mensual al fondo y únicamente las cuotas de préstamos <strong>APROBADOS</strong> (con dos firmas).</p>
      <form @submit.prevent="ejecutarNomina" class="form-grid mt-1" style="max-width: 520px">
        <div class="form-group"><label>Período de Nómina (AAAA-MM)</label><input v-model="periodoGenerar" type="month" required /></div>
        <div class="form-group" style="justify-content: flex-end"><button type="submit" class="btn btn-primary">Generar Descuentos</button></div>
      </form>
    </div>

    <div class="card">
      <div class="section-head">
        <h3>Reporte de Descuentos por Nómina (RF-22)</h3>
        <div class="filter-row">
          <input v-model="periodoFiltro" type="month" @change="cargarReportes" />
          <button class="btn btn-outline btn-sm" @click="periodoFiltro = ''; cargarReportes()">Ver Todos</button>
        </div>
      </div>

      <div class="total-banner mt-1">
        <span>Total Recaudado {{ periodoFiltro ? `(${periodoFiltro})` : '(Histórico)' }}:</span>
        <strong>${{ Number(reporteNomina.totalRecaudado || 0).toLocaleString('es-CO') }}</strong>
      </div>

      <div v-if="!reporteNomina.items?.length" class="empty-msg">No hay descuentos registrados.</div>
      <div v-else class="table-wrap mt-1">
        <table>
          <thead><tr><th>Período</th><th>Documento</th><th>Empleado</th><th>Concepto</th><th>Valor Descontado ($)</th></tr></thead>
          <tbody>
            <tr v-for="d in reporteNomina.items" :key="d.id_descuento">
              <td>{{ d.periodo }}</td><td>{{ d.empleado_documento }}</td><td>{{ d.empleado_nombre }}</td>
              <td>{{ d.concepto }}</td><td><strong>${{ Number(d.valor).toLocaleString('es-CO') }}</strong></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="card">
      <h3>Reporte Consolidado de Préstamos por Tipo y Estado (RF-23)</h3>
      <div v-if="reportePrestamos.length === 0" class="empty-msg">Aún no hay préstamos para consolidar.</div>
      <div v-else class="table-wrap mt-1">
        <table>
          <thead><tr><th>Tipo</th><th>Estado</th><th>Cantidad</th><th>Monto Total ($)</th><th>Cuotas Mensuales ($)</th></tr></thead>
          <tbody>
            <tr v-for="(r, idx) in reportePrestamos" :key="idx">
              <td><strong>{{ r.tipo }}</strong></td>
              <td><span class="badge badge-info">{{ r.estado.toUpperCase() }}</span></td>
              <td>{{ r.cantidad }}</td>
              <td>${{ Number(r.monto_total).toLocaleString('es-CO') }}</td>
              <td>${{ Number(r.cuotas_mensuales).toLocaleString('es-CO') }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="card">
      <h3>Bitácora de Mensajes WhatsApp OTP (Twilio API)</h3>
      <div v-if="logsWhatsApp.length === 0" class="empty-msg">Sin mensajes enviados aún.</div>
      <div v-else class="table-wrap mt-1">
        <table>
          <thead><tr><th>Fecha y Hora</th><th>Celular</th><th>Mensaje Enviado</th><th>Código</th></tr></thead>
          <tbody>
            <tr v-for="log in logsWhatsApp" :key="log.id">
              <td>{{ log.fecha }}</td><td>{{ log.celular }}</td><td>{{ log.mensaje }}</td>
              <td><span class="badge badge-success">{{ log.codigo }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { confirmarAccion } from '@/utils/swal'
import {
  generarDescuentosNomina, obtenerReporteNomina,
  obtenerReportePrestamosPorTipoYEstado, listarLogsWhatsApp
} from '@/services/femService'

const emit = defineEmits(['notificar', 'actualizado'])
const periodoGenerar = ref('2026-12')
const periodoFiltro = ref('')
const reporteNomina = ref({ items: [], totalRecaudado: 0 })
const reportePrestamos = ref([])
const logsWhatsApp = ref([])

async function cargarReportes() {
  const [nom, pre, logs] = await Promise.all([
    obtenerReporteNomina(periodoFiltro.value),
    obtenerReportePrestamosPorTipoYEstado(),
    listarLogsWhatsApp()
  ])
  reporteNomina.value = nom
  reportePrestamos.value = pre
  logsWhatsApp.value = logs
}

onMounted(cargarReportes)
defineExpose({ recargar: cargarReportes })

async function ejecutarNomina() {
  const ok = await confirmarAccion({
    titulo: `¿Liquidar nómina del período ${periodoGenerar.value}?`,
    texto: 'Se generarán los descuentos de ahorro mensual y cuotas de préstamos aprobados.',
    confirmText: 'Sí, procesar nómina',
    icon: 'question'
  })
  if (!ok) return

  try {
    const { generados } = await generarDescuentosNomina(periodoGenerar.value)
    periodoFiltro.value = periodoGenerar.value
    await cargarReportes()
    emit('actualizado')
    emit('notificar', { mensaje: `Nómina ${periodoGenerar.value} procesada: ${generados} descuentos generados.`, tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}
</script>

<style scoped>
.modulo-grid { display: flex; flex-direction: column; gap: 1.25rem; }
.section-head { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 0.75rem; }
.filter-row { display: flex; gap: 0.5rem; align-items: center; }
.hint { font-size: 0.88rem; color: var(--color-text-muted); margin-top: 0.3rem; }
.total-banner { background: rgba(50, 197, 244, 0.12); border: 1px solid rgba(50, 197, 244, 0.32); color: #32c5f4; padding: 0.85rem 1rem; border-radius: var(--radius-sm); display: flex; justify-content: space-between; font-size: 1.05rem; }
.mt-1 { margin-top: 0.9rem; }
.empty-msg { color: var(--color-text-muted); margin-top: 0.6rem; font-size: 0.9rem; }
</style>
