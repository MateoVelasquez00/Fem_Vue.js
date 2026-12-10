<template>
  <div class="modulo-grid">
    <div class="card">
      <h3>Parametrización de Tipos de Préstamo (RF-08)</h3>
      <div class="table-wrap mt-1">
        <table>
          <thead>
            <tr><th>Línea de Crédito</th><th>Monto Máximo ($)</th><th>Plazo Máximo (Meses)</th><th>Tasa Mensual (%)</th><th>Guardar</th></tr>
          </thead>
          <tbody>
            <tr v-for="t in tipos" :key="t.id_tipo">
              <td><strong>{{ t.nombre }}</strong></td>
              <td><input v-model.number="t.monto_max" type="number" class="mini-input" /></td>
              <td><input v-model.number="t.plazo_max" type="number" class="mini-input" /></td>
              <td><input v-model.number="t.tasa" type="number" step="0.1" class="mini-input" /></td>
              <td><button class="btn btn-outline btn-sm" @click="guardarParametroTipo(t)">Actualizar</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div class="card">
      <h3>Solicitar Préstamo y Simular Amortización (RF-09 a RF-12)</h3>
      <form @submit.prevent="radicarPrestamo" class="form-grid mt-1">
        <div class="form-group">
          <label>Afiliado Solicitante *</label>
          <select v-model="form.id_empleado" required>
            <option value="" disabled>Seleccione afiliado activo...</option>
            <option v-for="af in afiliadosActivos" :key="af.id_empleado" :value="af.id_empleado">
              {{ af.empleado.documento }} — {{ af.empleado.nombres }} {{ af.empleado.apellidos }} (Salario: ${{ Number(af.empleado.salario).toLocaleString('es-CO') }})
            </option>
          </select>
        </div>

        <div class="form-group">
          <label>Tipo de Préstamo *</label>
          <select v-model="form.id_tipo" required>
            <option value="" disabled>Seleccione línea...</option>
            <option v-for="t in tipos" :key="t.id_tipo" :value="t.id_tipo">
              {{ t.nombre }} (Máx: ${{ Number(t.monto_max).toLocaleString('es-CO') }} | {{ t.plazo_max }}m | {{ t.tasa }}%)
            </option>
          </select>
        </div>

        <div class="form-group"><label>Monto Solicitado ($) *</label><input v-model.number="form.monto" type="number" min="100000" step="50000" required /></div>
        <div class="form-group"><label>Plazo (Meses) *</label><input v-model.number="form.plazo_meses" type="number" min="1" max="120" required /></div>
        <div class="form-group">
          <label>Descuento por Nómina / Libranza (RF-12)</label>
          <select v-model="form.descuenta_nomina">
            <option :value="true">Sí — Descontar por nómina</option>
            <option :value="false">No — Pago directo</option>
          </select>
        </div>

        <div class="form-group" style="justify-content: flex-end">
          <button type="submit" class="btn btn-primary">Radicar Solicitud y Enviar OTP</button>
        </div>
      </form>

      <div v-if="simulacion.cuota_mensual > 0" class="sim-box mt-1">
        <div><span>Cuota Fija Mensual (Sistema Francés):</span> <strong>${{ simulacion.cuota_mensual.toLocaleString('es-CO') }}</strong></div>
        <div v-if="empleadoSeleccionado"><span>Capacidad Máxima (50% Salario):</span> <strong>${{ (empleadoSeleccionado.empleado.salario * 0.5).toLocaleString('es-CO') }}</strong></div>
      </div>
    </div>

    <div class="card">
      <h3>Préstamos Radicados, Doble Firma (Empleado + Gerente) y Pagaré PDF</h3>
      <div v-if="prestamos.length === 0" class="empty-msg">No hay préstamos registrados todavía.</div>
      <div v-else class="table-wrap mt-1">
        <table>
          <thead>
            <tr>
              <th>#</th><th>Solicitante</th><th>Tipo / Monto</th><th>Plazo / Cuota</th>
              <th>Libranza</th><th>Firma Empleado</th><th>Firma Gerente</th><th>Estado</th><th>Documentos</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="p in prestamos" :key="p.id_prestamo">
              <td><strong>#{{ p.id_prestamo }}</strong></td>
              <td>{{ p.empleado?.nombres }} {{ p.empleado?.apellidos }}<br /><small>{{ p.empleado?.documento }}</small></td>
              <td>{{ p.tipo_nombre }}<br /><strong>${{ Number(p.monto).toLocaleString('es-CO') }}</strong></td>
              <td>{{ p.plazo_meses }}m ({{ p.tasa }}%)<br /><strong>${{ Number(p.cuota_mensual).toLocaleString('es-CO') }}/mes</strong></td>
              <td>
                <button class="badge" :class="p.descuenta_nomina ? 'badge-info' : 'badge-neutral'" style="border:none;cursor:pointer" @click="cambiarLibranza(p)">
                  {{ p.descuenta_nomina ? 'SÍ (Libranza)' : 'NO' }}
                </button>
              </td>
              <td>
                <template v-for="f in [firmaPorRol(p, 'empleado')]" :key="f?.id_firma">
                  <button v-if="f && f.estado !== 'firmado'" class="btn btn-whatsapp btn-sm" @click="$emit('abrir-otp', f)">Firmar Empleado</button>
                  <span v-else class="badge badge-success">Firmado ({{ f?.codigo_otp }})</span>
                </template>
              </td>
              <td>
                <template v-for="f in [firmaPorRol(p, 'gerente')]" :key="f?.id_firma">
                  <button v-if="f && f.estado !== 'firmado'" class="btn btn-whatsapp btn-sm" @click="$emit('abrir-otp', f)">Firmar Gerente</button>
                  <span v-else class="badge badge-success">Firmado ({{ f?.codigo_otp }})</span>
                </template>
              </td>
              <td>
                <span class="badge" :class="{ 'badge-warning': p.estado === 'solicitado', 'badge-success': p.estado === 'aprobado', 'badge-info': p.estado === 'en_pago' }">
                  {{ p.estado.toUpperCase() }}
                </span>
              </td>
              <td class="actions-cell">
                <button class="btn btn-outline btn-sm" @click="prestamoPlanActivo = p">Ver Plan</button>
                <button class="btn btn-primary btn-sm" :disabled="p.estado === 'solicitado'" @click="descargarPDF(p)">PDF Pagaré</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <div v-if="prestamoPlanActivo" class="card border-info">
      <div class="section-head">
        <h3>Tabla de Amortización — Préstamo #{{ prestamoPlanActivo.id_prestamo }}</h3>
        <button class="btn btn-outline btn-sm" @click="prestamoPlanActivo = null">Cerrar Plan</button>
      </div>
      <div class="table-wrap mt-1" style="max-height: 340px">
        <table>
          <thead><tr><th>Mes</th><th>Cuota Fija ($)</th><th>Interés ($)</th><th>Abono Capital ($)</th><th>Saldo Restante ($)</th></tr></thead>
          <tbody>
            <tr v-for="row in prestamoPlanActivo.plan" :key="row.numero">
              <td>{{ row.numero }}</td>
              <td>${{ Number(row.valor).toLocaleString('es-CO') }}</td>
              <td>${{ Number(row.interes).toLocaleString('es-CO') }}</td>
              <td>${{ Number(row.abono).toLocaleString('es-CO') }}</td>
              <td><strong>${{ Number(row.saldo).toLocaleString('es-CO') }}</strong></td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  listarTiposPrestamo, actualizarTipoPrestamo, listarAfiliaciones,
  calcularAmortizacion, solicitarPrestamo, listarPrestamos, alternarLibranzaPrestamo
} from '@/services/femService'
import { exportarPrestamoPDF } from '@/services/pdfService'

