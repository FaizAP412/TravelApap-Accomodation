<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { propertyService } from '@/services/property.service'
import type { CreateRoomMaintenanceRequest } from '@/interfaces/property.interface'

const route = useRoute()
const router = useRouter()

const roomId = ref<string>(route.params.roomId as string)
const loading = ref(false)
const error = ref<string | null>(null)
const successMessage = ref<string | null>(null)

// TODO: RBAC - Get from auth store (need isSuperadmin, isAccommodationOwner)
const isSuperadmin = ref(false)
const isAccommodationOwner = ref(false)

// Form fields
const maintenanceStart = ref<string>('')
const maintenanceEnd = ref<string>('')

// Get today's date in YYYY-MM-DD format for min date validation
const today = computed((): string => {
  return new Date().toISOString().split('T')[0] || ''
})

// Validation
const isFormValid = computed(() => {
  if (!maintenanceStart.value || !maintenanceEnd.value) {
    return false
  }

  const startDate = new Date(maintenanceStart.value)
  const endDate = new Date(maintenanceEnd.value)
  const todayDate = new Date(today.value)

  // Start date must be >= today
  if (startDate < todayDate) {
    return false
  }

  // End date must be after start date
  if (endDate <= startDate) {
    return false
  }

  return true
})

const errorMessage = computed(() => {
  if (!maintenanceStart.value || !maintenanceEnd.value) {
    return null
  }

  const startDate = new Date(maintenanceStart.value)
  const endDate = new Date(maintenanceEnd.value)
  const todayDate = new Date(today.value)

  if (startDate < todayDate) {
    return 'Maintenance start date must be today or later'
  }

  if (endDate <= startDate) {
    return 'Maintenance end date must be after start date'
  }

  return null
})

const calculateDays = computed(() => {
  if (!maintenanceStart.value || !maintenanceEnd.value || !isFormValid.value) {
    return 0
  }

  const startDate = new Date(maintenanceStart.value)
  const endDate = new Date(maintenanceEnd.value)
  const diffTime = Math.abs(endDate.getTime() - startDate.getTime())
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))

  return diffDays
})

const submitMaintenance = async () => {
  if (!isFormValid.value) {
    error.value = 'Please fill all fields correctly'
    return
  }

  loading.value = true
  error.value = null
  successMessage.value = null

  try {
    const maintenanceData: CreateRoomMaintenanceRequest = {
      roomID: roomId.value,
      maintenanceStart: maintenanceStart.value,
      maintenanceEnd: maintenanceEnd.value
    }

    await propertyService.createRoomMaintenance(maintenanceData)
    
    successMessage.value = 'Maintenance scheduled successfully!'
    
    // Redirect after 2 seconds
    setTimeout(() => {
      router.back()
    }, 2000)
  } catch (err: any) {
    error.value = err.message || 'Failed to schedule maintenance'
    console.error('Error scheduling maintenance:', err)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const formatDate = (dateString: string) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('id-ID', {
    weekday: 'long',
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-3xl mx-auto">
        <!-- Header -->
        <div class="flex items-center gap-4 mb-6">
          <button
            @click="goBack"
            class="bg-white p-2 rounded-lg hover:bg-gray-100 transition-colors"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
            </svg>
          </button>
          <h1 class="text-3xl font-bold text-gray-800">Schedule Maintenance</h1>
        </div>

        <!-- Success Message -->
        <div v-if="successMessage" class="bg-green-50 border border-green-200 rounded-lg p-4 mb-6">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7" />
            </svg>
            <p class="text-green-700 font-medium">{{ successMessage }}</p>
          </div>
        </div>

        <!-- Error Message -->
        <div v-if="error" class="bg-red-50 border border-red-200 rounded-lg p-4 mb-6">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12" />
            </svg>
            <p class="text-red-600">{{ error }}</p>
          </div>
        </div>

        <!-- Form -->
        <div class="bg-white rounded-lg shadow-md p-8">
          <form @submit.prevent="submitMaintenance" class="space-y-6">
            <!-- Room ID Info -->
            <div class="bg-blue-50 p-4 rounded-lg border border-blue-200">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <p class="font-semibold text-blue-900">Room Information</p>
              </div>
              <p class="text-sm text-blue-700">
                <span class="font-medium">Room ID:</span> {{ roomId }}
              </p>
            </div>

            <!-- Maintenance Start Date -->
            <div>
              <label for="maintenanceStart" class="block text-sm font-medium text-gray-700 mb-2">
                Maintenance Start Date
                <span class="text-red-500">*</span>
              </label>
              <input
                id="maintenanceStart"
                v-model="maintenanceStart"
                type="date"
                :min="today"
                required
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                :class="{ 'border-red-500': maintenanceStart && new Date(maintenanceStart) < new Date(today) }"
              />
              <p v-if="maintenanceStart" class="text-sm text-gray-600 mt-1">
                {{ formatDate(maintenanceStart) }}
              </p>
            </div>

            <!-- Maintenance End Date -->
            <div>
              <label for="maintenanceEnd" class="block text-sm font-medium text-gray-700 mb-2">
                Maintenance End Date
                <span class="text-red-500">*</span>
              </label>
              <input
                id="maintenanceEnd"
                v-model="maintenanceEnd"
                type="date"
                :min="maintenanceStart || today"
                required
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                :class="{ 'border-red-500': errorMessage }"
              />
              <p v-if="maintenanceEnd && !errorMessage" class="text-sm text-gray-600 mt-1">
                {{ formatDate(maintenanceEnd) }}
              </p>
              <p v-if="errorMessage" class="text-sm text-red-600 mt-1">
                {{ errorMessage }}
              </p>
            </div>

            <!-- Duration Display -->
            <div v-if="isFormValid" class="bg-green-50 p-4 rounded-lg border border-green-200">
              <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                  <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                    <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
                  </svg>
                  <span class="font-medium text-green-900">Maintenance Duration:</span>
                </div>
                <span class="text-xl font-bold text-green-600">{{ calculateDays }} day{{ calculateDays !== 1 ? 's' : '' }}</span>
              </div>
            </div>

            <!-- Warning Message -->
            <div class="bg-yellow-50 border border-yellow-200 rounded-lg p-4">
              <div class="flex gap-3">
                <svg class="w-5 h-5 text-yellow-600 shrink-0 mt-0.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                </svg>
                <div class="flex-1">
                  <p class="font-semibold text-yellow-900 mb-1">Important Notice</p>
                  <ul class="text-sm text-yellow-700 space-y-1 list-disc list-inside">
                    <li>The room will be unavailable for booking during maintenance period</li>
                    <li>All existing bookings during this period should be handled separately</li>
                    <li>Please ensure the maintenance dates don't conflict with existing reservations</li>
                  </ul>
                </div>
              </div>
            </div>

            <!-- Submit Buttons -->
            <div class="flex gap-4">
              <button
                type="button"
                @click="goBack"
                class="flex-1 bg-gray-300 text-gray-700 px-6 py-3 rounded-lg hover:bg-gray-400 transition-colors font-semibold"
              >
                Cancel
              </button>
              <button
                type="submit"
                :disabled="!isFormValid || loading"
                class="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold disabled:bg-gray-400 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                <svg v-if="loading" class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                {{ loading ? 'Scheduling...' : 'Schedule Maintenance' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>
