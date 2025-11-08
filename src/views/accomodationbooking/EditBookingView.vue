<!-- filepath: /Users/faizakrampribadi/Documents/APAP/accomodation-app/ti-fe-2306221352/src/views/accomodationbooking/EditBookingView.vue -->
<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'
import { bookingService } from '@/services/booking.service'
import { propertyService } from '@/services/property.service'
import type { UpdateBookingRequest } from '@/interfaces/booking.interface'
import { toast } from 'vue-sonner'

const router = useRouter()
const route = useRoute()
const bookingStore = useBookingStore()

// Route params
const bookingId = ref(route.params.id as string || '')

// Form fields
const checkInDate = ref('')
const checkOutDate = ref('')
const customerID = ref('')
const customerName = ref('')
const isBreakfast = ref(false)
const capacity = ref(1)

// Dropdowns
const properties = ref<any[]>([])
const roomTypes = ref<any[]>([])
const availableRooms = ref<any[]>([])

const selectedProperty = ref('')
const selectedRoomType = ref('')
const selectedRoom = ref('')

// Original booking data
const originalBooking = ref<any>(null)
const originalRoomTypeID = ref<string>('')

// Form state
const isLoading = ref(false)
const isSubmitting = ref(false)
const isLoadingProperties = ref(false)
const isLoadingRoomTypes = ref(false)
const errors = ref<Record<string, string>>({})

