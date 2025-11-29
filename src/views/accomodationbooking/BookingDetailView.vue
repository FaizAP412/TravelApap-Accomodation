<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'
import type { AccommodationBooking } from '@/interfaces/booking.interface'
import { toast } from 'vue-sonner'

const router = useRouter()
const route = useRoute()
const bookingStore = useBookingStore()

const booking = ref<AccommodationBooking | null>(null)
const isLoading = ref(true)
const showPayModal = ref(false)
const showRefundModal = ref(false)
const showCancelModal = ref(false)
const isProcessing = ref(false)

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
  const day = String(date.getDate()).padStart(2, '0')
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const year = date.getFullYear()
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const formatCurrency = (value: number) => {
  return new Intl.NumberFormat('id-ID', {
    style: 'currency',
    currency: 'IDR',
    minimumFractionDigits: 0
  }).format(value)
}

const canPay = () => {
  if (!booking.value) return false
  return booking.value.status === 0 || (booking.value.status === 1 && booking.value.extraPay > 0)
}

const canUpdate = () => {
  if (!booking.value) return false
  // ✅ Update condition: status 0 dengan extraPay 0, atau status 1 dengan refund 0
  return (booking.value.status === 0 && booking.value.extraPay === 0 && booking.value.refund === 0) || 
         (booking.value.status === 1 && booking.value.refund === 0)
}

const canRefund = () => {
  if (!booking.value) return false
  return booking.value.refund > 0
}

const canCancel = () => {
  if (!booking.value) return false
  return booking.value.status === 0 || booking.value.status === 1 || booking.value.status === 3
}

const canWriteReview = () => {
  if (!booking.value) return false
  // Backend validation:
  // Status must be Payment Confirmed (1) OR Done (4)
  // AND Checkout date must have passed
  const isEligibleStatus = booking.value.status === 1 || booking.value.status === 4
  const checkoutDate = new Date(booking.value.checkOutDate)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const hasCheckedOut = checkoutDate <= today
  
  return isEligibleStatus && hasCheckedOut
}


const handleWriteReview = () => {
  if (!booking.value) return
  router.push(`/reviews/create/${booking.value.bookingID}`)
}

const handlePay = async () => {
  isProcessing.value = true
  try {
    if (!booking.value) return
    
    const result = await bookingStore.payBooking(booking.value.bookingID)
    if (result) {
      booking.value = result
      showPayModal.value = false
      toast.success('Pembayaran berhasil dikonfirmasi')
    }
  } catch (error) {
    console.error('Error paying booking:', error)
    toast.error('Gagal mengkonfirmasi pembayaran')
  } finally {
    isProcessing.value = false
  }
}

// ✅ Update: Navigate to edit page instead of modal
const handleUpdate = () => {
  if (!booking.value) return
  router.push(`/bookings/${booking.value.bookingID}/edit`)
}

const handleRefund = async () => {
  isProcessing.value = true
  try {
    if (!booking.value) return
    
    const result = await bookingStore.refundBooking(booking.value.bookingID)
    if (result) {
      booking.value = result
      showRefundModal.value = false
      toast.success('Permintaan refund berhasil dibuat')
    }
  } catch (error) {
    console.error('Error requesting refund:', error)
    toast.error('Gagal membuat permintaan refund')
  } finally {
    isProcessing.value = false
  }
}

const handleCancel = async () => {
  isProcessing.value = true
  try {
    if (!booking.value) return
    
    const result = await bookingStore.cancelBooking(booking.value.bookingID)
    if (result) {
      booking.value = result
      showCancelModal.value = false
      toast.success('Pemesanan berhasil dibatalkan')
    }
  } catch (error) {
    console.error('Error cancelling booking:', error)
    toast.error('Gagal membatalkan pemesanan')
  } finally {
    isProcessing.value = false
  }
}

const goBack = () => {
  router.push('/bookings')
}

const loadBookingDetail = async () => {
  isLoading.value = true
  try {
    const bookingId = route.params.id as string
    const result = await bookingStore.getBookingById(bookingId)
    if (result) {
      booking.value = result
    } else {
      toast.error('Gagal memuat detail pemesanan')
      goBack()
    }
  } catch (error) {
    console.error('Error loading booking:', error)
    toast.error('Terjadi kesalahan saat memuat detail pemesanan')
    goBack()
  } finally {
    isLoading.value = false
  }
}

onMounted(() => {
  loadBookingDetail()
})
</script>

