<template>
  <div v-if="roomTypes.length === 0" class="text-gray-600">No room types.</div>

  <div v-for="rt in roomTypes" :key="rt.roomTypeID" class="mb-6 bg-white shadow rounded">
    <div class="px-4 py-3 border-b">
      <h3 class="font-semibold text-lg">{{ rt.name }}</h3>
      <p class="text-sm text-gray-600">{{ rt.description }}</p>
      <p class="text-sm text-gray-800 font-medium mt-1">Rp {{ formatNumber(rt.price) }}</p>
    </div>

    <div class="p-4">
      <table class="w-full table-auto">
        <thead>
          <tr class="text-left text-sm text-gray-600">
            <th class="pb-2">Nama Kamar</th>
            <th class="pb-2">Status</th>
            <th class="pb-2">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="room in rt.rooms ?? []" :key="room.roomID" class="border-t">
            <td class="py-3">{{ room.roomNumber }}</td>
            <td class="py-3">
              <span
                :class="roomAvailabilityClass(room.availabilityStatus)"
                class="px-3 py-1 rounded-full text-sm"
              >
                {{ roomAvailabilityText(room.availabilityStatus) }}
              </span>
            </td>
            <td class="py-3 flex gap-2">
              <RouterLink 
                :to="{ path: '/booking/create', query: { roomId: room.roomID } }"
                class="flex-1"
                :class="{ 'pointer-events-none': room.availabilityStatus !== 1 }"
              >
                <VButton
                  :disabled="room.availabilityStatus !== 1"
                  class="bg-blue-600 text-white hover:bg-blue-700"
                >
                  Book
                </VButton>
              </RouterLink>
              <RouterLink 
                :to="{ path: '/property/maintenance/add', query: { roomId: room.roomID } }"
                class="flex-1"
                :class="{ 'pointer-events-none': room.availabilityStatus !== 1 }"
              >
                <VButton
                  :disabled="room.availabilityStatus !== 1"
                  class="bg-yellow-500 text-white hover:bg-yellow-600"
                >
                  Maintenance
                </VButton>
              </RouterLink>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import VButton from '@/components/common/VButton.vue'
import type { RoomType } from '@/interfaces/property.interface'

defineProps<{
  roomTypes: RoomType[]
}>()

function formatNumber(n: number | string) {
  if (n == null) return '0'
  return Intl.NumberFormat('id-ID').format(Number(n))
}

function roomAvailabilityText(s: number) {
  return s === 1 ? 'Available' : 'Not available'
}

function roomAvailabilityClass(s: number) {
  return s === 1 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
}
</script>