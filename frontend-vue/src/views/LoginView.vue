<template>
  <div class="auth-page">
    <NavBar />

    <main class="login-container">
      <div class="login-card">
        <div class="card-header">
          <div class="shield-badge">
            <svg xmlns="http://www.w3.org/2000/svg" width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
            </svg>
          </div>
          <span class="tag-badge">Panel Administrativo</span>
          <h1>Sistema FEM</h1>
          <p class="subtitle">Ingresa tus credenciales para acceder a la gestión del fondo.</p>
        </div>

        <form @submit.prevent="entrar" class="auth-form">
          <div class="input-group">
            <label for="usuario">Correo electrónico</label>
            <input
              id="usuario"
              v-model="usuario"
              type="email"
              placeholder="correo@dominio.com"
              required
              :disabled="cargando"
            />
          </div>

          <div class="input-group">
            <label for="password">Contraseña</label>
            <input
              id="password"
              v-model="password"
              type="password"
              placeholder="••••••••"
              required
              :disabled="cargando"
            />
          </div>

          <button type="submit" class="btn-submit" :disabled="cargando">
            <span v-if="cargando" class="loader"></span>
            <span v-else>Iniciar Sesión</span>
          </button>
        </form>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import Swal from 'sweetalert2'
import NavBar from '@/components/NavBar.vue'
import { iniciarSesion } from '@/sesion'
import { loginBackend } from '@/services/femService'

const router = useRouter()
const usuario = ref('')
const password = ref('')
const cargando = ref(false)

async function entrar() {
  cargando.value = true
  try {
    const user = await loginBackend(usuario.value, password.value)
    iniciarSesion(user)

    await Swal.fire({
      icon: 'success',
      title: 'Acceso concedido',
      text: `Bienvenido, ${user.nombre}`,
      timer: 1400,
      showConfirmButton: false
    })

    router.push('/admin')
  } catch (err) {
    Swal.fire({
      icon: 'error',
      title: 'Error de autenticación',
      text: err.message || 'Verifica tu correo y contraseña.',
      confirmButtonColor: '#7c4dff'
    })
  } finally {
    cargando.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: radial-gradient(circle at 75% 20%, rgba(124, 77, 255, 0.22) 0%, #050817 48%, #080d25 100%);
  display: flex;
  flex-direction: column;
}

.login-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 2.5rem 1rem;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: rgba(11, 18, 48, 0.97);
  border: 1px solid #29345f;
  border-radius: 22px;
  padding: 2.5rem 2rem;
  box-shadow: 0 25px 50px -15px rgba(0, 0, 0, 0.55);
}

.card-header {
  text-align: center;
  margin-bottom: 1.75rem;
}

.shield-badge {
  width: 56px;
  height: 56px;
  margin: 0 auto 1rem;
  border-radius: 16px;
  background: linear-gradient(135deg, #ec3ec8, #7c4dff 62%, #4f7cff);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 12px 24px -6px rgba(124, 77, 255, 0.38);
}

.tag-badge {
  display: inline-block;
  font-size: 0.72rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #b7a2ff;
  background: rgba(124, 77, 255, 0.16);
  padding: 0.25rem 0.75rem;
  border-radius: 999px;
  margin-bottom: 0.5rem;
}

.card-header h1 {
  font-size: 1.7rem;
  font-weight: 800;
  color: #f5f7ff;
  margin: 0.2rem 0 0.45rem;
}

.subtitle {
  color: #99a4c7;
  font-size: 0.9rem;
  margin: 0;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 1.15rem;
}

.input-group label {
  display: block;
  font-size: 0.85rem;
  font-weight: 600;
  color: #dfe5ff;
  margin-bottom: 0.4rem;
}

.input-group input {
  width: 100%;
  box-sizing: border-box;
  border: 1.5px solid #29345f;
  border-radius: 12px;
  padding: 0.85rem 1rem;
  font-size: 0.95rem;
  color: #f5f7ff;
  background: #111a3d;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.input-group input:focus {
  border-color: #7c4dff;
  box-shadow: 0 0 0 4px rgba(124, 77, 255, 0.16);
}

.btn-submit {
  width: 100%;
  margin-top: 0.5rem;
  padding: 0.92rem;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, #ec3ec8, #7c4dff 62%, #4f7cff);
  color: #ffffff;
  font-size: 0.98rem;
  font-weight: 700;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: transform 0.15s, box-shadow 0.2s;
}

.btn-submit:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px -6px rgba(124, 77, 255, 0.45);
}

.btn-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loader {
  width: 20px;
  height: 20px;
  border: 2.5px solid rgba(255, 255, 255, 0.3);
  border-top-color: #ffffff;
  border-radius: 50%;
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