<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 pt-20 pb-12">
    <div class="max-w-4xl mx-auto px-4">
      <!-- Back Button -->
      <button
        @click="goBack"
        class="mb-6 flex items-center gap-2 text-blue-600 hover:text-blue-800 font-semibold transition-colors"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
        Back to Bookings
      </button>

      <!-- Loading State -->
      <div v-if="isLoading" class="bg-white rounded-lg shadow p-8 text-center">
        <p class="text-gray-600">Loading booking details...</p>
      </div>

      <!-- Booking Detail -->
      <div v-else-if="booking" class="bg-white rounded-lg shadow-lg overflow-hidden">
        <!-- Header with Status -->
        <div class="bg-gradient-to-r from-blue-600 to-blue-800 text-white p-6">
          <div class="flex justify-between items-start">
            <div>
              <h1 class="text-3xl font-bold mb-2">Booking Details</h1>
              <p class="text-blue-100 text-lg">ID: {{ booking.bookingID }}</p>
            </div>
            <span :class="getStatusColor(booking.status)" class="px-4 py-2 rounded-lg text-sm font-bold">
              {{ getStatusLabel(booking.status) }}
            </span>
          </div>
        </div>

        <!-- Content -->
        <div class="p-8">
          <!-- Property & Room Information -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-8 mb-8">
            <div class="bg-gray-50 p-6 rounded-lg">
              <h3 class="text-lg font-bold text-gray-800 mb-4">Property & Room</h3>
              <div class="space-y-3">
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Property Name</p>
                  <p class="text-gray-900">{{ booking.propertyName }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Room Number</p>
                  <p class="text-gray-900">{{ booking.roomNumber }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Room Type</p>
                  <p class="text-gray-900">{{ booking.roomTypeName }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Capacity</p>
                  <p class="text-gray-900">{{ booking.capacity }} Person(s)</p>
                </div>
              </div>
            </div>

            <!-- Customer Information -->
            <div class="bg-gray-50 p-6 rounded-lg">
              <h3 class="text-lg font-bold text-gray-800 mb-4">Customer Information</h3>
              <div class="space-y-3">
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Customer ID</p>
                  <p class="text-gray-900">{{ booking.customerID }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Customer Name</p>
                  <p class="text-gray-900">{{ booking.customerName }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Email</p>
                  <p class="text-gray-900">{{ booking.customerEmail }}</p>
                </div>
                <div>
                  <p class="text-sm text-gray-600 font-semibold">Phone</p>
                  <p class="text-gray-900">{{ booking.customerPhone }}</p>
                </div>
              </div>
            </div>
          </div>

          <!-- Booking Duration -->
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div class="bg-blue-50 border-l-4 border-blue-600 p-4 rounded">
              <p class="text-sm text-gray-600 font-semibold">Check-In</p>
              <p class="text-gray-900 font-bold">{{ formatDate(booking.checkInDate) }}</p>
            </div>
            <div class="bg-blue-50 border-l-4 border-blue-600 p-4 rounded">
              <p class="text-sm text-gray-600 font-semibold">Check-Out</p>
              <p class="text-gray-900 font-bold">{{ formatDate(booking.checkOutDate) }}</p>
            </div>
            <div class="bg-blue-50 border-l-4 border-blue-600 p-4 rounded">
              <p class="text-sm text-gray-600 font-semibold">Total Days</p>
              <p class="text-gray-900 font-bold">{{ booking.totalDays }} Day(s)</p>
            </div>
          </div>

          <!-- Pricing Information -->
          <div class="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-lg mb-8">
            <h3 class="text-lg font-bold text-gray-800 mb-4">Pricing Information</h3>
            <div class="space-y-3">
              <div class="flex justify-between items-center pb-3 border-b border-gray-300">
                <p class="text-gray-700 font-semibold">Total Price</p>
                <p class="text-gray-900 font-bold text-lg">{{ formatCurrency(booking.totalPrice) }}</p>
              </div>
              <div v-if="booking.extraPay > 0" class="flex justify-between items-center pb-3 border-b border-gray-300">
                <p class="text-gray-700 font-semibold">Extra Payment</p>
                <p class="text-orange-600 font-bold text-lg">{{ formatCurrency(booking.extraPay) }}</p>
              </div>
              <div v-if="booking.refund > 0" class="flex justify-between items-center">
                <p class="text-gray-700 font-semibold">Refund Amount</p>
                <p class="text-green-600 font-bold text-lg">{{ formatCurrency(booking.refund) }}</p>
              </div>
            </div>
          </div>

          <!-- Additional Information -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
            <div class="bg-gray-50 p-4 rounded-lg">
              <p class="text-sm text-gray-600 font-semibold mb-1">Breakfast Included</p>
              <p class="text-lg font-bold" :class="booking.isBreakfast ? 'text-green-600' : 'text-red-600'">
                {{ booking.isBreakfast ? 'Yes' : 'No' }}
              </p>
            </div>
            <div class="bg-gray-50 p-4 rounded-lg">
              <p class="text-sm text-gray-600 font-semibold mb-1">Booking Date</p>
              <p class="text-gray-900">{{ formatDate(booking.createdDate) }}</p>
            </div>
          </div>

          <!-- Timestamps -->
          <div class="border-t pt-6">
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
              <div>
                <p class="text-gray-600 font-semibold">Created At</p>
                <p class="text-gray-900">{{ formatDate(booking.createdDate) }}</p>
              </div>
              <div>
                <p class="text-gray-600 font-semibold">Last Updated</p>
                <p class="text-gray-900">{{ formatDate(booking.updatedAt) }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="bg-gray-100 px-8 py-6 flex flex-wrap gap-3">
          <button
            v-if="canPay()"
            @click="showPayModal = true"
            class="px-6 py-2 bg-green-600 text-white font-semibold rounded-lg hover:bg-green-700 transition-colors"
          >
            Pay
          </button>
          <!-- ✅ Update button: navigate to edit page -->
          <button
            v-if="canUpdate()"
            @click="handleUpdate"
            class="px-6 py-2 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-colors"
          >
            Update Booking Details
          </button>
          <button
            v-if="canRefund()"
            @click="showRefundModal = true"
            class="px-6 py-2 bg-purple-600 text-white font-semibold rounded-lg hover:bg-purple-700 transition-colors"
          >
            Refund
          </button>
          <button
            v-if="canCancel()"
            @click="showCancelModal = true"
            class="px-6 py-2 bg-red-600 text-white font-semibold rounded-lg hover:bg-red-700 transition-colors"
          >
            Cancel
          </button>
          <!-- Write Review Button -->
          <button
            v-if="canWriteReview()"
            @click="handleWriteReview"
            class="px-6 py-2 bg-yellow-500 text-white font-semibold rounded-lg hover:bg-yellow-600 transition-colors flex items-center gap-2"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
            </svg>
            Write Review
          </button>
          <button
            @click="goBack"
            class="px-6 py-2 bg-gray-400 text-white font-semibold rounded-lg hover:bg-gray-500 transition-colors ml-auto"
          >
            Back
          </button>
        </div>
      </div>
    </div>

    <!-- Pay Modal -->
    <div v-if="showPayModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
        <h3 class="text-lg font-bold text-gray-800 mb-4">Confirm Payment</h3>
        <p class="text-gray-600 mb-6">
          Are you sure you want to confirm payment for booking <strong>{{ booking?.bookingID }}</strong>?
        </p>
        <div v-if="booking && booking.extraPay > 0" class="bg-yellow-50 border border-yellow-200 rounded p-3 mb-6">
          <p class="text-sm text-yellow-800">
            <strong>Extra Payment:</strong> {{ formatCurrency(booking.extraPay || 0) }}
          </p>
        </div>
        <div class="flex gap-3">
          <button
            @click="showPayModal = false"
            class="flex-1 px-4 py-2 bg-gray-300 text-gray-700 font-semibold rounded-lg hover:bg-gray-400 transition-colors"
          >
            Cancel
          </button>
          <button
            @click="handlePay"
            :disabled="isProcessing"
            class="flex-1 px-4 py-2 bg-green-600 text-white font-semibold rounded-lg hover:bg-green-700 transition-colors disabled:opacity-50"
          >
            {{ isProcessing ? 'Processing...' : 'Confirm' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Refund Modal -->
    <div v-if="showRefundModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
        <h3 class="text-lg font-bold text-gray-800 mb-4">Request Refund</h3>
        <p class="text-gray-600 mb-6">
          Are you sure you want to request refund for booking <strong>{{ booking?.bookingID }}</strong>?
        </p>
        <div class="bg-green-50 border border-green-200 rounded p-3 mb-6">
          <p class="text-sm text-green-800">
            <strong>Refund Amount:</strong> {{ formatCurrency(booking?.refund || 0) }}
          </p>
        </div>
        <div class="flex gap-3">
          <button
            @click="showRefundModal = false"
            class="flex-1 px-4 py-2 bg-gray-300 text-gray-700 font-semibold rounded-lg hover:bg-gray-400 transition-colors"
          >
            Cancel
          </button>
          <button
            @click="handleRefund"
            :disabled="isProcessing"
            class="flex-1 px-4 py-2 bg-purple-600 text-white font-semibold rounded-lg hover:bg-purple-700 transition-colors disabled:opacity-50"
          >
            {{ isProcessing ? 'Processing...' : 'Confirm' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Cancel Modal -->
    <div v-if="showCancelModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
        <h3 class="text-lg font-bold text-gray-800 mb-4">Cancel Booking</h3>
        <p class="text-gray-600 mb-6">
          Are you sure you want to cancel booking <strong>{{ booking?.bookingID }}</strong>?
        </p>
        <p class="text-sm text-red-600 font-semibold mb-6">
          This action cannot be undone.
        </p>
        <div class="flex gap-3">
          <button
            @click="showCancelModal = false"
            class="flex-1 px-4 py-2 bg-gray-300 text-gray-700 font-semibold rounded-lg hover:bg-gray-400 transition-colors"
          >
            Keep Booking
          </button>
          <button
            @click="handleCancel"
            :disabled="isProcessing"
            class="flex-1 px-4 py-2 bg-red-600 text-white font-semibold rounded-lg hover:bg-red-700 transition-colors disabled:opacity-50"
          >
            {{ isProcessing ? 'Processing...' : 'Cancel Booking' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>