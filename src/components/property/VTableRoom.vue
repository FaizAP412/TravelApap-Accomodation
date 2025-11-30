<!-- filepath: /Users/faizakrampribadi/Documents/APAP/accomodation-app/ti-fe-2306221352/src/components/property/VTableRoom.vue -->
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
              <!-- Book Button - Only for customers and if room is available -->
              <RouterLink 
                v-if="canBook && room.availabilityStatus === 1"
                :to="getBookingRoute(room.roomID)"
                class="flex-1"
              >
                <VButton
                  class="bg-blue-600 text-white hover:bg-blue-700 w-full"
                >
                  Book
                </VButton>
              </RouterLink>
              
              <!-- Placeholder if not available or not customer -->
              <div v-else-if="!canBook || room.availabilityStatus !== 1" class="flex-1">
                <VButton
                  disabled
                  class="w-full px-4 py-2 bg-gray-300 text-gray-500 rounded cursor-not-allowed"
                >
                  {{ !canBook ? 'Login to Book' : 'Unavailable' }}
                </VButton>
              </div>

              <!-- Maintenance Button - Only for admin or property owner -->
              <div v-if="canMaintain" class="flex-1">
                <VButton
                  @click="$emit('maintenance', room)"
                  class="w-full px-4 py-2 bg-yellow-500 text-white hover:bg-yellow-600 rounded"
                >
                  Maintenance
                </VButton>
              </div> 
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import VButton from '@/components/common/VButton.vue'
import type { Room, RoomType } from '@/interfaces/property.interface'
import { isCustomer, canManageProperty } from '@/lib/rbac'

interface Props {
  roomTypes: RoomType[]
  checkInDate?: string
  checkOutDate?: string
  propertyOwnerId?: string
}

const props = withDefaults(defineProps<Props>(), {
  checkInDate: '',
  checkOutDate: '',
  propertyOwnerId: ''
})

defineEmits<{
  book: [room: Room]
  maintenance: [room: Room]
}>()

// Check if user can book (customer only)
const canBook = isCustomer()

// Check if user can manage maintenance (admin or property owner)
const canMaintain = computed(() => {
  return canManageProperty(props.propertyOwnerId)
})

// Generate booking route dengan proper params dan query
const getBookingRoute = computed(() => {
  return (roomId: string) => {
    const query: Record<string, string> = {}
    
    if (props.checkInDate) query.checkIn = props.checkInDate
    if (props.checkOutDate) query.checkOut = props.checkOutDate
    
    return {
      name: 'accomodation-booking-create',
      params: { roomId },
      query
    }
  }
})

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