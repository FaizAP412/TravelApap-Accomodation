<!-- filepath: /Users/faizakrampribadi/Documents/APAP/accomodation-app/ti-fe-2306221352/src/views/accomodationbooking/CreateBookingView.vue -->
<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'
import { bookingService } from '@/services/booking.service'
import { propertyService } from '@/services/property.service'
import type { CreateBookingRequest } from '@/interfaces/booking.interface'
import { toast } from 'vue-sonner'

const router = useRouter()
const route = useRoute()
const bookingStore = useBookingStore()

// Get current user from localStorage
const getCurrentUser = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      return JSON.parse(userStr)
    } catch (error) {
      console.error('Error parsing user:', error)
      return null
    }
  }
  return null
}

const currentUser = getCurrentUser()

// Modes
const isWithRoom = ref(!!route.params.roomId)
const roomId = ref(route.params.roomId as string || '')

// Form fields - Common (Auto-fill customer info for Customer role)
const checkInDate = ref('')
const checkOutDate = ref('')
const customerID = ref(currentUser?.id || '')
const customerName = ref(currentUser?.name || currentUser?.username || '')
const customerEmail = ref(currentUser?.email || '')
const customerPhone = ref('')
const isBreakfast = ref(false)
const capacity = ref(1)

// Form fields - Without Room (Dropdown selection)
const properties = ref<any[]>([])
const roomTypes = ref<any[]>([])
const availableRooms = ref<any[]>([])

const selectedProperty = ref('')
const selectedRoomType = ref('')
const selectedRoom = ref('')

// Prefilled data (With Room)
const prefillRoomData = ref<any>(null)
const roomNumber = ref('')
const roomTypeInfo = ref<any>(null)

// Form state
const isLoading = ref(false)
const isSubmitting = ref(false)
const isLoadingRoomTypes = ref(false)
const isLoadingRooms = ref(false)
const errors = ref<Record<string, string>>({})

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
  if (isWithRoom.value) {
    return prefillRoomData.value?.roomType?.price || 0
  }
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
  if (isWithRoom.value) {
    return prefillRoomData.value?.roomType?.capacity || 1
  }
  const roomType = roomTypes.value.find(rt => rt.roomTypeID === selectedRoomType.value)
  return roomType?.capacity || 1
})

// Methods
const goBack = () => {
  router.push('/bookings')
}

const loadPrefillData = async () => {
  if (!isWithRoom.value || !roomId.value) {
    console.log('⚠️ Not in with-room mode or roomId missing')
    return
  }

  isLoading.value = true
  try {
    const checkIn = route.query.checkIn as string
    const checkOut = route.query.checkOut as string

    console.log('📥 Loading prefill data for room:', roomId.value, { checkIn, checkOut })
    const data = await bookingService.getPrefillBookingByRoom(roomId.value, checkIn, checkOut)
    
    if (data) {
      prefillRoomData.value = data
      roomNumber.value = data.roomNumber || ''
      roomTypeInfo.value = data.roomType || {}
      
      if (checkIn) checkInDate.value = checkIn
      if (checkOut) checkOutDate.value = checkOut
      
      console.log('✅ Prefill data loaded:', data)
      toast.success('Data kamar berhasil dimuat')
    } else {
      console.error('❌ No prefill data returned')
      toast.error('Gagal memuat data kamar')
      goBack()
    }
  } catch (error: any) {
    console.error('❌ Error loading prefill data:', error)
    toast.error('Terjadi kesalahan saat memuat data kamar')
    goBack()
  } finally {
    isLoading.value = false
  }
}