const emit = defineEmits(['notificar', 'abrir-otp'])
const tipos = ref([])
const afiliaciones = ref([])
const prestamos = ref([])
const prestamoPlanActivo = ref(null)
const form = ref({ id_empleado: '', id_tipo: '', monto: 5000000, plazo_meses: 12, descuenta_nomina: true })

const afiliadosActivos = computed(() => afiliaciones.value.filter(af => af.empleado && af.empleado.activo))
const tipoSeleccionado = computed(() => tipos.value.find(t => t.id_tipo === Number(form.value.id_tipo)))
const empleadoSeleccionado = computed(() => afiliaciones.value.find(a => a.id_empleado === Number(form.value.id_empleado)))
const simulacion = computed(() => {
  if (!tipoSeleccionado.value || !form.value.monto || !form.value.plazo_meses) return { cuota_mensual: 0, plan: [] }
  return calcularAmortizacion(form.value.monto, tipoSeleccionado.value.tasa, form.value.plazo_meses)
})

async function recargar() {
  const [t, a, p] = await Promise.all([listarTiposPrestamo(), listarAfiliaciones(), listarPrestamos()])
  tipos.value = t
  afiliaciones.value = a
  prestamos.value = p
}

onMounted(recargar)
defineExpose({ recargar })

function firmaPorRol(prestamo, rol) {
  return prestamo.firmas?.find(f => f.firmante === rol)
}

async function guardarParametroTipo(t) {
  try {
    await actualizarTipoPrestamo(t.id_tipo, t)
    await recargar()
    emit('notificar', { mensaje: `Parámetros de ${t.nombre} actualizados.`, tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

async function radicarPrestamo() {
  try {
    await solicitarPrestamo(form.value)
    await recargar()
    emit('notificar', { mensaje: 'Préstamo radicado. Códigos OTP enviados por WhatsApp vía Twilio.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}

async function cambiarLibranza(p) {
  await alternarLibranzaPrestamo(p.id_prestamo)
  await recargar()
}

function descargarPDF(p) {
  try {
    exportarPrestamoPDF(p)
    emit('notificar', { mensaje: 'Pagaré firmado exportado en PDF.', tipo: 'success' })
  } catch (err) {
    emit('notificar', { mensaje: err.message, tipo: 'error' })
  }
}
</script>

<style scoped>
.modulo-grid { display: flex; flex-direction: column; gap: 1.25rem; }
.section-head { display: flex; justify-content: space-between; align-items: center; }
.mini-input { width: 120px; padding: 0.35rem 0.5rem; border: 1px solid var(--color-border); border-radius: var(--radius-sm); }
.sim-box { background: var(--color-primary-light); border-radius: var(--radius-sm); padding: 0.85rem 1rem; display: flex; flex-wrap: wrap; justify-content: space-between; gap: 1rem; color: var(--color-primary-dark); }
.actions-cell { display: flex; gap: 0.4rem; }
.mt-1 { margin-top: 0.9rem; }
.border-info { border: 2px solid var(--color-primary); }
.empty-msg { color: var(--color-text-muted); margin-top: 0.5rem; }
</style>