// Helper function to convert date string to YYYY-MM-DD format
const convertToDateInputFormat = (dateString: string): string => {
  if (!dateString) return ''
  // Handle both ISO format and custom format
  const date = new Date(dateString)
  if (isNaN(date.getTime())) return ''
  
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// Helper function to convert date input to YYYY-MM-DD format for API
const convertToApiDateFormat = (dateString: string): string => {
  if (!dateString) return ''
  const date = new Date(dateString)
  if (isNaN(date.getTime())) return ''
  
  return date.toISOString().split('T')[0] ?? ''
}

// Computed properties
const totalDays = computed(() => {
  if (!checkInDate.value || !checkOutDate.value) return 0
  const checkIn = new Date(checkInDate.value)
  const checkOut = new Date(checkOutDate.value)
  const diffTime = Math.abs(checkOut.getTime() - checkIn.getTime())
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
  return diffDays
})

const roomPrice = computed(() => {
  const roomType = roomTypes.value.find(rt => rt.roomTypeID === selectedRoomType.value)
  return roomType?.price || 0
})

const breakfastPrice = computed(() => {
  return isBreakfast.value ? 50000 : 0
})

const totalPrice = computed(() => {
  return (roomPrice.value + breakfastPrice.value) * totalDays.value
})

const maxCapacity = computed(() => {
  const roomType = roomTypes.value.find(rt => rt.roomTypeID === selectedRoomType.value)
  return roomType?.capacity || 1
})

const priceChange = computed(() => {
  if (!originalBooking.value) return 0
  return totalPrice.value - originalBooking.value.totalPrice
})

// Methods
const goBack = () => {
  router.push(`/bookings/${bookingId.value}`)
}

const loadProperties = async () => {
  isLoadingProperties.value = true
  try {
    console.log('📥 Loading properties for edit...')
    const data = await bookingService.getPropertiesForBooking()
    properties.value = data
    console.log('✅ Properties loaded:', data.length, 'properties')
  } catch (error: any) {
    console.error('❌ Error loading properties:', error)
    toast.error('Gagal memuat data properti')
  } finally {
    isLoadingProperties.value = false
  }
}

const loadBookingData = async () => {
  if (!bookingId.value) {
    console.log('⚠️ No booking ID provided')
    toast.error('Invalid booking ID')
    goBack()
    return
  }

  isLoading.value = true
  try {
    console.log('📥 Loading booking data for edit:', bookingId.value)
    const booking = await bookingService.getBookingDetail(bookingId.value)
    
    if (!booking) {
      console.error('❌ Booking not found')
      toast.error('Pemesanan tidak ditemukan')
      goBack()
      return
    }

    // ✅ Check: hanya bisa edit jika refund dan extraPay = 0
    if ((booking.refund && booking.refund !== 0) || (booking.extraPay && booking.extraPay !== 0)) {
      console.error('❌ Booking cannot be edited - has refund or extra pay')
      toast.error('Pemesanan ini tidak bisa diubah karena memiliki refund atau extra pay')
      goBack()
      return
    }

    originalBooking.value = booking
    
    // ✅ Prefill form dengan data booking - convert dates properly
    checkInDate.value = convertToDateInputFormat(booking.checkInDate)
    checkOutDate.value = convertToDateInputFormat(booking.checkOutDate)
    customerID.value = booking.customerID
    customerName.value = booking.customerName || ''
    isBreakfast.value = booking.isBreakfast || false
    capacity.value = booking.capacity || 1
    selectedProperty.value = booking.propertyID
    selectedRoom.value = booking.roomID

    console.log('✅ Booking data loaded:', booking)
    console.log('📌 Room Type Name from booking:', booking.roomTypeName)
    console.log('📌 Converted dates - checkIn:', checkInDate.value, 'checkOut:', checkOutDate.value)
    toast.success('Data pemesanan berhasil dimuat')

    // Load room types untuk property
    await loadRoomTypes()
  } catch (error: any) {
    console.error('❌ Error loading booking:', error)
    toast.error('Gagal memuat data pemesanan')
    goBack()
  } finally {
    isLoading.value = false
  }
}

const loadRoomTypes = async () => {
  if (!selectedProperty.value) {
    console.log('⚠️ No property selected')
    roomTypes.value = []
    availableRooms.value = []
    return
  }

  isLoadingRoomTypes.value = true
  try {
    // ✅ Convert dates to API format for backend query
    const checkInFormatted = convertToApiDateFormat(checkInDate.value)
    const checkOutFormatted = convertToApiDateFormat(checkOutDate.value)
    
    console.log('📥 Loading room types for property:', selectedProperty.value, {
      checkIn: checkInFormatted,
      checkOut: checkOutFormatted
    })
    
    const propertyData = await propertyService.getPropertyDetail(
      selectedProperty.value,
      checkInFormatted || undefined,
      checkOutFormatted || undefined
    )
    
    if (propertyData?.listRoomType) {
      roomTypes.value = propertyData.listRoomType
      console.log('✅ Room types loaded:', roomTypes.value.length, 'types with availability info')
      
      // ✅ Find room type by name dari original booking
      if (originalBooking.value?.roomTypeName) {
        const foundRoomType = roomTypes.value.find(rt => rt.name === originalBooking.value.roomTypeName)
        if (foundRoomType) {
          selectedRoomType.value = foundRoomType.roomTypeID
          originalRoomTypeID.value = foundRoomType.roomTypeID
          console.log('✅ Found original room type:', foundRoomType.roomTypeID, 'by name:', originalBooking.value.roomTypeName)
          // Trigger load available rooms
          loadAvailableRooms()
        } else {
          console.warn('⚠️ Original room type not found in new property')
          selectedRoomType.value = ''
          availableRooms.value = []
        }
      } else {
        selectedRoomType.value = ''
        availableRooms.value = []
      }
    } else {
      roomTypes.value = []
      toast.error('No room types found for this property')
    }
  } catch (error: any) {
    console.error('❌ Error loading room types:', error)
    toast.error('Gagal memuat tipe kamar')
    roomTypes.value = []
  } finally {
    isLoadingRoomTypes.value = false
  }
}

const loadAvailableRooms = async () => {
  if (!selectedRoomType.value) {
    console.log('⚠️ No room type selected')
    availableRooms.value = []
    return
  }

  const selectedRoomTypeObj = roomTypes.value.find(rt => rt.roomTypeID === selectedRoomType.value)
  
  if (selectedRoomTypeObj?.rooms && Array.isArray(selectedRoomTypeObj.rooms) && selectedRoomTypeObj.rooms.length > 0) {
    console.log('📥 Available rooms from room type:', selectedRoomTypeObj.rooms)
    // Filter hanya available rooms (availabilityStatus = 1)
    // ✅ Include original room even if unavailable to allow keeping same room
    availableRooms.value = selectedRoomTypeObj.rooms.filter((room: any) => 
      room.availabilityStatus === 1 || room.roomID === originalBooking.value?.roomID
    )
    console.log('✅ Available rooms loaded:', availableRooms.value.length, 'rooms available')
    
    if (availableRooms.value.length === 0) {
      toast.warning('No available rooms for this room type with selected dates')
    }
  } else {
    console.log('⚠️ No rooms available in selected room type')
    availableRooms.value = []
    toast.error('No rooms available for this room type')
  }
}

const validateForm = (): boolean => {
  errors.value = {}

  // Common validations
  if (!selectedProperty.value) errors.value.property = 'Properti harus dipilih'
  if (!selectedRoomType.value) errors.value.roomType = 'Tipe kamar harus dipilih'
  if (!selectedRoom.value) errors.value.room = 'Kamar harus dipilih'
  if (!checkInDate.value) errors.value.checkInDate = 'Tanggal check-in harus diisi'
  if (!checkOutDate.value) errors.value.checkOutDate = 'Tanggal check-out harus diisi'
  if (!customerID.value) errors.value.customerID = 'ID pelanggan harus diisi'
  if (!customerName.value) errors.value.customerName = 'Nama pelanggan harus diisi'
  if (capacity.value < 1) errors.value.capacity = 'Kapasitas harus minimal 1 orang'

  // Date validations
  if (checkInDate.value && checkOutDate.value) {
    const checkIn = new Date(checkInDate.value)
    const checkOut = new Date(checkOutDate.value)
    const today = new Date()
    today.setHours(0, 0, 0, 0)

    if (checkIn < today) {
      errors.value.checkInDate = 'Tanggal check-in tidak boleh lebih awal dari hari ini'
    }

    if (checkOut <= checkIn) {
      errors.value.checkOutDate = 'Tanggal check-out harus lebih lambat dari check-in'
    }

    if ((checkOut.getTime() - checkIn.getTime()) < (1000 * 60 * 60 * 24)) {
      errors.value.checkOutDate = 'Minimal booking 1 hari'
    }
  }

  // Capacity validation
  if (capacity.value > maxCapacity.value) {
    errors.value.capacity = `Kapasitas tidak boleh lebih dari ${maxCapacity.value} orang`
  }

  return Object.keys(errors.value).length === 0
}

const submitForm = async () => {
  if (!validateForm()) {
    toast.error('Mohon lengkapi semua field yang diperlukan')
    return
  }

  // ✅ Confirmation dialog
  const confirmed = await new Promise((resolve) => {
    const answer = confirm('Apakah Anda yakin ingin mengubah pemesanan ini? Perubahan tidak dapat dibatalkan.')
    resolve(answer)
  })

  if (!confirmed) {
    console.log('⚠️ Update cancelled by user')
    return
  }

  isSubmitting.value = true
  try {
    // ✅ Convert dates to YYYY-MM-DD format for API
    const checkInFormatted = convertToApiDateFormat(checkInDate.value)
    const checkOutFormatted = convertToApiDateFormat(checkOutDate.value)
    
    const payload: UpdateBookingRequest = {
      bookingID: bookingId.value,
      roomID: selectedRoom.value,
      checkInDate: checkInFormatted,
      checkOutDate: checkOutFormatted,
      customerID: customerID.value,
      isBreakfast: isBreakfast.value,
      capacity: capacity.value
    }

    console.log('📤 Submitting booking update:', payload)
    const result = await bookingStore.updateBooking(payload)
    
    if (result) {
      toast.success('Pemesanan berhasil diubah')
      // ✅ Redirect ke detail booking
      router.push(`/bookings/${bookingId.value}`)
    } else {
      toast.error('Gagal mengubah pemesanan')
    }
  } catch (error: any) {
    console.error('❌ Error updating booking:', error)
    toast.error(`Error: ${error.message || 'Terjadi kesalahan saat mengubah pemesanan'}`)
  } finally {
    isSubmitting.value = false
  }
}

// Watchers
watch(selectedProperty, () => {
  console.log('🔄 Property changed, reloading room types')
  // Reset selections saat property berubah
  selectedRoomType.value = ''
  availableRooms.value = []
  selectedRoom.value = ''
  loadRoomTypes()
})

watch(selectedRoomType, loadAvailableRooms)

watch([checkInDate, checkOutDate], () => {
  console.log('📅 Date changed, reloading room types with new dates')
  if (selectedProperty.value) {
    loadRoomTypes()
  }
})

onMounted(() => {
  console.log('🚀 EditBookingView mounted')
  console.log('📌 bookingId:', bookingId.value)
  
  if (bookingId.value) {
    loadProperties()
    loadBookingData()
  } else {
    console.error('❌ No booking ID in route')
    toast.error('Invalid booking ID')
    goBack()
  }
})
</script>

<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 pt-20 pb-12">
    <div class="max-w-3xl mx-auto px-4">
      <!-- Back Button -->
      <button
        @click="goBack"
        class="mb-6 flex items-center gap-2 text-blue-600 hover:text-blue-800 font-semibold transition-colors"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
        Back to Booking Details
      </button>

      <!-- Loading State -->
      <div v-if="isLoading" class="bg-white rounded-lg shadow p-8 text-center">
        <p class="text-gray-600">Loading booking data...</p>
      </div>

      <!-- Form -->
      <div v-else class="bg-white rounded-lg shadow-lg overflow-hidden">
        <!-- Header -->
        <div class="bg-gradient-to-r from-blue-600 to-blue-800 text-white p-6">
          <h1 class="text-3xl font-bold">Update Booking Details</h1>
          <p class="text-blue-100 mt-2">
            Booking ID: <span class="font-mono">{{ bookingId }}</span>
          </p>
        </div>

        <!-- Form Content -->
        <div class="p-8">
          <form @submit.prevent="submitForm" class="space-y-6">
            <!-- Room Selection -->
            <div class="space-y-4 pb-6 border-b">
              <h3 class="text-lg font-bold text-gray-800">Room Selection</h3>

              <!-- Property Dropdown -->
              <div>
                <label class="block text-sm font-semibold text-gray-700 mb-2">
                  Property <span class="text-red-600">*</span>
                </label>
                <select
                  v-model="selectedProperty"
                  :disabled="isLoadingProperties"
                  :class="{ 'border-red-500': errors.property }"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
                >
                  <option value="">
                    {{ isLoadingProperties ? 'Loading...' : 'Select Property' }}
                  </option>
                  <option v-for="prop in properties" :key="prop.propertyID" :value="prop.propertyID">
                    {{ prop.propertyName }}
                  </option>
                </select>
                <p v-if="errors.property" class="text-red-600 text-sm mt-1">{{ errors.property }}</p>
              </div>

              <!-- Room Type Dropdown -->
              <div>
                <label class="block text-sm font-semibold text-gray-700 mb-2">
                  Room Type <span class="text-red-600">*</span>
                </label>
                <select
                  v-model="selectedRoomType"
                  :disabled="!selectedProperty || isLoadingRoomTypes"
                  :class="{ 'border-red-500': errors.roomType }"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
                >
                  <option value="">
                    {{ isLoadingRoomTypes ? 'Loading...' : 'Select Room Type' }}
                  </option>
                  <option v-for="rt in roomTypes" :key="rt.roomTypeID" :value="rt.roomTypeID">
                    {{ rt.name }} - Rp {{ new Intl.NumberFormat('id-ID').format(rt.price) }}/night (Capacity: {{ rt.capacity }})
                  </option>
                </select>
                <p v-if="errors.roomType" class="text-red-600 text-sm mt-1">{{ errors.roomType }}</p>
              </div>

              <!-- Room Dropdown -->
              <div>
                <label class="block text-sm font-semibold text-gray-700 mb-2">
                  Room <span class="text-red-600">*</span>
                </label>
                <select
                  v-model="selectedRoom"
                  :disabled="!selectedRoomType || availableRooms.length === 0"
                  :class="{ 'border-red-500': errors.room }"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 disabled:bg-gray-100 disabled:cursor-not-allowed"
                >
                  <option value="">
                    {{ availableRooms.length === 0 ? 'No rooms available for this type' : 'Select Room' }}
                  </option>
                  <option v-for="room in availableRooms" :key="room.roomID" :value="room.roomID">
                    Room {{ room.roomNumber }} 
                    <span v-if="room.roomID === originalBooking?.roomID" class="text-gray-500">(Current)</span>
                  </option>
                </select>
                <p v-if="errors.room" class="text-red-600 text-sm mt-1">{{ errors.room }}</p>
              </div>
            </div>

            <!-- Check-in & Check-out -->
            <div>
              <h3 class="text-lg font-bold text-gray-800 mb-4">Booking Duration</h3>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <!-- Check-in Date -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Check-in Date <span class="text-red-600">*</span>
                  </label>
                  <input
                    v-model="checkInDate"
                    type="date"
                    :class="{ 'border-red-500': errors.checkInDate }"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.checkInDate" class="text-red-600 text-sm mt-1">{{ errors.checkInDate }}</p>
                  <p class="text-gray-500 text-xs mt-1">Check-in time: 14:00</p>
                </div>

                <!-- Check-out Date -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Check-out Date <span class="text-red-600">*</span>
                  </label>
                  <input
                    v-model="checkOutDate"
                    type="date"
                    :class="{ 'border-red-500': errors.checkOutDate }"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.checkOutDate" class="text-red-600 text-sm mt-1">{{ errors.checkOutDate }}</p>
                  <p class="text-gray-500 text-xs mt-1">Check-out time: 12:00</p>
                </div>
              </div>

              <!-- Total Days Info -->
              <div v-if="totalDays > 0" class="mt-4 p-3 bg-blue-50 border border-blue-200 rounded">
                <p class="text-blue-900 font-semibold">Total Duration: {{ totalDays }} Day(s)</p>
              </div>
            </div>

            <!-- Customer Information -->
            <div>
              <h3 class="text-lg font-bold text-gray-800 mb-4">Customer Information</h3>
              <div class="space-y-4">
                <!-- Customer ID -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Customer ID (UUID) <span class="text-red-600">*</span>
                  </label>
                  <input
                    v-model="customerID"
                    type="text"
                    :class="{ 'border-red-500': errors.customerID }"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerID" class="text-red-600 text-sm mt-1">{{ errors.customerID }}</p>
                </div>

                <!-- ✅ Customer Name -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Customer Name <span class="text-red-600">*</span>
                  </label>
                  <input
                    v-model="customerName"
                    type="text"
                    placeholder="Enter customer name"
                    :class="{ 'border-red-500': errors.customerName }"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerName" class="text-red-600 text-sm mt-1">{{ errors.customerName }}</p>
                </div>
              </div>
            </div>

            <!-- Booking Options -->
            <div>
              <h3 class="text-lg font-bold text-gray-800 mb-4">Booking Options</h3>
              <div class="space-y-4">
                <!-- Breakfast -->
                <div class="flex items-center gap-3">
                  <input
                    id="breakfast"
                    v-model="isBreakfast"
                    type="checkbox"
                    class="w-4 h-4 rounded border-gray-300 focus:ring-2 focus:ring-blue-500"
                  />
                  <label for="breakfast" class="text-gray-700 font-semibold">
                    Add Breakfast (+Rp 50,000/day)
                  </label>
                </div>

                <!-- Capacity -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Capacity (Guests) <span class="text-red-600">*</span>
                  </label>
                  <div class="flex items-center gap-2">
                    <input
                      v-model.number="capacity"
                      type="number"
                      min="1"
                      :max="maxCapacity"
                      :class="{ 'border-red-500': errors.capacity }"
                      class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />
                    <span class="text-gray-600">/ {{ maxCapacity }}</span>
                  </div>
                  <p v-if="errors.capacity" class="text-red-600 text-sm mt-1">{{ errors.capacity }}</p>
                </div>
              </div>
            </div>

            <!-- Price Comparison -->
            <div class="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-lg border border-blue-200">
              <h3 class="text-lg font-bold text-gray-800 mb-4">Price Comparison</h3>
              <div class="space-y-2">
                <div class="flex justify-between">
                  <span class="text-gray-700">Original Total Price:</span>
                  <span class="font-semibold">Rp {{ new Intl.NumberFormat('id-ID').format(originalBooking?.totalPrice || 0) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-700">New Room Price (per night):</span>
                  <span class="font-semibold">Rp {{ new Intl.NumberFormat('id-ID').format(roomPrice) }}</span>
                </div>
                <div v-if="isBreakfast" class="flex justify-between">
                  <span class="text-gray-700">Breakfast (per night):</span>
                  <span class="font-semibold">Rp {{ new Intl.NumberFormat('id-ID').format(50000) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-700">Number of Nights:</span>
                  <span class="font-semibold">{{ totalDays }}</span>
                </div>
                <div class="border-t border-gray-300 pt-2 flex justify-between text-lg">
                  <span class="font-bold">New Total Price:</span>
                  <span class="font-bold text-blue-600">Rp {{ new Intl.NumberFormat('id-ID').format(totalPrice) }}</span>
                </div>
                <div v-if="priceChange !== 0" :class="{
                  'bg-red-50 border-red-200': priceChange > 0,
                  'bg-green-50 border-green-200': priceChange < 0
                }" class="border rounded p-3 mt-4">
                  <p :class="{
                    'text-red-900': priceChange > 0,
                    'text-green-900': priceChange < 0
                  }">
                    <span v-if="priceChange > 0" class="font-bold">Additional Payment Required:</span>
                    <span v-else class="font-bold">Refund Amount:</span>
                    <span class="font-bold ml-2">
                      Rp {{ new Intl.NumberFormat('id-ID').format(Math.abs(priceChange)) }}
                    </span>
                  </p>
                </div>
              </div>
            </div>

            <!-- Action Buttons -->
            <div class="flex gap-3 pt-6 border-t">
              <button
                @click="goBack"
                type="button"
                class="flex-1 px-6 py-2 bg-gray-400 text-white font-semibold rounded-lg hover:bg-gray-500 transition-colors"
              >
                Cancel
              </button>
              <button
                @click="submitForm"
                type="button"
                :disabled="isSubmitting || isLoading"
                class="flex-1 px-6 py-2 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {{ isSubmitting ? 'Updating Booking...' : 'Update Booking' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>