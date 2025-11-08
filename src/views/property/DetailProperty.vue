<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100">
    
    <div class="pt-20 px-4 pb-12">
      <div class="max-w-7xl mx-auto">
        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
          <h1 class="text-3xl font-bold text-gray-800">Property Details</h1>
          <div class="flex gap-2">
            <VButton
              v-if="propertyStore.currentProperty?.activeStatus === 1"
              @click="onAddRoom"
              variant="primary"
              class="bg-blue-600 text-white hover:bg-blue-700"
            >
              Add Room
            </VButton>
            <VButton
              v-if="propertyStore.currentProperty?.activeStatus === 1"
              @click="onUpdateProperty"
              variant="warning"
              class="bg-yellow-500 text-white hover:bg-yellow-600"
            >
              Update Property
            </VButton>
            <VButton
              v-if="propertyStore.currentProperty?.activeStatus === 1"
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

          <section class="mt-6">
            <VDateFilter
              :check-in="checkIn"
              :check-out="checkOut"
              @apply="onApplyFilter"
              @back="goBack"
            />

            <VRoomTypeList
              :room-types="propertyStore.currentProperty.listRoomType ?? []"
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

<script setup lang="ts">
import { ref, onMounted } from 'vue'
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


const route = useRoute()
const router = useRouter()
const propertyStore = usePropertyStore()
const deleteModalRef = ref<InstanceType<typeof VDeletePropertyModal>>()
const maintenanceModalRef = ref<InstanceType<typeof VMaintenanceModal>>()
const propertyId = String(route.params.id)

const isDeleteModalOpen = ref(false)
const isDeleting = ref(false)
const checkIn = ref('')
const checkOut = ref('')
const successMessage = ref('')
const errorMessage = ref('')
const isMaintenanceModalOpen = ref(false)
const isSchedulingMaintenance = ref(false)
const selectedRoom = ref<Room | null>(null)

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
    
    successMessage.value = message || 'Property has been deactivated successfully!'
    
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
  router.push({ path: '/booking/create', query: { roomId: room.roomID } })
}

function onMaintenance(room: Room) {
  selectedRoom.value = room
  isMaintenanceModalOpen.value = true
}

async function onSubmitMaintenance(maintenanceData: CreateRoomMaintenanceRequest) {
  isSchedulingMaintenance.value = true
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const response = await propertyService.createRoomMaintenance(maintenanceData)
    
    successMessage.value = `✅ Room maintenance scheduled successfully for ${response.roomNumber}`
    
    // Close modal
    isMaintenanceModalOpen.value = false
    selectedRoom.value = null
    
    // Reload property to refresh the room status
    setTimeout(() => {
      propertyStore.getPropertyById(propertyId)
    }, 1500)
  } catch (error: any) {
    const errorMsg = error?.response?.data?.message || 'Failed to schedule room maintenance'
    console.error('❌ Maintenance scheduling failed:', errorMsg)
    errorMessage.value = errorMsg
  } finally {
    isSchedulingMaintenance.value = false
  }
}

async function onApplyFilter(ci: string, co: string) {
  checkIn.value = ci
  checkOut.value = co
  // TODO: Implement filter by date in API
  await propertyStore.getPropertyById(propertyId)
}

onMounted(async () => {
  await propertyStore.getPropertyById(propertyId)
})
</script>

<style scoped>
/* Tailwind CSS handles all styling */
</style>