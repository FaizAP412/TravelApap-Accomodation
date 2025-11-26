<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import reviewService from '@/services/review.service'
import type { AccommodationReview } from '@/interfaces/review.interface'

const route = useRoute()
const router = useRouter()

const customerId = ref<string>(route.params.customerId as string)
const reviews = ref<AccommodationReview[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

// TODO: RBAC - Get from auth store
const isCustomer = ref(false)

const fetchReviews = async () => {
  loading.value = true
  error.value = null
  
  try {
    reviews.value = await reviewService.getReviewsByCustomer(customerId.value)
  } catch (err: any) {
    error.value = err.message || 'Failed to fetch reviews'
    console.error('Error fetching reviews:', err)
  } finally {
    loading.value = false
  }
}

const getStarRating = (rating: number) => {
  return '⭐'.repeat(Math.round(rating))
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('id-ID', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const goBack = () => {
  router.back()
}

const navigateToProperty = (propertyId: string) => {
  router.push(`/property/${propertyId}`)
}

onMounted(() => {
  fetchReviews()
})
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-5xl mx-auto">
        <!-- Header -->
        <div class="flex items-center justify-between mb-6">
          <div class="flex items-center gap-4">
            <button
              @click="goBack"
              class="bg-white p-2 rounded-lg hover:bg-gray-100 transition-colors"
            >
              <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
              </svg>
            </button>
            <h1 class="text-3xl font-bold text-gray-800">My Reviews</h1>
          </div>
        </div>

        <!-- Loading State -->
        <div v-if="loading" class="text-center py-12">
          <div class="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
          <p class="mt-4 text-gray-600">Loading your reviews...</p>
        </div>

        <!-- Error State -->
        <div v-else-if="error" class="bg-red-50 border border-red-200 rounded-lg p-6 text-center">
          <p class="text-red-600">{{ error }}</p>
          <button
            @click="fetchReviews"
            class="mt-4 bg-red-600 text-white px-6 py-2 rounded-lg hover:bg-red-700 transition-colors"
          >
            Try Again
          </button>
        </div>

        <!-- Reviews List -->
        <div v-else-if="reviews.length > 0" class="space-y-4">
          <div
            v-for="review in reviews"
            :key="review.reviewId"
            class="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow"
          >
            <!-- Property Header -->
            <div class="flex items-start justify-between mb-4">
              <div class="flex-1">
                <button
                  @click="navigateToProperty(review.propertyId)"
                  class="text-lg font-semibold text-blue-600 hover:text-blue-800 hover:underline text-left"
                >
                  {{ review.propertyName }}
                </button>
                <p class="text-sm text-gray-500 mt-1">{{ formatDate(review.createdAt) }}</p>
              </div>
              <div class="text-right">
                <div class="text-2xl">{{ getStarRating(review.overallRating) }}</div>
                <p class="text-sm text-gray-600 font-medium">{{ review.overallRating.toFixed(1) }}</p>
              </div>
            </div>

            <!-- Rating Details -->
            <div class="grid grid-cols-2 md:grid-cols-4 gap-4 mb-4 p-4 bg-gray-50 rounded-lg">
              <div class="text-center">
                <p class="text-xs text-gray-600">Cleanliness</p>
                <p class="font-semibold text-blue-600">{{ review.cleanlinessRating }}/5</p>
              </div>
              <div class="text-center">
                <p class="text-xs text-gray-600">Location</p>
                <p class="font-semibold text-blue-600">{{ review.locationRating }}/5</p>
              </div>
              <div class="text-center">
                <p class="text-xs text-gray-600">Accuracy</p>
                <p class="font-semibold text-blue-600">{{ review.accuracyRating }}/5</p>
              </div>
              <div class="text-center">
                <p class="text-xs text-gray-600">Value</p>
                <p class="font-semibold text-blue-600">{{ review.valueRating }}/5</p>
              </div>
            </div>

            <!-- Comment -->
            <div class="border-t pt-4">
              <p class="text-gray-700 leading-relaxed">{{ review.comment }}</p>
            </div>

            <!-- Booking ID -->
            <div class="mt-4 flex items-center justify-between">
              <div class="text-sm text-gray-500">
                <span class="font-medium">Booking ID:</span> {{ review.accommodationBookingId }}
              </div>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div v-else class="bg-white rounded-lg shadow-md p-12 text-center">
          <svg class="w-20 h-20 mx-auto text-gray-400 mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M7 8h10M7 12h4m1 8l-4-4H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-3l-4 4z" />
          </svg>
          <h3 class="text-xl font-semibold text-gray-700 mb-2">No Reviews Yet</h3>
          <p class="text-gray-500">You haven't written any reviews yet.</p>
        </div>
      </div>
    </div>
  </div>
</template>
