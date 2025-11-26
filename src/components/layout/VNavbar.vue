<script setup lang="ts">
import { RouterLink, useRoute } from 'vue-router'

const route = useRoute()

const getLinkClass = (path: string) => {
  return route.path === path ? 'text-pink-600' : 'text-black hover:text-pink-600'
}
</script>

<template>
  <header class="fixed top-0 left-0 flex items-center w-full gap-4 px-3 py-4 bg-white z-50">
    <RouterLink to="/" class="text-xl font-bold text-pink-600">TravelAPAP</RouterLink>

    <nav class="flex gap-4">
      <RouterLink to="/property" :class="getLinkClass('/property')">Property</RouterLink>
      <RouterLink to="/bookings" :class="getLinkClass('/bookings')">Booking</RouterLink>
      <RouterLink to="/bookings/revenue/chart" :class="getLinkClass('/bookings/revenue/chart')">Statistics</RouterLink>
      <RouterLink to="/tickets" :class="getLinkClass('/tickets')">Support</RouterLink>
    </nav>
  </header>
</template>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.navbar-brand h1 {
  margin: 0;
  font-size: 1.8rem;
}

.brand-link {
  text-decoration: none;
  color: #667eea;
  font-weight: bold;
}

.navbar-menu {
  display: flex;
  gap: 2rem;
}

.nav-link {
  text-decoration: none;
  color: #333;
  font-weight: 500;
  transition: color 0.3s ease;
}

.nav-link:hover {
  color: #667eea;
}

@media (max-width: 768px) {
  .navbar {
    flex-direction: column;
    gap: 1rem;
  }

  .navbar-menu {
    flex-direction: column;
    gap: 0.5rem;
  }

  .nav-link {
    text-align: center;
  }
}
</style>