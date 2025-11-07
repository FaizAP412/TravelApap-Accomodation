<template>
  <div v-if="isOpen" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white rounded-lg shadow-xl max-w-md w-full mx-4">
      <!-- Header -->
      <div class="bg-red-50 border-b border-red-200 px-6 py-4">
        <h2 class="text-lg font-bold text-red-700">Delete Property?</h2>
      </div>

      <!-- Body -->
      <div class="px-6 py-6">
        <p class="text-gray-700 mb-4">
          Are you sure you want to deactivate this property?
        </p>
        
        <div class="bg-yellow-50 border-l-4 border-yellow-400 p-4 mb-4">
          <p class="text-sm text-yellow-800">
            <span class="font-semibold">⚠️ Warning:</span> This action cannot be undone. The property will be deactivated and no longer available for bookings.
          </p>
        </div>

        <div v-if="property" class="bg-gray-50 p-4 rounded-lg mb-4">
          <p class="text-sm text-gray-600">
            <span class="font-semibold">Property:</span>
          </p>
          <p class="text-gray-800 font-medium">{{ property.propertyName }}</p>
          <p class="text-xs text-gray-500 mt-1">ID: {{ property.propertyID }}</p>
        </div>

        <div v-if="errorMessage" class="bg-red-50 border border-red-200 rounded p-3 mb-4">
          <p class="text-sm text-red-700">{{ errorMessage }}</p>
        </div>
      </div>

      <!-- Footer -->
      <div class="bg-gray-50 border-t border-gray-200 px-6 py-4 flex gap-3 justify-end">
        <button
          @click="onCancel"
          :disabled="loading"
          class="px-4 py-2 bg-gray-300 text-gray-800 rounded-lg hover:bg-gray-400 disabled:opacity-50 font-medium transition-colors"
        >
          No, Keep It
        </button>
        <button
          @click="onConfirm"
          :disabled="loading"
          class="px-4 py-2 bg-red-600 text-white rounded-lg hover:bg-red-700 disabled:opacity-50 font-medium transition-colors flex items-center gap-2"
        >
          <span v-if="loading">⏳</span>
          <span v-else>🗑️</span>
          {{ loading ? 'Deleting...' : 'Yes, Delete' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Property } from '@/interfaces/property.interface'

interface Props {
  isOpen: boolean
  property: Property | null
  loading?: boolean
}

interface Emits {
  confirm: []
  cancel: []
}

const props = withDefaults(defineProps<Props>(), {
  loading: false
})

const emit = defineEmits<Emits>()

const errorMessage = ref('')

function onConfirm() {
  emit('confirm')
}

function onCancel() {
  errorMessage.value = ''
  emit('cancel')
}

defineExpose({
  setError: (msg: string) => {
    errorMessage.value = msg
  }
})
</script>

<style scoped>
/* Smooth animation */
@keyframes slideIn {
  from {
    opacity: 0;
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

div:first-child > div:first-child {
  animation: slideIn 0.3s ease-out;
}
</style>