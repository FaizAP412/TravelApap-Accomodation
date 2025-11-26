<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import reviewService from '@/services/review.service'
import { useBookingStore } from '@/stores/accomodationbooking/booking.store'
import type { CreateReviewRequest } from '@/interfaces/review.interface'
import type { AccommodationBooking } from '@/interfaces/booking.interface'

const route = useRoute()
const router = useRouter()
const bookingStore = useBookingStore()

const bookingId = ref<string>(route.params.bookingId as string)
const booking = ref<AccommodationBooking | null>(null)
const loading = ref(false)
const error = ref<string | null>(null)
const successMessage = ref<string | null>(null)

// Get customerId from booking data
const customerId = computed(() => booking.value?.customerID || '')

// Form fields
const cleanlinessRating = ref<number>(5)
const locationRating = ref<number>(5)
const accuracyRating = ref<number>(5)
const valueRating = ref<number>(5)
const comment = ref<string>('')

// Validation
const isFormValid = computed(() => {
  return (
    cleanlinessRating.value >= 1 &&
    cleanlinessRating.value <= 5 &&
    locationRating.value >= 1 &&
    locationRating.value <= 5 &&
    accuracyRating.value >= 1 &&
    accuracyRating.value <= 5 &&
    valueRating.value >= 1 &&
    valueRating.value <= 5 &&
    comment.value.trim().length >= 10
  )
})

const overallRating = computed(() => {
  return (
    (cleanlinessRating.value +
      locationRating.value +
      accuracyRating.value +
      valueRating.value) /
    4
  )
})

// Load booking data on mount
onMounted(async () => {
  if (!bookingId.value) {
    error.value = 'Booking ID not found'
    return
  }

  try {
    const result = await bookingStore.getBookingById(bookingId.value)
    if (result) {
      booking.value = result
    } else {
      error.value = 'Failed to load booking details'
    }
  } catch (err: any) {
    error.value = err.message || 'Error loading booking'
    console.error('Error loading booking:', err)
  }
})

