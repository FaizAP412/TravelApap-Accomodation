<template>
  <div v-if="isOpen" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-lg p-8 w-full max-w-md">
      <!-- Header -->
      <h2 class="text-xl font-bold text-gray-800 mb-6">Add Maintenance</h2>

      <!-- Error Messages -->
      <div v-if="error" class="mb-4 p-3 bg-red-100 border border-red-400 rounded-lg">
        <p class="text-red-700 text-sm font-medium">{{ error }}</p>
      </div>

      <!-- Form -->
      <form @submit.prevent="onSubmit" class="space-y-6">
        <!-- Start DateTime -->
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-2">
            Start
            <span class="text-red-500">*</span>
          </label>
          <div class="flex gap-2">
            <!-- Start Date -->
            <div class="flex-1">
              <input
                v-model="startDate"
                type="date"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
                required
              />
            </div>
            <!-- Start Time -->
            <div class="flex-1">
              <input
                v-model="startTime"
                type="time"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
                required
              />
            </div>
          </div>
          <p v-if="errors.maintenanceStart" class="text-red-500 text-xs mt-1">
            {{ errors.maintenanceStart }}
          </p>
        </div>

        <!-- End DateTime -->
        <div>
          <label class="block text-sm font-medium text-gray-700 mb-2">
            End
            <span class="text-red-500">*</span>
          </label>
          <div class="flex gap-2">
            <!-- End Date -->
            <div class="flex-1">
              <input
                v-model="endDate"
                type="date"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
                required
              />
            </div>
            <!-- End Time -->
            <div class="flex-1">
              <input
                v-model="endTime"
                type="time"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 text-sm"
                required
              />
            </div>
          </div>
          <p v-if="errors.maintenanceEnd" class="text-red-500 text-xs mt-1">
            {{ errors.maintenanceEnd }}
          </p>
        </div>

        <!-- Actions -->
        <div class="flex gap-3 pt-4">
          <button
            type="button"
            @click="onCancel"
            class="flex-1 px-4 py-2 bg-gray-400 text-white rounded-lg hover:bg-gray-500 font-medium text-sm"
          >
            Cancel
          </button>
          <button
            type="submit"
            :disabled="loading"
            class="flex-1 px-4 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-400 font-medium text-sm"
          >
            {{ loading ? 'Scheduling...' : 'OK' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Room } from '@/interfaces/property.interface'

interface Props {
  isOpen: boolean
  room: Room | null
  loading: boolean
}

interface Emits {
  (e: 'submit', data: { roomID: string; maintenanceStart: string; maintenanceEnd: string }): void
  (e: 'cancel'): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const startDate = ref('')
const startTime = ref('10:00')
const endDate = ref('')
const endTime = ref('14:00')
const error = ref('')
const errors = ref({
  maintenanceStart: '',
  maintenanceEnd: ''
})

// Initialize dates when modal opens
watch(
  () => props.isOpen,
  (newVal) => {
    if (newVal) {
      // Set default dates to today
      const today = new Date().toISOString().split('T')[0] || ''
      startDate.value = today
      endDate.value = today
      startTime.value = '10:00'
      endTime.value = '14:00'
      error.value = ''
      errors.value = { maintenanceStart: '', maintenanceEnd: '' }
    }
  }
)

function validateDates(): boolean {
  errors.value = {
    maintenanceStart: '',
    maintenanceEnd: ''
  }
  error.value = ''

  if (!startDate.value) {
    errors.value.maintenanceStart = 'Start date is required'
    return false
  }

  if (!startTime.value) {
    errors.value.maintenanceStart = 'Start time is required'
    return false
  }

  if (!endDate.value) {
    errors.value.maintenanceEnd = 'End date is required'
    return false
  }

  if (!endTime.value) {
    errors.value.maintenanceEnd = 'End time is required'
    return false
  }

  const startDateTime = new Date(`${startDate.value}T${startTime.value}`)
  const endDateTime = new Date(`${endDate.value}T${endTime.value}`)

  if (endDateTime <= startDateTime) {
    error.value = 'End date and time must be after start date and time'
    return false
  }

  return true
}

function formatDateTime(dateString: string, timeString: string): string {
  return `${dateString}T${timeString}:00`
}

function onSubmit() {
  if (!validateDates() || !props.room) {
    return
  }

  const startDateTime = formatDateTime(startDate.value, startTime.value)
  const endDateTime = formatDateTime(endDate.value, endTime.value)

  emit('submit', {
    roomID: props.room.roomID,
    maintenanceStart: startDateTime,
    maintenanceEnd: endDateTime
  })
}

function onCancel() {
  startDate.value = ''
  startTime.value = '10:00'
  endDate.value = ''
  endTime.value = '14:00'
  error.value = ''
  errors.value = { maintenanceStart: '', maintenanceEnd: '' }
  emit('cancel')
}

defineExpose({
  reset: () => {
    startDate.value = ''
    startTime.value = '10:00'
    endDate.value = ''
    endTime.value = '14:00'
    error.value = ''
    errors.value = { maintenanceStart: '', maintenanceEnd: '' }
  },
  setError: (message: string) => {
    error.value = message
  }
})
</script>

<style scoped>
/* Tailwind CSS handles all styling */
</style>