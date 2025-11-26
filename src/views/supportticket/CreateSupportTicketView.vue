<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import supportTicketService from '@/services/supportticket.service'
import { ServiceSource } from '@/interfaces/supportticket.interface'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'

const router = useRouter()
const bookingStore = useBookingStore()

// User info - temporary input until auth store is implemented
const currentUserId = ref<string>('')
const currentUserName = ref<string>('')

// Form data
const selectedServiceSource = ref<string>('')
const selectedBookingId = ref<string>('')
const subject = ref('')
const description = ref('')

// Loading states
const loadingBookings = ref(false)
const submitting = ref(false)
const error = ref<string | null>(null)

// Bookings list for selected service
const availableBookings = ref<any[]>([])

const serviceSourceOptions = [
  { value: ServiceSource.ACCOMMODATION, label: 'Accommodation' },
  { value: ServiceSource.FLIGHT, label: 'Flight' },
  { value: ServiceSource.VEHICLE_RENTAL, label: 'Vehicle Rental' },
  { value: ServiceSource.INSURANCE, label: 'Insurance' },
  { value: ServiceSource.PACKAGE, label: 'Package' }
]

const isFormValid = computed(() => {
  return currentUserId.value.trim() !== '' &&
         currentUserName.value.trim() !== '' &&
         selectedServiceSource.value !== '' &&
         selectedBookingId.value !== '' &&
         subject.value.trim() !== '' &&
         subject.value.length <= 500
})

// Watch for service source changes to load bookings
watch(selectedServiceSource, async (newValue) => {
  selectedBookingId.value = ''
  availableBookings.value = []
  
  if (!newValue) return

  loadingBookings.value = true
  error.value = null

  try {
    // Load bookings based on selected service source
    // For Accommodation, we can use the existing booking store
    if (newValue === ServiceSource.ACCOMMODATION) {
      await bookingStore.fetchAllBookings()
      availableBookings.value = bookingStore.bookings.map((booking: any) => ({
        id: booking.bookingID,
        label: `${booking.bookingID} - ${booking.propertyName || 'Property'} (Status: ${booking.status})`,
        data: booking
      }))
    } else {
      // TODO: Implement fetching bookings for other service sources
      // This would require separate API calls to flight-app, rental-app, etc.
      availableBookings.value = []
      error.value = `Booking retrieval for ${newValue} is not yet implemented`
    }
  } catch (err: any) {
    error.value = err.message || 'Failed to load bookings'
    console.error('Error loading bookings:', err)
  } finally {
    loadingBookings.value = false
  }
})

const createTicket = async () => {
  if (!isFormValid.value) {
    alert('Please fill in all required fields')
    return
  }

  submitting.value = true
  error.value = null

  try {
    await supportTicketService.createTicket({
      userId: currentUserId.value,
      userName: currentUserName.value,
      subject: subject.value,
      description: description.value || undefined,
      externalServiceSource: selectedServiceSource.value,
      externalBookingId: selectedBookingId.value
    })

    // Navigate to tickets list
    router.push('/tickets')
  } catch (err: any) {
    error.value = err.message || 'Failed to create ticket'
    console.error('Error creating ticket:', err)
  } finally {
    submitting.value = false
  }
}