const loadProperties = async () => {
  if (isWithRoom.value) {
    console.log('⚠️ In with-room mode, skipping properties load')
    return
  }

  try {
    console.log('📥 Loading properties for booking...')
    const data = await bookingService.getPropertiesForBooking()
    properties.value = data
    console.log('✅ Properties loaded:', data.length, 'properties')
  } catch (error: any) {
    console.error('❌ Error loading properties:', error)
    toast.error('Gagal memuat data properti')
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
    console.log('📥 Loading room types for property:', selectedProperty.value, {
      checkIn: checkInDate.value,
      checkOut: checkOutDate.value
    })
    
    // ✅ Use propertyService.getPropertyDetail() with dates untuk cek availability
    const propertyData = await propertyService.getPropertyDetail(
      selectedProperty.value,
      checkInDate.value || undefined,
      checkOutDate.value || undefined
    )
    
    if (propertyData?.listRoomType) {
      roomTypes.value = propertyData.listRoomType
      selectedRoomType.value = ''
      availableRooms.value = []
      console.log('✅ Room types loaded:', roomTypes.value.length, 'types with availability info')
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

  console.log('📊 Current roomTypes:', roomTypes.value)
  console.log('🔍 Looking for room type:', selectedRoomType.value)
  
  // ✅ Extract available rooms dari room type object
  const selectedRoomTypeObj = roomTypes.value.find(rt => {
    console.log('📌 Comparing:', rt.roomTypeID, 'with', selectedRoomType.value)
    return rt.roomTypeID === selectedRoomType.value
  })
  
  console.log('✅ Found room type object:', selectedRoomTypeObj)

  if (selectedRoomTypeObj) {
    console.log('📥 Room type object:', selectedRoomTypeObj)
    
    // ✅ Backend return "rooms" bukan "listRoom"
    const roomList = selectedRoomTypeObj.rooms || selectedRoomTypeObj.listRoom
    console.log('📥 Room list from object:', roomList)
    
    if (roomList && Array.isArray(roomList) && roomList.length > 0) {
      console.log('📥 Available rooms from room type:', roomList)
      // Filter hanya available rooms (availabilityStatus = 1)
      availableRooms.value = roomList.filter((room: any) => {
        console.log('🔎 Room:', room.roomNumber, 'Status:', room.availabilityStatus)
        return room.availabilityStatus === 1
      })
      selectedRoom.value = ''
      console.log('✅ Available rooms loaded:', availableRooms.value.length, 'rooms available')
      console.log('✅ Available rooms:', availableRooms.value)
      
      if (availableRooms.value.length === 0) {
        console.warn('⚠️ All rooms in this type are unavailable')
        toast.warning('No available rooms for this room type with selected dates')
      }
    } else {
      console.error('❌ Room list is empty or not an array')
      console.error('❌ Room list value:', roomList)
      console.error('❌ Room list type:', typeof roomList)
      console.error('❌ Is array?', Array.isArray(roomList))
      availableRooms.value = []
      selectedRoom.value = ''
      toast.error('No rooms available for this room type')
    }
  } else {
    console.error('❌ Room type not found in roomTypes array')
    console.error('❌ Available room types:', roomTypes.value.map(rt => rt.roomTypeID))
    availableRooms.value = []
    selectedRoom.value = ''
  }
}

const validateForm = (): boolean => {
  errors.value = {}

  // Common validations
  if (!checkInDate.value) errors.value.checkInDate = 'Tanggal check-in harus diisi'
  if (!checkOutDate.value) errors.value.checkOutDate = 'Tanggal check-out harus diisi'
  if (!customerID.value) errors.value.customerID = 'ID pelanggan harus diisi'
  if (!customerName.value) errors.value.customerName = 'Nama pelanggan harus diisi'
  if (!customerEmail.value) errors.value.customerEmail = 'Email pelanggan harus diisi'
  if (!customerPhone.value) errors.value.customerPhone = 'Nomor telepon harus diisi'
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

  // Dropdown validations (without room)
  if (!isWithRoom.value) {
    if (!selectedProperty.value) errors.value.property = 'Properti harus dipilih'
    if (!selectedRoomType.value) errors.value.roomType = 'Tipe kamar harus dipilih'
    if (!selectedRoom.value) errors.value.room = 'Kamar harus dipilih'
  }

  return Object.keys(errors.value).length === 0
}

const submitForm = async () => {
  if (!validateForm()) {
    toast.error('Mohon lengkapi semua field yang diperlukan')
    return
  }

  isSubmitting.value = true
  try {
    const payload: CreateBookingRequest = {
      roomID: isWithRoom.value ? roomId.value : selectedRoom.value,
      checkInDate: checkInDate.value,
      checkOutDate: checkOutDate.value,
      customerID: customerID.value,
      customerName: customerName.value,
      customerEmail: customerEmail.value,
      customerPhone: customerPhone.value,
      isBreakfast: isBreakfast.value,
      capacity: capacity.value
    }

    console.log('📤 Submitting booking:', payload)
    const result = await bookingStore.createBooking(payload)
    
    if (result) {
      toast.success(`Pemesanan berhasil dibuat dengan ID: ${result.bookingID}`)
      router.push(`/bookings/${result.bookingID}`)
    } else {
      toast.error('Gagal membuat pemesanan')
    }
  } catch (error: any) {
    console.error('❌ Error submitting booking:', error)
    toast.error('Terjadi kesalahan saat membuat pemesanan')
  } finally {
    isSubmitting.value = false
  }
}

// Watchers
watch(selectedProperty, () => {
  console.log('🔄 Property changed, reloading room types')
  loadRoomTypes()
})

watch(selectedRoomType, loadAvailableRooms)

watch([checkInDate, checkOutDate], () => {
  console.log('📅 Date changed')
  
  // Without room mode: reload room types dari property
  if (!isWithRoom.value && selectedProperty.value) {
    console.log('📅 Without-room mode: reloading room types with new dates')
    loadRoomTypes()
  }
  
  // With room mode: reload prefill data dengan new dates
  if (isWithRoom.value && roomId.value) {
    console.log('📅 With-room mode: reloading prefill data with new dates')
    loadPrefillData()
  }
})

onMounted(() => {
  console.log('🚀 CreateBookingView mounted')
  console.log('📌 isWithRoom:', isWithRoom.value)
  console.log('📌 roomId:', roomId.value)
  console.log('📌 route.params:', route.params)
  console.log('📌 route.query:', route.query)
  
  if (isWithRoom.value && roomId.value) {
    console.log('✅ Loading prefill data (with-room mode)')
    loadPrefillData()
  } else if (!isWithRoom.value) {
    console.log('✅ Loading properties (without-room mode)')
    loadProperties()
  } else {
    console.error('❌ Invalid state: isWithRoom=true but roomId is empty')
    toast.error('Invalid booking request')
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
        Back to Bookings
      </button>

      <!-- Loading State -->
      <div v-if="isLoading && isWithRoom" class="bg-white rounded-lg shadow p-8 text-center">
        <p class="text-gray-600">Loading room data...</p>
      </div>

      <!-- Form -->
      <div v-else class="bg-white rounded-lg shadow-lg overflow-hidden">
        <!-- Header -->
        <div class="bg-gradient-to-r from-blue-600 to-blue-800 text-white p-6">
          <h1 class="text-3xl font-bold">
            {{ isWithRoom ? 'Create Booking - Room Selected' : 'Create New Booking' }}
          </h1>
          <p class="text-blue-100 mt-2">
            {{ isWithRoom ? 'Room is pre-selected. Fill in the customer details.' : 'Select a room and fill in the details.' }}
          </p>
        </div>

        <!-- Form Content -->
        <div class="p-8">
          <form @submit.prevent="submitForm" class="space-y-6">
            <!-- Room Selection (Without Room Mode) -->
            <div v-if="!isWithRoom" class="space-y-4 pb-6 border-b">
              <h3 class="text-lg font-bold text-gray-800">Room Selection</h3>

              <!-- Property Dropdown -->
              <div>
                <label class="block text-sm font-semibold text-gray-700 mb-2">
                  Property <span class="text-red-600">*</span>
                </label>
                <select
                  v-model="selectedProperty"
                  :class="{ 'border-red-500': errors.property }"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                >
                  <option value="">Select Property</option>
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
                  </option>
                </select>
                <p v-if="errors.room" class="text-red-600 text-sm mt-1">{{ errors.room }}</p>
              </div>
            </div>

            <!-- Room Info (With Room Mode) -->
            <div v-if="isWithRoom && prefillRoomData" class="space-y-4 pb-6 border-b">
              <h3 class="text-lg font-bold text-gray-800">Room Information</h3>

              <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                <!-- Room ID -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">Room ID</label>
                  <input
                    v-model="roomId"
                    type="text"
                    disabled
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg bg-gray-100 cursor-not-allowed"
                  />
                </div>

                <!-- Room Number -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">Room Number</label>
                  <input
                    v-model="roomNumber"
                    type="text"
                    disabled
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg bg-gray-100 cursor-not-allowed"
                  />
                </div>
              </div>

              <!-- Room Type Info -->
              <div v-if="roomTypeInfo" class="p-3 bg-blue-50 rounded border border-blue-200">
                <p class="text-blue-900"><span class="font-semibold">Room Type:</span> {{ roomTypeInfo.name }}</p>
                <p class="text-blue-900"><span class="font-semibold">Price:</span> Rp {{ new Intl.NumberFormat('id-ID').format(roomTypeInfo.price) }}/night</p>
                <p class="text-blue-900"><span class="font-semibold">Capacity:</span> {{ roomTypeInfo.capacity }} guests</p>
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
                    <span v-if="currentUser?.id" class="text-xs text-green-600 font-semibold ml-2">✓ Auto-filled</span>
                  </label>
                  <input
                    v-model="customerID"
                    type="text"
                    placeholder="e.g., 550e8400-e29b-41d4-a716-446655440000"
                    :disabled="!!currentUser?.id"
                    :class="currentUser?.id ? 'bg-gray-100 cursor-not-allowed' : (errors.customerID ? 'border-red-500' : '')"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerID" class="text-red-600 text-sm mt-1">{{ errors.customerID }}</p>
                </div>

                <!-- Customer Name -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Customer Name <span class="text-red-600">*</span>
                    <span v-if="currentUser?.name || currentUser?.username" class="text-xs text-green-600 font-semibold ml-2">✓ Auto-filled</span>
                  </label>
                  <input
                    v-model="customerName"
                    type="text"
                    placeholder="Enter customer name"
                    :disabled="!!(currentUser?.name || currentUser?.username)"
                    :class="(currentUser?.name || currentUser?.username) ? 'bg-gray-100 cursor-not-allowed' : (errors.customerName ? 'border-red-500' : '')"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerName" class="text-red-600 text-sm mt-1">{{ errors.customerName }}</p>
                </div>

                <!-- Email -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Email <span class="text-red-600">*</span>
                    <span v-if="currentUser?.email" class="text-xs text-green-600 font-semibold ml-2">✓ Auto-filled</span>
                  </label>
                  <input
                    v-model="customerEmail"
                    type="email"
                    placeholder="Enter email address"
                    :disabled="!!currentUser?.email"
                    :class="currentUser?.email ? 'bg-gray-100 cursor-not-allowed' : (errors.customerEmail ? 'border-red-500' : '')"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerEmail" class="text-red-600 text-sm mt-1">{{ errors.customerEmail }}</p>
                </div>

                <!-- Phone -->
                <div>
                  <label class="block text-sm font-semibold text-gray-700 mb-2">
                    Phone Number <span class="text-red-600">*</span>
                  </label>
                  <input
                    v-model="customerPhone"
                    type="tel"
                    placeholder="Enter phone number"
                    :class="{ 'border-red-500': errors.customerPhone }"
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                  <p v-if="errors.customerPhone" class="text-red-600 text-sm mt-1">{{ errors.customerPhone }}</p>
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

            <!-- Price Summary -->
            <div class="bg-gradient-to-r from-blue-50 to-indigo-50 p-6 rounded-lg border border-blue-200">
              <h3 class="text-lg font-bold text-gray-800 mb-4">Price Summary</h3>
              <div class="space-y-2">
                <div class="flex justify-between">
                  <span class="text-gray-700">Room Price (per night):</span>
                  <span class="font-semibold">Rp {{ new Intl.NumberFormat('id-ID').format(roomPrice) }}</span>
                </div>
                <div v-if="isBreakfast" class="flex justify-between">
                  <span class="text-gray-700">Breakfast (per night):</span>
                  <span class="font-semibold">Rp {{ new Intl.NumberFormat('id-ID').format(breakfastPrice) }}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-gray-700">Number of Nights:</span>
                  <span class="font-semibold">{{ totalDays }}</span>
                </div>
                <div class="border-t border-gray-300 pt-2 flex justify-between text-lg">
                  <span class="font-bold">Total Price:</span>
                  <span class="font-bold text-blue-600">Rp {{ new Intl.NumberFormat('id-ID').format(totalPrice) }}</span>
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
                {{ isSubmitting ? 'Creating Booking...' : 'Create Booking' }}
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