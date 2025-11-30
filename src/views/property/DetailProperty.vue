<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { usePropertyStore } from '@/stores/property/property.store'
import VButton from '../../components/common/VButton.vue'
import VPropertyInfo from '@/components/property/VInfoProperty.vue'
import VDateFilter from '@/components/property/VFilterDateProperty.vue'
import VRoomTypeList from '@/components/property/VTableRoom.vue'
import VDeletePropertyModal from '@/components/property/VDeletePropertyModal.vue'
import { propertyService } from '../../services/property.service'
import VMaintenanceModal from '@/components/property/VMaintenanceModal.vue'
import type { CreateRoomMaintenanceRequest, Room } from '../../interfaces/property.interface'
import { canManageProperty } from '@/lib/rbac'

const route = useRoute()
const router = useRouter()
const propertyStore = usePropertyStore()
const deleteModalRef = ref<InstanceType<typeof VDeletePropertyModal>>()
const propertyId = String(route.params.id)

// Check if current user can manage this property
const canManageThisProperty = computed(() => {
  return canManageProperty(propertyStore.currentProperty?.ownerID)
})

const isDeleteModalOpen = ref(false)
const isDeleting = ref(false)
const checkIn = ref('')
const checkOut = ref('')
const isMaintenanceModalOpen = ref(false)
const isSchedulingMaintenance = ref(false)
const selectedRoom = ref<Room | null>(null)
const isLoadingFilter = ref(false)

function goBack() {
  router.push('/property')
}

function onAddRoom() {
  router.push(`/property/updateroom/${propertyId}`)
}

function onUpdateProperty() {
  router.push(`/property/update/${propertyId}`)
}

function showDeleteModal() {
  isDeleteModalOpen.value = true
}

async function onConfirmDelete() {
  isDeleting.value = true
  try {
    const message = await propertyService.deleteProperty(propertyId)
    
    // Close modal and show success
    isDeleteModalOpen.value = false
    
    // Redirect after 2 seconds
    setTimeout(() => {
      router.push('/property')
    }, 2000)
  } catch (error: any) {
    const errorMsg = error?.response?.data?.message || 'Failed to deactivate property'
    console.error('❌ Delete failed:', errorMsg)
    deleteModalRef.value?.setError(errorMsg)
  } finally {
    isDeleting.value = false
  }
}

function onBook(room: any) {
  // This is now handled by VRoomTypeList with proper route
  console.log('Book room:', room)
}

function onMaintenance(room: Room) {
  selectedRoom.value = room
  isMaintenanceModalOpen.value = true
}

async function onSubmitMaintenance(maintenanceData: CreateRoomMaintenanceRequest) {
  isSchedulingMaintenance.value = true

  try {
    const response = await propertyService.createRoomMaintenance(maintenanceData)
    
    // Close modal
    isMaintenanceModalOpen.value = false
    selectedRoom.value = null
    
    // Reload property to refresh the room status
    setTimeout(() => {
      loadPropertyWithDates()
    }, 1500)
  } catch (error: any) {
    const errorMsg = error?.response?.data?.message || 'Failed to schedule room maintenance'
    console.error('❌ Maintenance scheduling failed:', errorMsg)
  } finally {
    isSchedulingMaintenance.value = false
  }
}

// Fungsi untuk load property dengan date filter
async function loadPropertyWithDates() {
  isLoadingFilter.value = true
  try {
    const checkInDate = checkIn.value ? new Date(checkIn.value) : null
    const checkOutDate = checkOut.value ? new Date(checkOut.value) : null
    
    console.log('📡 Fetching property with dates:', { checkIn: checkIn.value, checkOut: checkOut.value })
    
    const propertyDetail = await propertyService.getPropertyDetail(
      propertyId,
      checkIn.value || undefined,
      checkOut.value || undefined
    )
    
    if (propertyDetail) {
      // Update currentProperty di store dengan data baru
      propertyStore.currentProperty = propertyDetail
      console.log('✅ Property loaded with availability data:', propertyDetail)
    } else {
      console.error('❌ Failed to load property detail')
    }
  } catch (error: any) {
    console.error('❌ Error loading property with dates:', error)
  } finally {
    isLoadingFilter.value = false
  }
}

async function onApplyFilter(ci: string, co: string) {
  console.log('📅 DetailProperty.onApplyFilter called:', { ci, co })
  checkIn.value = ci
  checkOut.value = co
  console.log('📅 State updated:', { checkIn: checkIn.value, checkOut: checkOut.value })
  
  // Fetch property data dengan date filter
  await loadPropertyWithDates()
}

