<template>
  <header class="admin-header">
    <div>
      <h1>Panel administrativo</h1>
      <p>Gestión integral del Fondo de Empleados</p>
    </div>
    <button class="sync-button" type="button" @click="$emit('sincronizar')">
      <span class="material-symbols-outlined">sync</span>
      <span>Sincronizar datos</span>
    </button>
  </header>
</template>

<script setup>
defineEmits(['sincronizar'])
</script>

<style scoped>
.admin-header {
  min-height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 32px;
  background: #070b20;
  border-bottom: 1px solid #29345f;
}
h1 {
  color: #f5f7ff;
  font-size: 24px;
  line-height: 1.2;
  font-weight: 700;
  margin: 0;
}
p {
  color: #99a4c7;
  font-size: 13px;
  margin: 2px 0 0;
}
.sync-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 40px;
  padding: 0 16px;
  border: 0;
  border-radius: 8px;
  background: linear-gradient(135deg, #ec3ec8, #7c4dff 62%, #4f7cff);
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}
.sync-button:hover {
  background: linear-gradient(135deg, #d72db5, #6a3de8 62%, #416de8);
}
.sync-button .material-symbols-outlined {
  font-size: 18px;
}
@media (max-width: 600px) {
  .admin-header {
    padding: 14px 16px;
  }
  h1 {
    font-size: 20px;
  }
  .sync-button span:last-child {
    display: none;
  }
  .sync-button {
    width: 40px;
    padding: 0;
  }
}
</style>
