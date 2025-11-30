<script setup lang="ts">
import { RouterLink, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth/auth.store'
import VLogoutButton from '@/components/auth/VLogoutButton.vue'
import VButton from '@/components/common/VButton.vue'
import { computed } from 'vue'

const route = useRoute()
const authStore = useAuthStore()

const authBase = (import.meta.env.VITE_AUTH_URL as string) || ''

const loginHref = computed(() => {
  const next = window.location.href 
  const base = authBase ? authBase.replace(/\/$/, '') : window.location.origin
  return `${base}/login?next=${encodeURIComponent(next)}`
})

const getLinkClass = (path: string) => {
  return route.path === path ? 'text-pink-600' : 'text-black hover:text-pink-600'
}
</script>

<template>
  <header class="fixed top-0 left-0 right-0 flex items-center w-full gap-4 px-6 py-4 bg-white shadow-md z-50">
    <RouterLink to="/" class="text-xl font-bold text-pink-600">TravelAPAP</RouterLink>

    <nav class="flex gap-4 ml-6">
      <RouterLink to="/property" :class="getLinkClass('/property')">Property</RouterLink>
      <RouterLink to="/bookings" :class="getLinkClass('/bookings')">Booking</RouterLink>
      <RouterLink to="/bookings/revenue/chart" :class="getLinkClass('/bookings/revenue/chart')">Statistics</RouterLink>
      <RouterLink to="/tickets" :class="getLinkClass('/tickets')">Support</RouterLink>
    </nav>
    
    <!-- Auth Section -->
    <div class="ml-auto flex items-center gap-2">
      <VLogoutButton v-if="authStore.isAuthenticated" />
      <a v-else :href="loginHref" class="inline-block">
        <VButton class="bg-pink-600 hover:bg-pink-700 text-white px-6 py-2">
          Login
        </VButton>
      </a>
    </div>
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