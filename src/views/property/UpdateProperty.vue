<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { propertyService } from '../../services/property.service'
import type { Property, RoomType, UpdateRoomTypeRequest } from '@/interfaces/property.interface'

const router = useRouter()
const route = useRoute()
const propertyId = route.params.id as string

interface FormData {
  propertyID: string
  propertyName: string
  address: string
  description: string
  roomTypes: UpdateRoomTypeRequest[]
}

interface FieldErrors {
  [key: string]: string | undefined
}

interface RoomTypeFieldErrors {
  [index: number]: FieldErrors | undefined
}

const form = ref<FormData>({
  propertyID: '',
  propertyName: '',
  address: '',
  description: '',
  roomTypes: []
})

const loadingProperty = ref(false)
const submitting = ref(false)
const generalError = ref('')
const successMessage = ref('')
const fieldErrors = ref<FieldErrors>({})
const roomTypeFieldErrors = ref<RoomTypeFieldErrors>({})

function getInputClass(error: string | undefined): string {
  const baseClass = 'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2'
  if (error) {
    return `${baseClass} border-red-500 focus:ring-red-500`
  }
  return `${baseClass} border-gray-300 focus:ring-blue-500`
}

function parseBackendErrors(message: string): void {
  fieldErrors.value = {}
  roomTypeFieldErrors.value = {}
  generalError.value = ''

  const errorPattern = /([^:]+):\s*([^;]+);?/g
  let match

  while ((match = errorPattern.exec(message)) !== null) {
    const fieldPath = match[1]?.trim() || ''
    const errorMsg = match[2]?.trim() || ''

    const roomTypeMatch = fieldPath.match(/roomTypes\[(\d+)\]\.(\w+)/)

    if (roomTypeMatch && roomTypeMatch[1] && roomTypeMatch[2]) {
      const index = parseInt(roomTypeMatch[1])
      const fieldName = roomTypeMatch[2]

      if (!roomTypeFieldErrors.value[index]) {
        roomTypeFieldErrors.value[index] = {}
      }
      if (fieldName) {
        roomTypeFieldErrors.value[index]![fieldName] = errorMsg
      }
    } else {
      fieldErrors.value[fieldPath] = errorMsg
    }
  }

  if (Object.keys(fieldErrors.value).length === 0 && Object.keys(roomTypeFieldErrors.value).length === 0) {
    generalError.value = message
  }
}

function validateForm(): boolean {
  fieldErrors.value = {}
  generalError.value = ''

  if (!form.value.propertyName.trim()) {
    fieldErrors.value.propertyName = 'Property name is required'
    return false
  }
  if (!form.value.address.trim()) {
    fieldErrors.value.address = 'Address is required'
    return false
  }
  if (!form.value.description.trim()) {
    fieldErrors.value.description = 'Description is required'
    return false
  }

  if (form.value.roomTypes.length === 0) {
    generalError.value = 'At least 1 room type is required'
    return false
  }

  for (let i = 0; i < form.value.roomTypes.length; i++) {
    const rt = form.value.roomTypes[i]

    if (!rt) continue

    if (!rt.capacity || rt.capacity < 1) {
      generalError.value = `Room type ${i + 1}: Capacity must be at least 1`
      return false
    }
    if (!rt.price || rt.price < 0) {
      generalError.value = `Room type ${i + 1}: Price is required`
      return false
    }
    if (!rt.description.trim()) {
      generalError.value = `Room type ${i + 1}: Description is required`
      return false
    }
    if (!rt.facility.trim()) {
      generalError.value = `Room type ${i + 1}: Facility is required`
      return false
    }
  }

  return true
}

async function onSubmit() {
  if (!validateForm()) {
    return
  }

  submitting.value = true
  generalError.value = ''
  successMessage.value = ''

  try {
    await propertyService.updateProperty(form.value)
    successMessage.value = `Property '${form.value.propertyName}' has been updated successfully!`

    setTimeout(() => {
      router.push(`/property/${propertyId}`)
    }, 1500)
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || 'Failed to update property. Please try again.'
    parseBackendErrors(errorMessage)
  } finally {
    submitting.value = false
  }
}

function goBack() {
  router.back()
}

async function loadProperty() {
  loadingProperty.value = true
  try {
    const property = await propertyService.getPropertyForEdit(propertyId)

    if (!property) {
      throw new Error('Property not found')
    }

    form.value = {
      propertyID: property.propertyID,
      propertyName: property.propertyName,
      address: property.address,
      description: property.description,
      roomTypes: property.listRoomType.map(rt => ({
        roomTypeID: rt.roomTypeID,
        name: rt.name,
        price: rt.price,
        description: rt.description,
        capacity: rt.capacity,
        facility: rt.facility
      }))
    }

    console.log('✅ Property loaded successfully:', property)
  } catch (error) {
    console.error('❌ Failed to load property:', error)
    generalError.value = 'Failed to load property. Redirecting...'
    setTimeout(() => {
      router.push('/property')
    }, 2000)
  } finally {
    loadingProperty.value = false
  }
}

onMounted(() => {
  loadProperty()
})
</script>