const cancel = () => {
  router.push('/tickets')
}
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-2xl mx-auto">
        <!-- Header -->
        <div class="mb-6">
          <h1 class="text-3xl font-bold text-gray-800">Create Support Ticket</h1>
          <p class="text-gray-600 mt-2">Submit a support request for your booking</p>
        </div>

        <!-- Form Card -->
        <div class="bg-white rounded-lg shadow-md p-6">
          <!-- Error Message -->
          <div v-if="error" class="mb-4 bg-red-50 border border-red-200 rounded-lg p-4">
            <p class="text-red-600">{{ error }}</p>
          </div>

          <!-- User ID Input (Temporary) -->
          <div class="mb-6">
            <label for="userId" class="block text-sm font-medium text-gray-700 mb-2">
              User ID <span class="text-red-500">*</span>
            </label>
            <input
              id="userId"
              v-model="currentUserId"
              type="text"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Enter your user ID (UUID)"
              required
            />
            <p class="text-xs text-gray-500 mt-1">Your user ID (temporary until auth is implemented)</p>
          </div>

          <!-- User Name Input (Temporary) -->
          <div class="mb-6">
            <label for="userName" class="block text-sm font-medium text-gray-700 mb-2">
              User Name <span class="text-red-500">*</span>
            </label>
            <input
              id="userName"
              v-model="currentUserName"
              type="text"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Enter your name"
              required
            />
            <p class="text-xs text-gray-500 mt-1">Your display name</p>
          </div>

          <!-- Service Source Selection -->
          <div class="mb-6">
            <label for="serviceSource" class="block text-sm font-medium text-gray-700 mb-2">
              Service Source <span class="text-red-500">*</span>
            </label>
            <select
              id="serviceSource"
              v-model="selectedServiceSource"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              required
            >
              <option value="">Select a service...</option>
              <option v-for="opt in serviceSourceOptions" :key="opt.value" :value="opt.value">
                {{ opt.label }}
              </option>
            </select>
            <p class="text-xs text-gray-500 mt-1">Select the type of service your ticket is related to</p>
          </div>

          <!-- Booking Selection -->
          <div v-if="selectedServiceSource" class="mb-6">
            <label for="bookingId" class="block text-sm font-medium text-gray-700 mb-2">
              Related Booking <span class="text-red-500">*</span>
            </label>
            <select
              id="bookingId"
              v-model="selectedBookingId"
              :disabled="loadingBookings || availableBookings.length === 0"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent disabled:bg-gray-100"
              required
            >
              <option value="">
                {{ loadingBookings ? 'Loading bookings...' : 'Select a booking...' }}
              </option>
              <option v-for="booking in availableBookings" :key="booking.id" :value="booking.id">
                {{ booking.label }}
              </option>
            </select>
            <p class="text-xs text-gray-500 mt-1">
              Select the booking this ticket is related to
            </p>
            <p v-if="availableBookings.length === 0 && !loadingBookings" class="text-xs text-orange-600 mt-1">
              No bookings found for this service
            </p>
          </div>

          <!-- Subject -->
          <div class="mb-6">
            <label for="subject" class="block text-sm font-medium text-gray-700 mb-2">
              Subject <span class="text-red-500">*</span>
            </label>
            <input
              id="subject"
              v-model="subject"
              type="text"
              maxlength="500"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Brief description of your issue"
              required
            />
            <div class="flex justify-between mt-1">
              <p class="text-xs text-gray-500">A brief summary of your issue</p>
              <p class="text-xs text-gray-500">{{ subject.length }}/500</p>
            </div>
          </div>

          <!-- Description -->
          <div class="mb-6">
            <label for="description" class="block text-sm font-medium text-gray-700 mb-2">
              Description (Optional)
            </label>
            <textarea
              id="description"
              v-model="description"
              rows="5"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              placeholder="Provide more details about your issue..."
            />
            <p class="text-xs text-gray-500 mt-1">Add any additional details that might help us resolve your issue</p>
          </div>

          <!-- Action Buttons -->
          <div class="flex gap-3">
            <button
              @click="createTicket"
              :disabled="!isFormValid || submitting"
              class="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold disabled:bg-gray-300 disabled:cursor-not-allowed"
            >
              {{ submitting ? 'Creating...' : 'Create Ticket' }}
            </button>
            <button
              @click="cancel"
              :disabled="submitting"
              class="flex-1 bg-gray-300 text-gray-700 px-6 py-3 rounded-lg hover:bg-gray-400 transition-colors font-semibold disabled:opacity-50 disabled:cursor-not-allowed"
            >
              Cancel
            </button>
          </div>
        </div>

        <!-- Help Text -->
        <div class="mt-6 bg-blue-50 border border-blue-200 rounded-lg p-4">
          <h3 class="text-sm font-semibold text-blue-800 mb-2">Need Help?</h3>
          <ul class="text-sm text-blue-700 space-y-1">
            <li>• Select the service type your issue is related to</li>
            <li>• Choose the specific booking that has the problem</li>
            <li>• Provide a clear subject line describing your issue</li>
            <li>• Add any additional details that might help us resolve your issue faster</li>
            <li>• You can track your ticket status after submission</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>
