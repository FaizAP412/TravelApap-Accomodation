<!-- filepath: /Users/faizakrampribadi/Documents/APAP/accomodation-app/ti-fe-2306221352/src/components/property/VFilterDateProperty.vue -->
<template>
  <div class="mb-6 bg-white p-4 rounded-lg shadow">
    <h3 class="font-semibold text-lg mb-4">Filter by Date</h3>
    <div class="flex items-end gap-4">
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">Check In</label>
        <input
          v-model="localCheckIn"
          type="date"
          class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
        />
      </div>
      <div>
        <label class="block text-sm font-medium text-gray-700 mb-2">Check Out</label>
        <input
          v-model="localCheckOut"
          type="date"
          class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 transition-all"
        />
      </div>
      <div class="flex gap-2">
        <button
          @click="onClear"
          type="button"
          class="px-4 py-2 bg-gray-400 text-white font-semibold rounded-lg hover:bg-gray-500 transition-colors"
        >
          Clear
        </button>
        <button
          @click="onApply"
          type="button"
          :disabled="!localCheckIn || !localCheckOut"
          class="px-4 py-2 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
        >
          Apply
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

interface Props {
  checkIn?: string
  checkOut?: string
}

const props = withDefaults(defineProps<Props>(), {
  checkIn: '',
  checkOut: '',
})

const emit = defineEmits<{
  apply: [checkIn: string, checkOut: string]
  clear: []
}>()

const localCheckIn = ref(props.checkIn)
const localCheckOut = ref(props.checkOut)

watch(() => props.checkIn, (v) => { localCheckIn.value = v })
watch(() => props.checkOut, (v) => { localCheckOut.value = v })

function onApply() {
  if (!localCheckIn.value || !localCheckOut.value) {
    alert('Please select both check-in and check-out dates')
    return
  }
  
  if (localCheckIn.value > localCheckOut.value) {
    alert('Check-in date must be before check-out date')
    return
  }
  
  console.log('✅ Applying filter:', { checkIn: localCheckIn.value, checkOut: localCheckOut.value })
  emit('apply', localCheckIn.value, localCheckOut.value)
}

function onClear() {
  localCheckIn.value = ''
  localCheckOut.value = ''
  console.log('🧹 Clearing filter')
  emit('clear')
}
</script>