<template>
  <header class="navbar">
    <div class="container nav-inner">
      <router-link to="/" class="brand">
        <span class="brand-badge">FEM</span>
        <span>Fondo de Empleados</span>
      </router-link>
      <nav class="nav-links">
        <router-link to="/">Inicio</router-link>
        <router-link v-if="estaAutenticado()" to="/admin" class="btn btn-primary btn-sm">
          Ir al Panel Operativo
        </router-link>
        <router-link v-else to="/login" class="btn btn-primary btn-sm">
          Ingresar al Sistema
        </router-link>
      </nav>
    </div>
  </header>
</template>

<script setup>
import { estaAutenticado } from '@/sesion'
</script>

<style scoped>
.navbar {
  background: #070b20;
  border-bottom: 1px solid var(--color-border);
  padding: 0.85rem 0;
  position: sticky;
  top: 0;
  z-index: 50;
}
.nav-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  text-decoration: none;
  color: #f5f7ff;
  font-weight: 800;
  font-size: 1.15rem;
}
.brand-badge {
  background: linear-gradient(135deg, #ec3ec8, #7c4dff);
  color: #fff;
  padding: 0.25rem 0.55rem;
  border-radius: var(--radius-sm);
  font-size: 0.9rem;
}
.nav-links {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}
.nav-links a:not(.btn) {
  text-decoration: none;
  color: #dfe5ff;
  font-weight: 600;
}
</style>
