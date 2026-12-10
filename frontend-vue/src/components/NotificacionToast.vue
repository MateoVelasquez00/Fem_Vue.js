<template>
  <transition name="fade">
    <div v-if="mensaje" class="toast" :class="`toast-${tipo}`">
      <span>{{ mensaje }}</span>
      <button class="toast-close" @click="$emit('cerrar')">&times;</button>
    </div>
  </transition>
</template>

<script setup>
defineProps({
  mensaje: { type: String, default: '' },
  tipo: { type: String, default: 'info' }
})
defineEmits(['cerrar'])
</script>

<style scoped>
.toast {
  position: fixed;
  bottom: 1.5rem;
  right: 1.5rem;
  z-index: 9999;
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding: 0.85rem 1.15rem;
  border-radius: var(--radius-md);
  color: #fff;
  font-weight: 600;
  box-shadow: var(--shadow-md);
  max-width: 440px;
}
.toast-success { background: linear-gradient(135deg, #32c5f4, #4f7cff); }
.toast-error { background: linear-gradient(135deg, #ff5c7c, #ec3ec8); }
.toast-info { background: linear-gradient(135deg, #7c4dff, #4f7cff); }
.toast-close {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 1.25rem;
  cursor: pointer;
}
</style>
