<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import supportTicketService from '@/services/supportticket.service'
import type { SupportTicketDetail, AddProgressRequest, AddMessageRequest } from '@/interfaces/supportticket.interface'
import { 
  getCurrentUser, 
  canUpdateTicketStatus, 
  canManageTicketProgress, 
  canDeleteProgress as canDeleteProgressRBAC 
} from '@/lib/rbac'
import { toast } from 'vue-sonner'

const route = useRoute()
const router = useRouter()
const currentUser = getCurrentUser()

const ticket = ref<SupportTicketDetail | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

// Update Status
const showStatusModal = ref(false)
const newStatus = ref<number>(0)
const statusNote = ref('')

// Add Progress
const showProgressForm = ref(false)
const progressText = ref('')

// Messages
const showMessagesSection = ref(true)
const activeMessageTab = ref<'all' | 'thread'>('all')
const newMessage = ref('')

const ticketId = computed(() => route.params.id as string)

const canUpdateStatus = computed(() => {
  if (!ticket.value || !currentUser) return false
  return canUpdateTicketStatus(ticket.value.externalServiceSource)
})

const canAddProgress = computed(() => {
  if (!ticket.value || !currentUser) return false
  return canManageTicketProgress(ticket.value.externalServiceSource, ticket.value.statusLabel)
})

const canDeleteProgressEntry = (progressUserId: string) => {
  if (!ticket.value || !currentUser) return false
  return canDeleteProgressRBAC(progressUserId, ticket.value.statusLabel)
}

const getStatusBadgeClass = (status: number) => {
  switch (status) {
    case 0:
      return 'bg-yellow-100 text-yellow-800'
    case 1:
      return 'bg-blue-100 text-blue-800'
    case 2:
      return 'bg-green-100 text-green-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

const getMessageColor = (role: string) => {
  const roleUpper = role.toUpperCase()
  
  // Customer messages - light gray background
  if (roleUpper.includes('CUSTOMER')) return 'bg-gray-100 text-gray-800 border-l-4 border-gray-400'
  
  // Admin messages - blue background
  if (roleUpper.includes('ADMIN') || roleUpper.includes('SUPERADMIN')) return 'bg-blue-50 text-blue-900 border-l-4 border-blue-500'
  
  // Vendor messages - green background (Accommodation Owner, Flight Airline, etc.)
  return 'bg-green-50 text-green-900 border-l-4 border-green-500'
}

const getRoleColor = (role: string) => {
  if (role.toLowerCase().includes('customer')) return 'bg-gray-100 text-gray-700'
  if (role.toLowerCase().includes('admin')) return 'bg-blue-100 text-blue-700'
  return 'bg-green-100 text-green-700' // Vendor roles
}

const formatDate = (dateString: string) => {
  if (!dateString) return 'N/A'
  return new Date(dateString).toLocaleDateString('id-ID', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getFlightStatusLabel = (status: number): string => {
  const labels: Record<number, string> = {
    0: 'Unpaid',
    1: 'Paid',
    2: 'Cancelled'
  }
  return labels[status] || 'Unknown'
}

const formatBookingKey = (key: string) => {
  // Convert camelCase or snake_case to Title Case
  return key
    .replace(/([A-Z])/g, ' $1') // Add space before capital letters
    .replace(/_/g, ' ') // Replace underscores with spaces
    .replace(/^./, (str) => str.toUpperCase()) // Capitalize first letter
    .trim()
}

const loadTicketDetail = async () => {
  loading.value = true
  error.value = null

  try {
    const result = await supportTicketService.getTicketDetail(ticketId.value)
    ticket.value = result
  } catch (err: any) {
    error.value = err.message || 'Failed to load ticket detail'
    console.error('Error loading ticket detail:', err)
  } finally {
    loading.value = false
  }
}

const updateStatus = async () => {
  if (!ticket.value || !currentUser) return

  try {
    await supportTicketService.updateTicketStatus(ticketId.value, {
      status: newStatus.value
    })

    showStatusModal.value = false
    statusNote.value = ''
    toast.success('Ticket status updated successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to update status')
  }
}

const addProgress = async () => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!progressText.value.trim()) {
    toast.error('Progress text is required')
    return
  }

  try {
    const request: AddProgressRequest = {
      userId: currentUser.id,
      userName: currentUser.name || currentUser.username,
      role: currentUser.roleName,
      text: progressText.value
    }

    await supportTicketService.addProgress(ticketId.value, request)
    
    progressText.value = ''
    showProgressForm.value = false
    toast.success('Progress added successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to add progress')
  }
}

const deleteProgress = async (progressId: string) => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!confirm('Are you sure you want to delete this progress?')) {
    return
  }

  try {
    await supportTicketService.deleteProgress(ticketId.value, progressId, currentUser.id)
    toast.success('Progress deleted successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to delete progress')
  }
}