<template>
  <div class="w-full min-h-screen bg-blue-50">
    <div class="pt-8 px-8 pb-12">
      <div class="max-w-2xl mx-auto">
        <!-- Header -->
        <div class="mb-8">
          <h1 class="text-2xl font-bold text-gray-800">Update Property</h1>
        </div>

        <!-- Loading State -->
        <div v-if="loadingProperty" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-gray-600">Loading property data...</p>
        </div>

        <!-- Form Card -->
        <div v-else class="bg-white rounded-lg shadow-md p-8">
          <form @submit.prevent="onSubmit">
            <!-- Property Information Section -->
            <div class="grid grid-cols-2 gap-6 mb-8">
              <!-- Property ID (Disabled) -->
              <div>
                <label class="text-sm font-medium text-blue-600 mb-2 block">Property ID</label>
                <input
                  v-model="form.propertyID"
                  type="text"
                  disabled
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-100 text-gray-700 cursor-not-allowed"
                />
              </div>

              <!-- Property Name -->
              <div>
                <label class="text-sm font-medium text-blue-600 mb-2 block">Property Name</label>
                <input
                  v-model="form.propertyName"
                  type="text"
                  placeholder="Enter property name"
                  :class="getInputClass(fieldErrors.propertyName)"
                  required
                />
                <p v-if="fieldErrors.propertyName" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.propertyName }}
                </p>
              </div>

              <!-- Address -->
              <div class="col-span-2">
                <label class="text-sm font-medium text-blue-600 mb-2 block">Address</label>
                <textarea
                  v-model="form.address"
                  placeholder="Enter property address"
                  rows="3"
                  :class="getInputClass(fieldErrors.address)"
                  required
                ></textarea>
                <p v-if="fieldErrors.address" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.address }}
                </p>
              </div>

              <!-- Description -->
              <div class="col-span-2">
                <label class="text-sm font-medium text-blue-600 mb-2 block">Description</label>
                <textarea
                  v-model="form.description"
                  placeholder="Enter property description"
                  rows="3"
                  :class="getInputClass(fieldErrors.description)"
                  required
                ></textarea>
                <p v-if="fieldErrors.description" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.description }}
                </p>
              </div>
            </div>

            <!-- Room Types Section -->
            <div class="mb-8">
              <h2 class="text-lg font-bold text-gray-800 mb-4">Room Types</h2>

              <!-- Room Type List -->
              <div
                v-for="(roomType, index) in form.roomTypes"
                :key="index"
                class="mb-6 p-6 bg-blue-50 rounded-lg border border-gray-300"
              >
                <div class="flex justify-between items-center mb-4">
                  <h3 class="font-semibold text-gray-800">{{ roomType.name }}</h3>
                </div>

                <div class="grid grid-cols-2 gap-4">
                  <!-- Room Type ID (Disabled) -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Room Type ID</label>
                    <input
                      :value="roomType.roomTypeID"
                      type="text"
                      disabled
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-100 text-gray-700 cursor-not-allowed"
                    />
                  </div>

                  <!-- Name (Disabled) -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Name</label>
                    <input
                      :value="roomType.name"
                      type="text"
                      disabled
                      class="w-full px-3 py-2 border border-gray-300 rounded-lg bg-gray-100 text-gray-700 cursor-not-allowed"
                    />
                  </div>

                  <!-- Capacity -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Capacity</label>
                    <input
                      v-model.number="roomType.capacity"
                      type="number"
                      min="1"
                      placeholder="0"
                      :class="getInputClass(roomTypeFieldErrors[index]?.capacity)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.capacity" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].capacity }}
                    </p>
                  </div>

                  <!-- Price -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Price</label>
                    <input
                      v-model.number="roomType.price"
                      type="number"
                      min="0"
                      placeholder="0"
                      :class="getInputClass(roomTypeFieldErrors[index]?.price)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.price" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].price }}
                    </p>
                  </div>

                  <!-- Facility -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Facility</label>
                    <input
                      v-model="roomType.facility"
                      type="text"
                      placeholder="e.g., AC, WiFi, TV"
                      :class="getInputClass(roomTypeFieldErrors[index]?.facility)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.facility" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].facility }}
                    </p>
                  </div>

                  <!-- Description -->
                  <div class="col-span-2">
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Description</label>
                    <textarea
                      v-model="roomType.description"
                      placeholder="Enter room description"
                      rows="2"
                      :class="getInputClass(roomTypeFieldErrors[index]?.description)"
                      required
                    ></textarea>
                    <p v-if="roomTypeFieldErrors[index]?.description" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].description }}
                    </p>
                  </div>
                </div>
              </div>
            </div>

            <!-- General Error Alert -->
            <div
              v-if="generalError"
              class="mb-6 p-4 bg-red-100 border border-red-400 rounded-lg"
            >
              <p class="text-red-700 text-sm font-medium">{{ generalError }}</p>
            </div>

            <!-- Success Alert -->
            <div
              v-if="successMessage"
              class="mb-6 p-4 bg-green-100 border border-green-400 rounded-lg"
            >
              <p class="text-green-700 text-sm font-medium">{{ successMessage }}</p>
            </div>

            <!-- Form Actions -->
            <div class="flex gap-4 justify-end">
              <button
                type="button"
                @click="goBack"
                class="px-6 py-2 bg-gray-500 text-white rounded-lg hover:bg-gray-600 font-medium"
              >
                Back
              </button>
              <button
                type="submit"
                :disabled="submitting"
                class="px-6 py-2 bg-blue-600 text-white rounded-lg hover:bg-blue-700 disabled:bg-gray-400 font-medium"
              >
                {{ submitting ? 'Saving...' : 'Update Property' }}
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