const submitReview = async () => {
  if (!isFormValid.value) {
    error.value = 'Please fill all fields correctly'
    return
  }

  if (!customerId.value) {
    error.value = 'Customer ID not found'
    return
  }

  loading.value = true
  error.value = null
  successMessage.value = null

  try {
    const reviewData: CreateReviewRequest = {
      accommodationBookingId: bookingId.value,
      cleanlinessRating: cleanlinessRating.value,
      locationRating: locationRating.value,
      accuracyRating: accuracyRating.value,
      valueRating: valueRating.value,
      comment: comment.value.trim()
    }

    await reviewService.createReview(reviewData, customerId.value)
    
    successMessage.value = 'Review submitted successfully!'
    
    // Redirect after 2 seconds
    setTimeout(() => {
      router.push(`/bookings/${bookingId.value}`)
    }, 2000)
  } catch (err: any) {
    error.value = err.message || 'Failed to submit review'
    console.error('Error submitting review:', err)
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const getRatingStars = (rating: number) => {
  return '⭐'.repeat(rating) + '☆'.repeat(5 - rating)
}
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-3xl mx-auto">
        <!-- Header -->
        <div class="flex items-center gap-4 mb-6">
          <button
            @click="goBack"
            class="bg-white p-2 rounded-lg hover:bg-gray-100 transition-colors"
          >
            <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
            </svg>
          </button>
          <h1 class="text-3xl font-bold text-gray-800">Write a Review</h1>
        </div>

        <!-- Success Message -->
        <div v-if="successMessage" class="bg-green-50 border border-green-200 rounded-lg p-4 mb-6">
          <p class="text-green-700 font-medium">{{ successMessage }}</p>
        </div>

        <!-- Error Message -->
        <div v-if="error" class="bg-red-50 border border-red-200 rounded-lg p-4 mb-6">
          <p class="text-red-600">{{ error }}</p>
        </div>

        <!-- Form -->
        <div class="bg-white rounded-lg shadow-md p-8">
          <form @submit.prevent="submitReview" class="space-y-6">
            <!-- Overall Rating Display -->
            <div class="text-center p-6 bg-blue-50 rounded-lg">
              <p class="text-sm text-gray-600 mb-2">Overall Rating</p>
              <div class="text-4xl mb-2">{{ getRatingStars(Math.round(overallRating)) }}</div>
              <p class="text-2xl font-bold text-blue-600">{{ overallRating.toFixed(1) }} / 5.0</p>
            </div>

            <!-- Cleanliness Rating -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Cleanliness Rating
              </label>
              <div class="flex items-center gap-4">
                <input
                  v-model.number="cleanlinessRating"
                  type="range"
                  min="1"
                  max="5"
                  step="1"
                  class="flex-1 h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                />
                <span class="text-2xl font-bold text-blue-600 w-12">{{ cleanlinessRating }}</span>
              </div>
              <div class="text-sm text-center mt-2">{{ getRatingStars(cleanlinessRating) }}</div>
            </div>

            <!-- Location Rating -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Location Rating
              </label>
              <div class="flex items-center gap-4">
                <input
                  v-model.number="locationRating"
                  type="range"
                  min="1"
                  max="5"
                  step="1"
                  class="flex-1 h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                />
                <span class="text-2xl font-bold text-blue-600 w-12">{{ locationRating }}</span>
              </div>
              <div class="text-sm text-center mt-2">{{ getRatingStars(locationRating) }}</div>
            </div>

            <!-- Accuracy Rating -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Accuracy Rating
              </label>
              <div class="flex items-center gap-4">
                <input
                  v-model.number="accuracyRating"
                  type="range"
                  min="1"
                  max="5"
                  step="1"
                  class="flex-1 h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                />
                <span class="text-2xl font-bold text-blue-600 w-12">{{ accuracyRating }}</span>
              </div>
              <div class="text-sm text-center mt-2">{{ getRatingStars(accuracyRating) }}</div>
            </div>

            <!-- Value Rating -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Value for Money Rating
              </label>
              <div class="flex items-center gap-4">
                <input
                  v-model.number="valueRating"
                  type="range"
                  min="1"
                  max="5"
                  step="1"
                  class="flex-1 h-2 bg-gray-200 rounded-lg appearance-none cursor-pointer"
                />
                <span class="text-2xl font-bold text-blue-600 w-12">{{ valueRating }}</span>
              </div>
              <div class="text-sm text-center mt-2">{{ getRatingStars(valueRating) }}</div>
            </div>

            <!-- Comment -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Your Review
                <span class="text-red-500">*</span>
              </label>
              <textarea
                v-model="comment"
                rows="6"
                placeholder="Share your experience with this property..."
                class="w-full px-4 py-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                :class="{ 'border-red-500': comment.trim().length > 0 && comment.trim().length < 10 }"
              ></textarea>
              <p class="text-sm text-gray-500 mt-1">
                Minimum 10 characters ({{ comment.trim().length }}/10)
              </p>
            </div>

            <!-- Booking ID Info -->
            <div class="bg-gray-50 p-4 rounded-lg">
              <p class="text-sm text-gray-600">
                <span class="font-medium">Booking ID:</span> {{ bookingId }}
              </p>
            </div>

            <!-- Submit Button -->
            <div class="flex gap-4">
              <button
                type="button"
                @click="goBack"
                class="flex-1 bg-gray-300 text-gray-700 px-6 py-3 rounded-lg hover:bg-gray-400 transition-colors font-semibold"
              >
                Cancel
              </button>
              <button
                type="submit"
                :disabled="!isFormValid || loading"
                class="flex-1 bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold disabled:bg-gray-400 disabled:cursor-not-allowed"
              >
                {{ loading ? 'Submitting...' : 'Submit Review' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
input[type='range']::-webkit-slider-thumb {
  appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #2563eb;
  cursor: pointer;
}

input[type='range']::-moz-range-thumb {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: #2563eb;
  cursor: pointer;
  border: none;
}
</style>
