<script setup lang="ts">
import { ref, onMounted, onActivated, computed } from 'vue'
import { RouterLink } from 'vue-router'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'
import type { BookingFilter } from '@/interfaces/booking.interface'
import { isCustomer } from '@/lib/rbac'

const bookingStore = useBookingStore()

// Only Customer can create bookings
const canCreateBooking = computed(() => isCustomer())

const searchQuery = ref(bookingStore.filters.search || '')
const selectedStatus = ref<number | null>(bookingStore.filters.status || null)

const statusOptions = [
  { value: 0, label: 'Waiting for Payment', color: 'bg-yellow-100 text-yellow-800' },
  { value: 1, label: 'Payment Confirmed', color: 'bg-blue-100 text-blue-800' },
  { value: 2, label: 'Cancelled', color: 'bg-red-100 text-red-800' },
  { value: 3, label: 'Request Refund', color: 'bg-orange-100 text-orange-800' },
  { value: 4, label: 'Done', color: 'bg-green-100 text-green-800' }
]

const getStatusLabel = (status: number) => {
  const option = statusOptions.find(opt => opt.value === status)
  return option?.label || 'Unknown'
}

const getStatusColor = (status: number) => {
  const option = statusOptions.find(opt => opt.value === status)
  return option?.color || 'bg-gray-100 text-gray-800'
}

const formatDate = (dateString: string) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return date.toLocaleDateString('id-ID', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('id-ID', {
    style: 'currency',
    currency: 'IDR',
    minimumFractionDigits: 0
  }).format(value)
}

const loadBookings = async () => {
  const hasFilters = bookingStore.filters.search || bookingStore.filters.status !== null

  if (hasFilters) {
    await bookingStore.fetchBookingsByFilter(bookingStore.filters)
  } else {
    await bookingStore.fetchAllBookings()
  }
}

const fetchBookings = async () => {
  const filters: BookingFilter = {
    status: selectedStatus.value,
    search: searchQuery.value || ''
  }

  bookingStore.setFilters(filters)

  if (filters.search || filters.status !== null) {
    await bookingStore.fetchBookingsByFilter(filters)
  } else {
    await bookingStore.fetchAllBookings()
  }
}

const resetFilters = () => {
  searchQuery.value = ''
  selectedStatus.value = null
  bookingStore.clearFilters()
  bookingStore.fetchAllBookings()
}

onMounted(() => {
  loadBookings()
})

onActivated(() => {
  loadBookings()
})
</script>

<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex flex-col">
    <!-- Main Content -->
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-7xl mx-auto h-full flex flex-col">
        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
          <h1 class="text-3xl font-bold text-gray-800">Booking List</h1>
          <RouterLink v-if="canCreateBooking" to="/bookings/create">
            <button class="bg-green-600 text-white px-6 py-2 rounded-lg hover:bg-green-700 transition-colors font-semibold">
              Add Booking
            </button>
          </RouterLink>
        </div>

        <!-- Filters -->
        <div class="bg-white rounded-lg shadow-md p-6 mb-6">
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
            <!-- Status Filter -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Filter by Status</label>
              <select
                v-model.number="selectedStatus"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option :value="null">All Status</option>
                <option v-for="status in statusOptions" :key="status.value" :value="status.value">
                  {{ status.label }}
                </option>
              </select>
            </div>

            <!-- Search -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Search Booking</label>
              <input
                v-model="searchQuery"
                type="text"
                placeholder="Search property or room..."
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <!-- Action Buttons -->
            <div class="flex items-end gap-2">
              <button
                @click="fetchBookings"
                class="flex-1 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors font-semibold"
              >
                Search
              </button>
              <button
                @click="resetFilters"
                class="flex-1 bg-gray-400 text-white px-4 py-2 rounded-lg hover:bg-gray-500 transition-colors font-semibold"
              >
                Reset
              </button>
            </div>
          </div>
        </div>

        <!-- Table -->
        <div class="bg-white rounded-lg shadow-md overflow-hidden">
          <div v-if="bookingStore.loading" class="p-8 text-center text-gray-500">
            Loading bookings...
          </div>

          <div v-else-if="bookingStore.bookings.length === 0" class="p-8 text-center text-gray-500">
            No bookings found
          </div>

          <div v-else class="overflow-x-auto">
            <table class="w-full">
              <thead class="bg-blue-100 border-b border-blue-300">
                <tr>
                  <th class="px-4 py-3 text-left text-sm font-semibold text-gray-700">Booking ID</th>
                  <th class="px-4 py-3 text-left text-sm font-semibold text-gray-700">Property Name</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Room Number</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Check-in</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Check-out</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Total Price</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Status</th>
                  <th class="px-4 py-3 text-center text-sm font-semibold text-gray-700">Action</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="booking in bookingStore.bookings" :key="booking.bookingID" class="border-b border-gray-200 hover:bg-gray-50">
                  <td class="px-4 py-3 text-sm text-gray-700 font-medium">{{ booking.bookingID }}</td>
                  <td class="px-4 py-3 text-sm text-gray-700">{{ booking.propertyName }}</td>
                  <td class="px-4 py-3 text-center text-sm text-gray-700">{{ booking.roomNumber }}</td>
                  <td class="px-4 py-3 text-center text-sm text-gray-700">{{ formatDate(booking.checkInDate) }}</td>
                  <td class="px-4 py-3 text-center text-sm text-gray-700">{{ formatDate(booking.checkOutDate) }}</td>
                  <td class="px-4 py-3 text-center text-sm text-gray-700 font-semibold">{{ formatCurrency(booking.totalPrice) }}</td>
                  <td class="px-4 py-3 text-center text-sm">
                    <span :class="getStatusColor(booking.status)" class="px-3 py-1 rounded-full text-xs font-semibold inline-block">
                      {{ getStatusLabel(booking.status) }}
                    </span>
                  </td>
                  <td class="px-4 py-3 text-center">
                    <RouterLink :to="`/bookings/${booking.bookingID}`">
                      <button class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors text-sm font-semibold">
                        Detail
                      </button>
                    </RouterLink>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>