<template>
  <div v-if="firma" class="modal-backdrop" @click.self="$emit('cerrar')">
    <div class="modal-box card">
      <div class="modal-header">
        <div class="header-title-wrap">
          <span class="wa-badge">Twilio WhatsApp API</span>
          <h3>Firma Digital con Código OTP</h3>
        </div>
        <button class="close-btn" @click="$emit('cerrar')" title="Cerrar">&times;</button>
      </div>

      <div class="whatsapp-info-box">
        <div class="wa-title">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
          </svg>
          Código enviado al WhatsApp +57 {{ firma.celular_destino }}
        </div>
        <p class="wa-msg">
          Firmante: <strong>{{ firma.firmante_nombre }}</strong>
          <span class="role-pill">{{ firma.firmante.toUpperCase() }}</span>
        </p>
        <small class="wa-hint">
          Revisa tu chat de WhatsApp (Sandbox Twilio). El código de 6 dígitos tiene vigencia de 10 minutos (RN-06).
        </small>
      </div>

      <form @submit.prevent="confirmarFirma" class="otp-form">
        <div class="form-group">
          <label>Ingrese el código de 6 dígitos recibido</label>
          <input
            v-model="codigoInput"
            type="text"
            inputmode="numeric"
            maxlength="6"
            placeholder="000000"
            required
            class="otp-input"
          />
        </div>

        <div class="modal-actions">
          <button type="button" class="btn btn-outline btn-sm" @click="$emit('reenviar', firma.id_firma)">
            Reenviar por WhatsApp
          </button>
          <button type="submit" class="btn btn-whatsapp">
            Validar y Firmar Documento
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import Swal from 'sweetalert2'

const props = defineProps({
  firma: { type: Object, default: null }
})
const emit = defineEmits(['cerrar', 'validar', 'reenviar'])

const codigoInput = ref('')

watch(
  () => props.firma,
  () => {
    codigoInput.value = ''
  }
)

function confirmarFirma() {
  const limpio = codigoInput.value.trim()
  if (limpio.length !== 6) {
    Swal.fire({
      icon: 'warning',
      title: 'Código incompleto',
      text: 'Por favor ingresa los 6 dígitos enviados a tu WhatsApp.',
      confirmButtonColor: '#0f172a'
    })
    return
  }
  emit('validar', { id_firma: props.firma.id_firma, codigo: limpio })
}
</script>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.65);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}
.modal-box {
  width: 100%;
  max-width: 470px;
  border-radius: 18px;
  padding: 1.75rem;
  box-shadow: 0 25px 50px -12px rgba(15, 23, 42, 0.25);
  background: #0b1230;
  border: 1px solid #29345f;
  color: #f5f7ff;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 1.15rem;
}
.wa-badge {
  display: inline-block;
  font-size: 0.7rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.06em;
  background: #dcfce7;
  color: #15803d;
  padding: 0.2rem 0.6rem;
  border-radius: 999px;
  margin-bottom: 0.3rem;
}
.close-btn {
  background: #111a3d;
  border: none;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  font-size: 1.35rem;
  line-height: 1;
  color: #99a4c7;
  cursor: pointer;
}
.close-btn:hover {
  background: #202a58;
  color: #f5f7ff;
}
.whatsapp-info-box {
  background: rgba(50, 197, 244, 0.10);
  border: 1px solid rgba(50, 197, 244, 0.28);
  border-left: 4px solid var(--color-whatsapp);
  padding: 1rem;
  border-radius: 12px;
  margin-bottom: 1.25rem;
}
.wa-title {
  display: flex;
  align-items: center;
  gap: 0.45rem;
  font-size: 0.82rem;
  font-weight: 700;
  color: #32c5f4;
  margin-bottom: 0.4rem;
}
.wa-msg {
  font-size: 0.94rem;
  color: #f5f7ff;
  margin: 0 0 0.4rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}
.role-pill {
  font-size: 0.72rem;
  font-weight: 700;
  background: #202a58;
  color: #fff;
  padding: 0.15rem 0.5rem;
  border-radius: 6px;
}
.wa-hint {
  display: block;
  color: #99a4c7;
  font-size: 0.8rem;
  line-height: 1.4;
}
.otp-input {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 1.5rem;
  letter-spacing: 0.45em;
  text-align: center;
  font-weight: 800;
  padding: 0.75rem;
}
.modal-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.75rem;
  margin-top: 1.25rem;
}
</style>
