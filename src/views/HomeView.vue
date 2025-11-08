<template>
  <div>
    <!-- Main Content -->
    <div class="w-full flex justify-center py-12">
      <div class="bg-white rounded-lg shadow-2xl p-12 max-w-2xl w-full mx-4">
        <!-- Welcome Section -->
        <div class="text-center mb-12">
          <h1 class="text-4xl font-bold mb-3">
            Welcome to
            <span class="text-blue-600">Accommodation App</span>
          </h1>
          <p class="text-gray-600 text-lg">
            Let's stay with us! Discover, book, and manage your perfect stay effortlessly!
          </p>
        </div>

        <!-- Platform Statistics -->
        <div class="mb-12">
          <h2 class="text-2xl font-bold text-center text-gray-800 mb-8">Platform Statistics</h2>
          
          <div class="grid grid-cols-2 gap-6">
            <!-- Total Properties Card -->
            <div class="bg-blue-50 rounded-lg p-6 border border-blue-100">
              <div class="flex items-start justify-between">
                <div>
                  <p class="text-gray-600 text-sm font-medium">Total Properties</p>
                  <p class="text-4xl font-bold text-blue-600 mt-2">{{ stats.totalProperties }}</p>
                  <p class="text-gray-500 text-xs mt-2">All registered properties</p>
                </div>
                <span class="text-4xl">🏨</span>
              </div>
            </div>

            <!-- Total Bookings Card -->
            <div class="bg-blue-50 rounded-lg p-6 border border-blue-100">
              <div class="flex items-start justify-between">
                <div>
                  <p class="text-gray-600 text-sm font-medium">Total Bookings</p>
                  <p class="text-4xl font-bold text-blue-600 mt-2">{{ stats.totalBookings }}</p>
                  <p class="text-gray-500 text-xs mt-2">All recorded bookings</p>
                </div>
                <span class="text-4xl">📅</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="flex gap-4 justify-center">
          <RouterLink to="/property" class="w-1/2">
            <VButton class="bg-blue-600 text-white hover:bg-blue-700">
              See Properties
            </VButton>
          </RouterLink>
          <RouterLink to="/bookings" class="w-1/2">
            <VButton class="bg-blue-600 text-white hover:bg-blue-700">
              See Bookings
            </VButton>
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import VButton from '@/components/common/VButton.vue'
import { dashboardService } from '@/services/dashboard.service'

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
/* Tailwind CSS handles all styling */
</style>