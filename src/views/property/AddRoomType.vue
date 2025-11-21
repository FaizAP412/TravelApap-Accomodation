<template>
  <div class="w-full min-h-screen bg-blue-50">
    <div class="pt-8 px-8 pb-12">
      <div class="max-w-4xl mx-auto">
        <!-- Header -->
        <div class="mb-8">
          <h1 class="text-2xl font-bold text-gray-800">
            Add Rooms for Property
            <span class="text-blue-600">{{ propertyId }}</span>
          </h1>
        </div>

        <!-- Form Card -->
        <div class="bg-white rounded-lg shadow-md p-8">
          <!-- Error Messages -->
          <div v-if="generalError" class="mb-6 p-4 bg-red-100 border border-red-400 rounded-lg">
            <p class="text-red-700 text-sm font-medium">{{ generalError }}</p>
          </div>

          <!-- Success Message -->
          <div v-if="successMessage" class="mb-6 p-4 bg-green-100 border border-green-400 rounded-lg">
            <p class="text-green-700 text-sm font-medium">{{ successMessage }}</p>
          </div>

          <form @submit.prevent="onSubmit">
            <!-- Room Types Section -->
            <div class="mb-8">
              <h2 class="text-lg font-bold text-gray-800 mb-4">Room Types</h2>

              <!-- Room Type List -->
              <div
                v-for="(roomType, index) in roomTypes"
                :key="index"
                class="mb-6 p-6 bg-blue-50 rounded-lg border"
                :class="roomTypeFieldErrors[index] ? 'border-red-400' : 'border-gray-300'"
              >
                <div class="flex justify-between items-center mb-4">
                  <h3 class="font-semibold text-gray-800">Room Type {{ index + 1 }}</h3>
                  <button
                    v-if="roomTypes.length > 1"
                    type="button"
                    @click="removeRoomType(index)"
                    class="text-red-500 text-sm font-medium hover:text-red-700"
                  >
                    Remove
                  </button>
                </div>

                <div class="grid grid-cols-2 gap-4">
                  <!-- Room Type Name (Dropdown) -->
                  <div class="col-span-2">
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Name</label>
                    <select
                      v-model="roomType.name"
                      :class="getInputClass(roomTypeFieldErrors[index]?.name)"
                      required
                    >
                      <option value="">Select Room Type</option>
                      <option
                        v-for="roomTypeName in getRoomTypeNames()"
                        :key="roomTypeName"
                        :value="roomTypeName"
                      >
                        {{ roomTypeName }}
                      </option>
                    </select>
                    <p v-if="roomTypeFieldErrors[index]?.name" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].name }}
                    </p>
                  </div>

                  <!-- Facility -->
                  <div class="col-span-2">
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Facility</label>
                    <input
                      v-model="roomType.facility"
                      type="text"
                      placeholder="e.g., AC, WiFi, TV, Minibar"
                      :class="getInputClass(roomTypeFieldErrors[index]?.facility)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.facility" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].facility }}
                    </p>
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

                  <!-- Floor -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Floor</label>
                    <input
                      v-model.number="roomType.floor"
                      type="number"
                      min="1"
                      placeholder="0"
                      :class="getInputClass(roomTypeFieldErrors[index]?.floor)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.floor" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].floor }}
                    </p>
                  </div>

                  <!-- Unit (Number of Rooms) -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Unit</label>
                    <input
                      v-model.number="roomType.quantityRooms"
                      type="number"
                      min="1"
                      placeholder="0"
                      :class="getInputClass(roomTypeFieldErrors[index]?.quantityRooms)"
                      required
                    />
                    <p v-if="roomTypeFieldErrors[index]?.quantityRooms" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].quantityRooms }}
                    </p>
                  </div>

                  <!-- Description -->
                  <div class="col-span-2">
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Description</label>
                    <textarea
                      v-model="roomType.description"
                      placeholder="Enter room description"
                      rows="3"
                      :class="getInputClass(roomTypeFieldErrors[index]?.description)"
                      required
                    ></textarea>
                    <p v-if="roomTypeFieldErrors[index]?.description" class="text-red-500 text-xs mt-1">
                      {{ roomTypeFieldErrors[index].description }}
                    </p>
                  </div>
                </div>
              </div>

              <!-- Add Room Type Button -->
              <button
                type="button"
                @click="addRoomType"
                class="px-4 py-2 bg-yellow-400 text-gray-800 rounded-lg hover:bg-yellow-500 font-medium"
              >
                + Add Type
              </button>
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
                {{ submitting ? 'Saving...' : 'Save' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { propertyService } from '../../services/property.service'
import type { CreateRoomTypeRequest } from '@/interfaces/property.interface'

const router = useRouter()
const route = useRoute()
const propertyId = String(route.params.id)

interface FieldErrors {
  [key: string]: string | undefined
}

interface RoomTypeFieldErrors {
  [index: number]: FieldErrors | undefined
}

const submitting = ref(false)
const generalError = ref('')
const successMessage = ref('')
const roomTypeFieldErrors = ref<RoomTypeFieldErrors>({})

const roomTypes = ref<CreateRoomTypeRequest[]>([
  {
    name: '',
    facility: '',
    capacity: 0,
    price: 0,
    floor: 0,
    quantityRooms: 0,
    description: ''
  }
])

const roomTypeMapping: Record<string, string[]> = {
  HOT: ['Single Room', 'Double Room', 'Deluxe Room', 'Superior Room', 'Suite', 'Family Room'],
  VIL: ['Luxury', 'Beachfront', 'Mountside', 'Eco-friendly', 'Romantic'],
  APT: ['Studio', '1BR', '2BR', '3BR', 'Penthouse']
}

function getInputClass(error: string | undefined): string {
  const baseClass = 'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2'
  if (error) {
    return `${baseClass} border-red-500 focus:ring-red-500`
  }
  return `${baseClass} border-gray-300 focus:ring-blue-500`
}

function getPropertyTypePrefix(): string {
  // Extract first 3 characters from property ID (e.g., HOT-0000-001 -> HOT)
  const prefix = propertyId.substring(0, 3).toUpperCase()
  return prefix
}

function getRoomTypeNames(): string[] {
  const prefix = getPropertyTypePrefix()
  return roomTypeMapping[prefix] || []
}

function parseBackendErrors(message: string): void {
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
    }
  }

  if (Object.keys(roomTypeFieldErrors.value).length === 0) {
    generalError.value = message
  }
}

