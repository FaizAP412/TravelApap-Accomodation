<template>
  <div class="flex items-end gap-4 mb-4">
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
      <VButton
        @click="onClear"
        variant="secondary"
      >
        Clear
        </VButton>
      <VButton
        @click="onApply"
        variant="primary"
        :disabled="!localCheckIn || !localCheckOut"
      >
        Apply
        </VButton>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import VButton from '../../components/common/VButton.vue'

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
  
  emit('apply', localCheckIn.value, localCheckOut.value)
}

function onClear() {
  localCheckIn.value = ''
  localCheckOut.value = ''
  emit('clear')
}
</script>