const sendMessage = async () => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!newMessage.value.trim()) {
    toast.error('Message text is required')
    return
  }

  try {
    const request: AddMessageRequest = {
      senderId: currentUser.id,
      senderName: currentUser.name || currentUser.username,
      senderRole: currentUser.roleName,
      messageBody: newMessage.value
    }

    await supportTicketService.addMessage(ticketId.value, request)
    
    newMessage.value = ''
    toast.success('Message sent successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to send message')
  }
}

onMounted(() => {
  if (!currentUser) {
    toast.error('Please log in to view ticket details')
    router.push('/login')
    return
  }
  loadTicketDetail()
})
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-5xl mx-auto">
        <!-- Back Button -->
        <button
          @click="router.push('/tickets')"
          class="mb-4 text-blue-600 hover:text-blue-800 flex items-center gap-2"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Back to Tickets
        </button>



        <!-- Loading State -->
        <div v-if="loading" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-gray-600">Loading ticket detail...</p>
        </div>

        <!-- Error State -->
        <div v-else-if="error" class="bg-red-50 border border-red-200 rounded-lg p-4">
          <p class="text-red-600">{{ error }}</p>
        </div>

        <!-- Ticket Detail -->
        <div v-else-if="ticket" class="space-y-6">
          <!-- Ticket Header -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-start">
              <div>
                <h1 class="text-2xl font-bold text-gray-800 mb-2">{{ ticket.subject }}</h1>
                <p class="text-sm text-gray-500">{{ ticket.ticketId }}</p>
              </div>
              <div class="flex items-center gap-3">
                <span
                  :class="getStatusBadgeClass(ticket.status)"
                  class="px-3 py-1 inline-flex text-sm font-semibold rounded-full"
                >
                  {{ ticket.statusLabel }}
                </span>
                <button
                  v-if="canUpdateStatus"
                  @click="showStatusModal = true; newStatus = ticket.status"
                  class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors text-sm"
                >
                  Update Status
                </button>
              </div>
            </div>
            <div class="mt-4 grid grid-cols-2 gap-4 text-sm">
              <div>
                <span class="text-gray-500">Service:</span>
                <span class="ml-2 font-medium">{{ ticket.externalServiceSource }}</span>
              </div>
              <div>
                <span class="text-gray-500">Booking Reference:</span>
                <span class="ml-2 font-medium">{{ ticket.externalBookingId }}</span>
              </div>
              <div>
                <span class="text-gray-500">Created By:</span>
                <span class="ml-2 font-medium">{{ ticket.userName }}</span>
              </div>
              <div>
                <span class="text-gray-500">Created At:</span>
                <span class="ml-2 font-medium">{{ formatDate(ticket.createdAt) }}</span>
              </div>
            </div>
          </div>

          <!-- Booking Info Section -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <h2 class="text-xl font-bold text-gray-800 mb-4">Booking Information</h2>
            
            <!-- Accommodation Booking Info -->
            <div v-if="ticket.accommodationBookingInfo" class="space-y-4">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" />
                </svg>
                <span class="font-semibold text-gray-700">Accommodation Booking</span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Property</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.accommodationBookingInfo.propertyName }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Room Type</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.accommodationBookingInfo.roomTypeName }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Room Number</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.accommodationBookingInfo.roomNumber }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Customer</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.accommodationBookingInfo.customerName }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Check-in Date</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.accommodationBookingInfo.checkInDate) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Check-out Date</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.accommodationBookingInfo.checkOutDate) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Total Price</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ ticket.accommodationBookingInfo.totalPrice.toLocaleString() }}</span>
                </div>
                <div class="flex flex-col p-3 bg-blue-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Status</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.accommodationBookingInfo.statusLabel }}</span>
                </div>
              </div>
            </div>

            <!-- Rental Booking Info -->
            <div v-else-if="ticket.rentalBookingInfo" class="space-y-4">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7h12m0 0l-4-4m4 4l-4 4m0 6H4m0 0l4 4m-4-4l4-4" />
                </svg>
                <span class="font-semibold text-gray-700">Vehicle Rental Booking</span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Vehicle</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.vehicle?.brand }} {{ ticket.rentalBookingInfo.vehicle?.model }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Customer</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.customer?.name }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Pick Up</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.pickUpLocation }} - {{ formatDate(String(ticket.rentalBookingInfo.pickUpTime)) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Drop Off</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.dropOffLocation }} - {{ formatDate(String(ticket.rentalBookingInfo.dropOffTime)) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Total Price</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ ticket.rentalBookingInfo.totalPrice?.toLocaleString() }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Status</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.status }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Include Driver</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.includeDriver ? 'Yes' : 'No' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-green-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Transmission</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.rentalBookingInfo.transmissionNeeded }}</span>
                </div>
              </div>
            </div>

            <!-- Tour Package Info -->
            <div v-else-if="ticket.tourPackageInfo" class="space-y-4">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-purple-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3.055 11H5a2 2 0 012 2v1a2 2 0 002 2 2 2 0 012 2v2.945M8 3.935V5.5A2.5 2.5 0 0010.5 8h.5a2 2 0 012 2 2 2 0 104 0 2 2 0 012-2h1.064M15 20.488V18a2 2 0 012-2h3.064M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span class="font-semibold text-gray-700">Tour Package Booking</span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg md:col-span-2">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Package Name</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.tourPackageInfo.packageName }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Package ID</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.tourPackageInfo.id }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Status</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.tourPackageInfo.status }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Start Date</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.tourPackageInfo.startDate) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">End Date</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.tourPackageInfo.endDate) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Quota</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.tourPackageInfo.quota }}</span>
                </div>
                <div class="flex flex-col p-3 bg-purple-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Price</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ ticket.tourPackageInfo.price?.toLocaleString() }}</span>
                </div>
              </div>
            </div>

            <!-- Flight Booking Info -->
            <div v-else-if="ticket.flightBookingInfo" class="space-y-4">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-orange-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 19l9 2-9-18-9 18 9-2zm0 0v-8" />
                </svg>
                <span class="font-semibold text-gray-700">Flight Booking</span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Booking ID</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.id }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Airline</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.flight?.airline?.name || 'N/A' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Route</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.flight?.originAirportCode || '?' }} → {{ ticket.flightBookingInfo.flight?.destinationAirportCode || '?' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Aircraft</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.flight?.airplane?.model || 'N/A' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Departure</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.flightBookingInfo.flight?.departureTime || '') }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Arrival</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.flightBookingInfo.flight?.arrivalTime || '') }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Terminal / Gate</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.flight?.terminal || '-' }} / {{ ticket.flightBookingInfo.flight?.gate || '-' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Class</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.classFlight?.classType || 'Economy' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Passengers</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.passengerCount || 0 }} person(s)</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Contact</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.flightBookingInfo.contactEmail }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Total Price</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ Number(ticket.flightBookingInfo.totalPrice)?.toLocaleString() }}</span>
                </div>
                <div class="flex flex-col p-3 bg-orange-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Status</span>
                  <span class="text-sm font-semibold text-gray-800">{{ getFlightStatusLabel(ticket.flightBookingInfo.status) }}</span>
                </div>
              </div>
              
              <!-- Passenger List -->
              <div v-if="ticket.flightBookingInfo.bookingPassengers && ticket.flightBookingInfo.bookingPassengers.length > 0" class="mt-4">
                <h4 class="text-sm font-semibold text-gray-700 mb-2">Passengers</h4>
                <div class="space-y-2">
                  <div 
                    v-for="(bp, index) in ticket.flightBookingInfo.bookingPassengers" 
                    :key="index"
                    class="flex items-center gap-3 p-2 bg-orange-50 rounded-lg"
                  >
                    <span class="text-xs bg-orange-200 text-orange-800 px-2 py-1 rounded">{{ index + 1 }}</span>
                    <span class="text-sm font-medium">{{ bp.passenger?.fullName || 'Unknown' }}</span>
                    <span class="text-xs text-gray-500">Seat: {{ bp.seat?.seatCode || 'TBA' }}</span>
                    <span class="text-xs text-gray-500">ID: {{ bp.passenger?.idPassport || '-' }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- Insurance Policy Info -->
            <div v-else-if="ticket.insurancePolicyInfo" class="space-y-4">
              <div class="flex items-center gap-2 mb-2">
                <svg class="w-5 h-5 text-teal-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m5.618-4.016A11.955 11.955 0 0112 2.944a11.955 11.955 0 01-8.618 3.04A12.02 12.02 0 003 9c0 5.591 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.042-.133-2.052-.382-3.016z" />
                </svg>
                <span class="font-semibold text-gray-700">Insurance Policy</span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Policy ID</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.insurancePolicyInfo.id }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Related Booking ID</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.insurancePolicyInfo.bookingId || 'N/A' }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Service Type</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.insurancePolicyInfo.service }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Status</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.insurancePolicyInfo.status }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Start Date</span>
                  <span class="text-sm font-semibold text-gray-800">{{ formatDate(ticket.insurancePolicyInfo.startDate) }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">User ID</span>
                  <span class="text-sm font-semibold text-gray-800">{{ ticket.insurancePolicyInfo.userId }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Total Price</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ Number(ticket.insurancePolicyInfo.totalPrice)?.toLocaleString() }}</span>
                </div>
                <div class="flex flex-col p-3 bg-teal-50 rounded-lg">
                  <span class="text-xs text-gray-500 uppercase font-medium mb-1">Total Coverage</span>
                  <span class="text-sm font-semibold text-gray-800">Rp {{ Number(ticket.insurancePolicyInfo.totalCoverage)?.toLocaleString() }}</span>
                </div>
              </div>
              
              <!-- Ordered Plans List -->
              <div v-if="ticket.insurancePolicyInfo.orderedPlans && ticket.insurancePolicyInfo.orderedPlans.length > 0" class="mt-4">
                <h4 class="text-sm font-semibold text-gray-700 mb-2">Insurance Plans</h4>
                <div class="space-y-3">
                  <div 
                    v-for="(plan, index) in ticket.insurancePolicyInfo.orderedPlans" 
                    :key="plan.id"
                    class="p-3 bg-teal-50 rounded-lg border border-teal-100"
                  >
                    <div class="flex items-start justify-between mb-2">
                      <div class="flex items-center gap-2">
                        <span class="text-xs bg-teal-200 text-teal-800 px-2 py-1 rounded">{{ index + 1 }}</span>
                        <span class="text-sm font-semibold text-gray-800">{{ plan.insurancePlan?.planName || 'Unknown Plan' }}</span>
                      </div>
                      <span class="text-xs px-2 py-1 rounded" :class="{
                        'bg-green-100 text-green-700': plan.status === 'ACTIVE',
                        'bg-red-100 text-red-700': plan.status === 'EXPIRED' || plan.status === 'CLAIMED',
                        'bg-yellow-100 text-yellow-700': plan.status === 'PENDING'
                      }">{{ plan.status }}</span>
                    </div>
                    <div class="grid grid-cols-2 gap-2 text-xs text-gray-600">
                      <div>
                        <span class="font-medium">Price:</span> Rp {{ plan.insurancePlan?.price?.toLocaleString() || 0 }}
                      </div>
                      <div>
                        <span class="font-medium">Coverage:</span> Rp {{ plan.insurancePlan?.totalCoverage?.toLocaleString() || 0 }}
                      </div>
                      <div class="col-span-2">
                        <span class="font-medium">Expires:</span> {{ formatDate(plan.expiredDate) }}
                      </div>
                      <div v-if="plan.insurancePlan?.description" class="col-span-2 mt-1">
                        <span class="font-medium">Description:</span> {{ plan.insurancePlan.description }}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- No Booking Info -->
            <div v-else-if="ticket.bookingInfoMessage" class="text-sm text-gray-600 p-4 bg-yellow-50 rounded-lg">
              {{ ticket.bookingInfoMessage }}
            </div>
            <div v-else class="text-sm text-gray-500 text-center py-4">
              No booking information available
            </div>
          </div>

          <!-- Progress Timeline -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-center mb-4">
              <h2 class="text-xl font-bold text-gray-800">Progress Timeline</h2>
              <button
                v-if="canAddProgress && !showProgressForm"
                @click="showProgressForm = true"
                class="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors text-sm"
              >
                Add Progress
              </button>
            </div>

            <!-- Add Progress Form -->
            <div v-if="showProgressForm" class="mb-4 p-4 bg-gray-50 rounded-lg">
              <textarea
                v-model="progressText"
                placeholder="Enter progress update..."
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent"
                rows="3"
              />
              <div class="flex gap-2 mt-2">
                <button
                  @click="addProgress"
                  class="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors text-sm"
                >
                  Submit
                </button>
                <button
                  @click="showProgressForm = false; progressText = ''"
                  class="bg-gray-300 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-400 transition-colors text-sm"
                >
                  Cancel
                </button>
              </div>
            </div>

            <!-- Progress List -->
            <div v-if="ticket.progressList && ticket.progressList.length > 0" class="space-y-3">
              <div
                v-for="progress in ticket.progressList"
                :key="progress.progressId"
                class="border-l-4 border-blue-500 pl-4 py-2"
              >
                <div class="flex justify-between items-start">
                  <div class="flex-1">
                    <p class="text-sm text-gray-800">{{ progress.text }}</p>
                    <div class="flex items-center gap-2 mt-1">
                      <span :class="getRoleColor(progress.role)" class="px-2 py-0.5 text-xs rounded">
                        {{ progress.role }}
                      </span>
                      <span class="text-xs text-gray-500">{{ progress.userName }}</span>
                      <span class="text-xs text-gray-400">{{ formatDate(progress.createdAt) }}</span>
                    </div>
                  </div>
                  <button
                    v-if="canDeleteProgressEntry(progress.userId)"
                    @click="deleteProgress(progress.progressId)"
                    class="text-red-600 hover:text-red-800 text-xs"
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
            <div v-else class="text-sm text-gray-500">
              No progress updates yet
            </div>
          </div>

          <!-- Messages Section -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-center mb-4 cursor-pointer" @click="showMessagesSection = !showMessagesSection">
              <h2 class="text-xl font-bold text-gray-800">Messages</h2>
              <svg
                class="w-5 h-5 transition-transform"
                :class="{ 'rotate-180': !showMessagesSection }"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
            </div>

            <div v-show="showMessagesSection">
              <!-- Message Tabs -->
              <div class="border-b border-gray-200 mb-4">
                <nav class="flex gap-4">
                  <button
                    @click="activeMessageTab = 'all'"
                    :class="activeMessageTab === 'all' 
                      ? 'border-b-2 border-blue-500 text-blue-600 font-semibold' 
                      : 'text-gray-500 hover:text-gray-700'"
                    class="py-2 px-4 transition-colors"
                  >
                    All Messages
                  </button>
                  <button
                    @click="activeMessageTab = 'thread'"
                    :class="activeMessageTab === 'thread' 
                      ? 'border-b-2 border-blue-500 text-blue-600 font-semibold' 
                      : 'text-gray-500 hover:text-gray-700'"
                    class="py-2 px-4 transition-colors"
                  >
                    Thread View
                  </button>
                </nav>
              </div>

              <!-- Tab Content: All Messages -->
              <div v-show="activeMessageTab === 'all'">
                <!-- Messages List -->
                <div class="space-y-3 mb-4 max-h-96 overflow-y-auto">
                  <div
                    v-for="message in ticket.messages"
                    :key="message.messageId"
                    :class="getMessageColor(message.senderRole)"
                    class="p-3 rounded-lg"
                  >
                    <div class="flex items-center gap-2 mb-1">
                      <span class="text-xs font-semibold">{{ message.senderName }}</span>
                      <span class="text-xs opacity-75">({{ message.senderRole }})</span>
                      <span class="text-xs opacity-60 ml-auto">{{ formatDate(message.createdAt) }}</span>
                    </div>
                    <p class="text-sm">{{ message.messageBody }}</p>
                  </div>
                  <div v-if="!ticket.messages || ticket.messages.length === 0" class="text-sm text-gray-500">
                    No messages yet
                  </div>
                </div>

                <!-- Send Message Form -->
                <div class="border-t pt-4">
                  <textarea
                    v-model="newMessage"
                    placeholder="Type your message..."
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    rows="3"
                  />
                  <button
                    @click="sendMessage"
                    class="mt-2 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                  >
                    Send Message
                  </button>
                </div>
              </div>

              <!-- Tab Content: Thread View -->
              <div v-show="activeMessageTab === 'thread'">
                <div class="space-y-4 mb-4 max-h-96 overflow-y-auto">
                  <!-- Group messages by sender -->
                  <div
                    v-for="message in ticket.messages"
                    :key="message.messageId"
                    :class="getMessageColor(message.senderRole)"
                    class="p-4 rounded-lg"
                  >
                    <div class="flex items-start gap-3">
                      <div class="flex-shrink-0 w-10 h-10 rounded-full bg-white flex items-center justify-center font-bold text-sm">
                        {{ message.senderName.charAt(0).toUpperCase() }}
                      </div>
                      <div class="flex-1">
                        <div class="flex items-center gap-2 mb-1">
                          <span class="text-sm font-semibold">{{ message.senderName }}</span>
                          <span class="text-xs opacity-75">({{ message.senderRole }})</span>
                          <span class="text-xs opacity-60 ml-auto">{{ formatDate(message.createdAt) }}</span>
                        </div>
                        <p class="text-sm">{{ message.messageBody }}</p>
                      </div>
                    </div>
                  </div>
                  <div v-if="!ticket.messages || ticket.messages.length === 0" class="text-sm text-gray-500 text-center py-8">
                    No messages in this thread yet
                  </div>
                </div>

                <!-- Send Message Form -->
                <div class="border-t pt-4">
                  <textarea
                    v-model="newMessage"
                    placeholder="Type your message..."
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    rows="3"
                  />
                  <button
                    @click="sendMessage"
                    class="mt-2 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                  >
                    Send Message
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Update Status Modal -->
        <div
          v-if="showStatusModal"
          class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
          @click.self="showStatusModal = false"
        >
          <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
            <h3 class="text-xl font-bold mb-4">Update Ticket Status</h3>
            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">New Status</label>
                <select
                  v-model="newStatus"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                >
                  <option :value="0">Open</option>
                  <option :value="1">In Progress</option>
                  <option :value="2">Closed</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Note (optional)</label>
                <textarea
                  v-model="statusNote"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                  rows="3"
                  placeholder="Add a note about this status change..."
                />
              </div>
              <div class="flex gap-2">
                <button
                  @click="updateStatus"
                  class="flex-1 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  Update
                </button>
                <button
                  @click="showStatusModal = false"
                  class="flex-1 bg-gray-300 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-400 transition-colors"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
