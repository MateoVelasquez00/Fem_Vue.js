<template>
  <div class="landing">
    <NavBar />
    <section class="hero">
      <div class="container hero-content">
        <span class="pill">Plataforma Integral FEM &bull; SENA CIMM</span>
        <h1>Gestión Moderna de Ahorro, Créditos y Firma Digital por WhatsApp</h1>
        <p>
          Administre empleados afiliados, calcule planes de amortización con validación de capacidad de
          endeudamiento, apruebe préstamos con doble firma OTP vía Twilio y genere descuentos de nómina.
        </p>
        <div class="hero-actions">
          <router-link to="/login" class="btn-hero">Ingresar al Panel Operativo</router-link>
        </div>
      </div>
    </section>

    <section class="container features">
      <div class="card feature-card">
        <div class="f-icon">01</div>
        <h3>Empleados y Afiliación</h3>
        <p>Registro único por documento y celular, asignación de cargos, ahorro mensual y estado de cuenta detallado.</p>
      </div>
      <div class="card feature-card">
        <div class="f-icon">02</div>
        <h3>Préstamos y Amortización</h3>
        <p>Cálculo de cuota fija sistema francés, control estricto del 50% de endeudamiento y descuento por libranza.</p>
      </div>
      <div class="card feature-card">
        <div class="f-icon">03</div>
        <h3>Doble Firma Twilio OTP</h3>
        <p>Autorización real con código de 6 dígitos enviado por WhatsApp a empleado y gerente con pagaré PDF.</p>
      </div>
    </section>

    <Footer />
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
import Footer from '@/components/Footer.vue'
</script>

<style scoped>
.landing {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.hero {
  background: radial-gradient(circle at 75% 20%, rgba(124, 77, 255, 0.28) 0%, #050817 48%, #080d25 100%);
  color: #fff;
  padding: 5rem 0 6rem;
  text-align: center;
}
.hero-content {
  max-width: 780px;
}
.pill {
  display: inline-block;
  background: rgba(124, 77, 255, 0.16);
  border: 1px solid rgba(236, 62, 200, 0.38);
  color: #b7a2ff;
  padding: 0.35rem 0.95rem;
  border-radius: 999px;
  font-size: 0.8rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  margin-bottom: 1.15rem;
}
h1 {
  font-size: 2.35rem;
  font-weight: 800;
  line-height: 1.2;
  margin: 0 0 1.1rem;
}
.hero p {
  color: #99a4c7;
  font-size: 1.05rem;
  line-height: 1.6;
  margin: 0 auto 2rem;
  max-width: 660px;
}
.btn-hero {
  display: inline-block;
  background: linear-gradient(135deg, #ec3ec8, #7c4dff 62%, #4f7cff);
  color: #fff;
  padding: 0.9rem 1.85rem;
  border-radius: 12px;
  font-weight: 700;
  text-decoration: none;
  box-shadow: 0 12px 24px -6px rgba(124, 77, 255, 0.5);
  transition: transform 0.15s ease;
}
.btn-hero:hover {
  transform: translateY(-2px);
}
.features {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(270px, 1fr));
  gap: 1.5rem;
  margin-top: -2.75rem;
}
.feature-card {
  border-radius: 18px;
  padding: 1.75rem;
}
.f-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 10px;
  background: rgba(124, 77, 255, 0.16);
  color: #b7a2ff;
  font-weight: 800;
  font-size: 0.88rem;
  margin-bottom: 0.85rem;
}
.features h3 {
  color: #f5f7ff;
  margin-bottom: 0.5rem;
}
.features p {
  color: #99a4c7;
  font-size: 0.92rem;
  line-height: 1.5;
  margin: 0;
}
</style>