function validateForm(): boolean {
  roomTypeFieldErrors.value = {}
  generalError.value = ''

  if (roomTypes.value.length === 0) {
    generalError.value = 'At least 1 room type is required'
    return false
  }

  const floorRoomTypeCombinations = new Set<string>()

  for (let i = 0; i < roomTypes.value.length; i++) {
    const rt = roomTypes.value[i]

    if (!rt) continue

    if (!rt.name.trim()) {
      generalError.value = `Room type ${i + 1}: Name is required`
      return false
    }
    if (!rt.facility.trim()) {
      generalError.value = `Room type ${i + 1}: Facility is required`
      return false
    }
    if (!rt.capacity || rt.capacity < 1) {
      generalError.value = `Room type ${i + 1}: Capacity must be at least 1`
      return false
    }
    if (rt.price === null || rt.price === undefined || rt.price < 0) {
      generalError.value = `Room type ${i + 1}: Price is required`
      return false
    }
    if (!rt.floor || rt.floor < 1) {
      generalError.value = `Room type ${i + 1}: Floor must be at least 1`
      return false
    }
    if (!rt.quantityRooms || rt.quantityRooms < 1) {
      generalError.value = `Room type ${i + 1}: Unit must be at least 1`
      return false
    }
    if (!rt.description.trim()) {
      generalError.value = `Room type ${i + 1}: Description is required`
      return false
    }

    const combination = `${rt.name}-${rt.floor}`
    
    // Check for duplicate in new room types
    if (floorRoomTypeCombinations.has(combination)) {
      generalError.value = `Duplicate room type '${rt.name}' on floor ${rt.floor} is not allowed`
      return false
    }

    floorRoomTypeCombinations.add(combination)
  }

  return true
}

function addRoomType() {
  roomTypes.value.push({
    name: '',
    facility: '',
    capacity: 0,
    price: 0,
    floor: 0,
    quantityRooms: 0,
    description: ''
  })
}

function removeRoomType(index: number) {
  if (roomTypes.value.length > 1) {
    roomTypes.value.splice(index, 1)
    delete roomTypeFieldErrors.value[index]
  }
}

async function onSubmit() {
  if (!validateForm()) {
    return
  }

  submitting.value = true
  generalError.value = ''
  successMessage.value = ''

  try {
    const message = await propertyService.addRoomTypes(propertyId, roomTypes.value)
    successMessage.value = message || 'Room types added successfully!'

    console.log('✅ Success! Redirecting to property detail...')
    setTimeout(() => {
      router.push(`/property/${propertyId}`)
    }, 1500)
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || 'Failed to add room types. Please try again.'
    console.error('❌ Error:', errorMessage)
    parseBackendErrors(errorMessage)
  } finally {
    submitting.value = false
  }
}

function goBack() {
  router.back()
}
</script>

<style scoped>
/* Tailwind CSS handles all styling */
</style>