function onClearFilter() {
  console.log('🧹 DetailProperty.onClearFilter called')
  checkIn.value = ''
  checkOut.value = ''
  console.log('📅 State cleared:', { checkIn: checkIn.value, checkOut: checkOut.value })
  
  // Reload property tanpa date filter
  loadPropertyWithDates()
}

onMounted(async () => {
  await propertyStore.getPropertyById(propertyId)
})
</script>

<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100">
    
    <div class="pt-20 px-4 pb-12">
      <div class="max-w-7xl mx-auto">
        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
          <h1 class="text-3xl font-bold text-gray-800">Property Details</h1>
          <div class="flex gap-2">
            <VButton
              @click="router.push(`/reviews/property/${propertyId}`)"
              variant="secondary"
              class="bg-purple-600 text-white hover:bg-purple-700"
            >
              <svg class="w-5 h-5 inline-block mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11.049 2.927c.3-.921 1.603-.921 1.902 0l1.519 4.674a1 1 0 00.95.69h4.915c.969 0 1.371 1.24.588 1.81l-3.976 2.888a1 1 0 00-.363 1.118l1.518 4.674c.3.922-.755 1.688-1.538 1.118l-3.976-2.888a1 1 0 00-1.176 0l-3.976 2.888c-.783.57-1.838-.197-1.538-1.118l1.518-4.674a1 1 0 00-.363-1.118l-3.976-2.888c-.784-.57-.38-1.81.588-1.81h4.914a1 1 0 00.951-.69l1.519-4.674z" />
              </svg>
              View Reviews
            </VButton>
            <VButton
              v-if="canManageThisProperty && propertyStore.currentProperty?.activeStatus === 1"
              @click="onAddRoom"
              variant="primary"
              class="bg-blue-600 text-white hover:bg-blue-700"
            >
              Add Room
            </VButton>
            <VButton
              v-if="canManageThisProperty && propertyStore.currentProperty?.activeStatus === 1"
              @click="onUpdateProperty"
              variant="warning"
              class="bg-yellow-500 text-white hover:bg-yellow-600"
            >
              Update Property
            </VButton>
            <VButton
              v-if="canManageThisProperty && propertyStore.currentProperty?.activeStatus === 1"
              @click="showDeleteModal"
              :disabled="isDeleting"
              variant="danger"
              class="bg-red-600 text-white hover:bg-red-700"
            >
             Delete Property
            </VButton>
          </div>
        </div>

        <!-- Loading State -->
        <div v-if="propertyStore.loading" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-gray-500">Loading property details...</p>
        </div>

        <!-- Error State -->
        <div v-else-if="propertyStore.error" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-red-500">{{ propertyStore.error }}</p>
        </div>

        <!-- Property Details -->
        <template v-else-if="propertyStore.currentProperty">
          <VPropertyInfo :property="propertyStore.currentProperty" />

          <!-- Debug Info -->
          <div class="mt-4 bg-blue-50 p-3 rounded text-sm text-blue-700">
            📅 Current Filter: CheckIn={{ checkIn }} | CheckOut={{ checkOut }}
            <span v-if="isLoadingFilter" class="ml-2">⏳ Loading...</span>
          </div>

          <section class="mt-6">
            <VDateFilter
              :check-in="checkIn"
              :check-out="checkOut"
              @apply="onApplyFilter"
              @clear="onClearFilter"
            />

            <VRoomTypeList
              :room-types="propertyStore.currentProperty.listRoomType ?? []"
              :check-in-date="checkIn"
              :check-out-date="checkOut"
              :property-owner-id="propertyStore.currentProperty.ownerID"
              @book="onBook"
              @maintenance="onMaintenance"
            />
          </section>
        </template>
      </div>
    </div>
    
    <VDeletePropertyModal
      ref="deleteModalRef"
      :is-open="isDeleteModalOpen"
      :property="propertyStore.currentProperty"
      :loading="isDeleting"
      @confirm="onConfirmDelete"
      @cancel="isDeleteModalOpen = false"
    />

    <VMaintenanceModal
      :is-open="isMaintenanceModalOpen"
      :room="selectedRoom"
      :loading="isSchedulingMaintenance"
      @submit="onSubmitMaintenance"
      @cancel="isMaintenanceModalOpen = false"
    />
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>