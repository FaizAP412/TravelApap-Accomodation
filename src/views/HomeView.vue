<template>
  <div class="w-full min-h-screen bg-gradient-to-b from-green-50 to-white">
    <!-- Main Content -->
    <div class="w-full flex flex-col items-center justify-center py-16 px-4">
      <!-- Title Section -->
      <div class="text-center mb-8">
        <h1 class="text-5xl font-bold mb-4">
          <span class="text-gray-800">Travel</span><span class="text-green-500">APAP</span>
        </h1>
        <p class="text-gray-600 text-lg">
          Your one-stop platform for all travel needs
        </p>
      </div>

      <!-- Subtitle -->
      <p class="text-gray-500 text-md mb-10">Choose a service to get started</p>

      <!-- Service Cards Grid -->
      <div class="grid grid-cols-3 gap-6 max-w-3xl mb-12">
        <!-- Vehicle Rental Card -->
        <a :href="serviceUrls.vehicleRental" class="service-card bg-green-500 hover:bg-green-600">
          <span class="text-5xl mb-3">🚗</span>
          <span class="text-white font-semibold text-lg">Vehicle Rental</span>
        </a>

        <!-- Flight Card -->
        <a :href="serviceUrls.flight" class="service-card bg-blue-500 hover:bg-blue-600">
          <span class="text-5xl mb-3">✈️</span>
          <span class="text-white font-semibold text-lg">Flight</span>
        </a>

        <!-- Tour Package Card -->
        <a :href="serviceUrls.tourPackage" class="service-card bg-orange-500 hover:bg-orange-600">
          <span class="text-5xl mb-3">🏝️</span>
          <span class="text-white font-semibold text-lg">Tour Package</span>
        </a>

        <!-- Insurance Card -->
        <a :href="serviceUrls.insurance" class="service-card bg-purple-500 hover:bg-purple-600">
          <span class="text-5xl mb-3">🛡️</span>
          <span class="text-white font-semibold text-lg">Insurance</span>
        </a>

        <!-- Accommodation Card (Current App - Highlighted) -->
        <RouterLink to="/property" class="service-card bg-red-500 hover:bg-red-600">
          <span class="text-5xl mb-3">🏨</span>
          <span class="text-white font-semibold text-lg">Accommodation</span>
        </RouterLink>
      </div>

      <!-- Platform Statistics (Optional - Smaller) -->
      <div class="flex gap-8 text-center">
        <div class="bg-white rounded-lg shadow-md p-4 min-w-[140px]">
          <p class="text-3xl font-bold text-blue-600">{{ stats.totalProperties }}</p>
          <p class="text-gray-500 text-sm">Properties</p>
        </div>
        <div class="bg-white rounded-lg shadow-md p-4 min-w-[140px]">
          <p class="text-3xl font-bold text-blue-600">{{ stats.totalBookings }}</p>
          <p class="text-gray-500 text-sm">Bookings</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { dashboardService } from '@/services/dashboard.service'

// Service URLs - Update these with actual deployed URLs
const serviceUrls = ref({
  vehicleRental: import.meta.env.VITE_VEHICLE_RENTAL_URL || 'http://localhost:5173',
  flight: import.meta.env.VITE_FLIGHT_URL || 'http://localhost:5174',
  tourPackage: import.meta.env.VITE_TOUR_PACKAGE_URL || 'http://localhost:5175',
  insurance: import.meta.env.VITE_INSURANCE_URL || 'http://localhost:5176',
})

const stats = ref({
  totalProperties: 0,
  totalBookings: 0
})

const fetchDashboardStats = async () => {
  const data = await dashboardService.getDashboardStats()
  if (data?.success) {
    stats.value = {
      totalProperties: data.totalProperties,
      totalBookings: data.totalBookings
    }
  }
}

onMounted(() => {
  fetchDashboardStats()
})
</script>

<style scoped>
@reference "@/assets/main.css";

.service-card {
  @apply flex flex-col items-center justify-center p-8 rounded-2xl cursor-pointer transition-all duration-300 transform hover:scale-105 hover:shadow-xl;
  min-height: 160px;
  min-width: 160px;
  text-decoration: none;
}
</style>