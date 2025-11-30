<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { propertyService } from '../../services/property.service'
import { locationService } from '../../services/location.service'
import { userService, type AccommodationOwner } from '../../services/user.service'
import { isAdmin, getCurrentUser } from '@/lib/rbac'

const router = useRouter()
const currentUser = getCurrentUser()
const isSuperAdmin = isAdmin()

interface Province {
  code: string | number
  name: string
}

interface RoomType {
  name: string
  facility: string
  capacity: number
  price: number
  floor: number
  quantityRooms: number
  description: string
}

interface Form {
  propertyName: string
  accommodationType: string
  provinceCode: string
  address: string
  description: string
  ownerId: string
  ownerName: string
  roomTypes: RoomType[]
}

interface FieldErrors {
  [key: string]: string | undefined
}

interface RoomTypeFieldErrors {
  [index: number]: FieldErrors | undefined
}

const form = ref<Form>({
  propertyName: '',
  accommodationType: '',
  provinceCode: '',
  address: '',
  description: '',
  ownerId: '',
  ownerName: '',
  roomTypes: [
    {
      name: '',
      facility: '',
      capacity: 0,
      price: 0,
      floor: 0,
      quantityRooms: 0,
      description: ''
    }
  ]
})

const provinces = ref<Province[]>([])
const accommodationOwners = ref<AccommodationOwner[]>([])
const loadingProvinces = ref(false)
const loadingOwners = ref(false)
const submitting = ref(false)
const generalError = ref('')
const successMessage = ref('')
const fieldErrors = ref<FieldErrors>({})
const roomTypeErrors = ref<{[key: number]: string[]}>({})
const roomTypeFieldErrors = ref<RoomTypeFieldErrors>({})

const roomTypeMapping: Record<string, string[]> = {
  '1': ['Single Room', 'Double Room', 'Deluxe Room', 'Superior Room', 'Suite', 'Family Room'],
  '2': ['Luxury', 'Beachfront', 'Mountside', 'Eco-friendly', 'Romantic'],
  '3': ['Studio', '1BR', '2BR', '3BR', 'Penthouse']
}

function getInputClass(error: string | undefined): string {
  const baseClass = 'w-full px-3 py-2 border rounded-lg focus:outline-none focus:ring-2'
  if (error) {
    return `${baseClass} border-red-500 focus:ring-red-500`
  }
  return `${baseClass} border-gray-300 focus:ring-blue-500`
}

function parseBackendErrors(message: string): void {
  fieldErrors.value = {}
  roomTypeErrors.value = {}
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

      if (!roomTypeErrors.value[index]) {
        roomTypeErrors.value[index] = []
      }
      roomTypeErrors.value[index].push(`${fieldName}: ${errorMsg}`)
    } else {
      fieldErrors.value[fieldPath] = errorMsg
    }
  }

  if (Object.keys(fieldErrors.value).length === 0 && Object.keys(roomTypeErrors.value).length === 0) {
    generalError.value = message
  }
}

function getRoomTypeNames(accommodationType: string): string[] {
  return roomTypeMapping[accommodationType] || []
}

function onAccommodationTypeChange() {
  form.value.roomTypes.forEach(rt => {
    rt.name = ''
  })
}

function addRoomType() {
  form.value.roomTypes.push({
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
  if (form.value.roomTypes.length > 1) {
    form.value.roomTypes.splice(index, 1)
    delete roomTypeErrors.value[index]
    delete roomTypeFieldErrors.value[index]
  }
}

function validateForm(): boolean {
  fieldErrors.value = {}
  generalError.value = ''

  if (!form.value.propertyName.trim()) {
    fieldErrors.value.propertyName = 'Property name is required'
    return false
  }
  if (!form.value.accommodationType) {
    fieldErrors.value.accommodationType = 'Accommodation type is required'
    return false
  }
  if (!form.value.provinceCode) {
    fieldErrors.value.provinceCode = 'Province is required'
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
  if (!form.value.ownerId.trim()) {
    fieldErrors.value.ownerId = 'Owner ID is required'
    return false
  }
  if (!form.value.ownerName.trim()) {
    fieldErrors.value.ownerName = 'Owner name is required'
    return false
  }

  if (form.value.roomTypes.length === 0) {
    generalError.value = 'At least 1 room type is required'
    return false
  }

  const floorRoomTypeCombinations = new Set<string>()
  for (let i = 0; i < form.value.roomTypes.length; i++) {
    const rt = form.value.roomTypes[i]

    if (!rt) continue

    if (!rt.name) {
      generalError.value = `Room type ${i + 1}: Room type name is required`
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
    if (!rt.price || rt.price < 0) {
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
    if (floorRoomTypeCombinations.has(combination)) {
      generalError.value = `Duplicate room type '${rt.name}' on floor ${rt.floor} is not allowed`
      return false
    }
    floorRoomTypeCombinations.add(combination)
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
    const payload = {
      propertyName: form.value.propertyName,
      type: parseInt(form.value.accommodationType),
      address: form.value.address,
      province: parseInt(form.value.provinceCode),
      description: form.value.description,
      ownerName: form.value.ownerName,
      ownerID: form.value.ownerId,
      roomTypes: form.value.roomTypes.map(rt => ({
        name: rt.name,
        price: rt.price,
        description: rt.description,
        capacity: rt.capacity,
        facility: rt.facility,
        floor: rt.floor,
        quantityRooms: rt.quantityRooms
      }))
    }

    console.log('📤 Sending property creation payload:', JSON.stringify(payload, null, 2))
    const result = await propertyService.createProperty(payload)
    console.log('✅ Property creation result:', result)
    successMessage.value = `Property '${form.value.propertyName}' has been created successfully!`

    setTimeout(() => {
      router.push('/property')
    }, 1500)
  } catch (error: any) {
    const errorMessage = error?.response?.data?.message || 'Failed to create property. Please try again.'
    parseBackendErrors(errorMessage)
  } finally {
    submitting.value = false
  }
}

function onOwnerChange() {
  // Auto-fill owner name when owner is selected
  const selectedOwner = accommodationOwners.value.find(o => o.id === form.value.ownerId)
  if (selectedOwner) {
    form.value.ownerName = selectedOwner.name
    console.log('✅ Owner selected:', selectedOwner)
  }
}

function goBack() {
  router.back()
}

async function loadProvinces() {
  loadingProvinces.value = true
  try {
    console.log('📍 Starting to load provinces...')
    const data = await locationService.getProvinces()

    if (data && data.length > 0) {
      provinces.value = data
      console.log('✅ Provinces loaded successfully in component')
    } else {
      throw new Error('No provinces returned from service')
    }
  } catch (error) {
    console.error('❌ Failed to load provinces:', error)
    generalError.value = 'Failed to load provinces. Please refresh the page.'
  } finally {
    loadingProvinces.value = false
  }
}

async function loadAccommodationOwners() {
  if (!isSuperAdmin) return // Only load for superadmin
  
  loadingOwners.value = true
  try {
    console.log('👥 Starting to load accommodation owners...')
    const data = await userService.getAccommodationOwners()

    if (data && data.length > 0) {
      accommodationOwners.value = data
      console.log('✅ Accommodation owners loaded successfully:', data.length)
    } else {
      console.warn('⚠️ No accommodation owners found')
    }
  } catch (error) {
    console.error('❌ Failed to load accommodation owners:', error)
    generalError.value = 'Failed to load accommodation owners. Please refresh the page.'
  } finally {
    loadingOwners.value = false
  }
}

onMounted(() => {
  console.log('🔍 CreateProperty mounted - checking user:', { currentUser, isSuperAdmin })
  
  loadProvinces()
  
  if (isSuperAdmin) {
    // Load accommodation owners for dropdown
    loadAccommodationOwners()
    console.log('🔑 Superadmin detected - loading accommodation owners for selection')
  } else if (currentUser) {
    // Auto-fill owner info for accommodation owner
    form.value.ownerId = currentUser.id
    form.value.ownerName = currentUser.name || currentUser.username || ''
    console.log('✅ Auto-filled owner info:', { 
      id: form.value.ownerId, 
      name: form.value.ownerName,
      user: currentUser 
    })
  } else {
    console.warn('⚠️ No current user found! User might not be logged in.')
  }
})
</script>

<template>
  <div class="w-full min-h-screen bg-blue-50">
    <div class="pt-8 px-8 pb-12">
      <div class="max-w-2xl mx-auto">
        <!-- Header -->
        <div class="mb-8">
          <h1 class="text-2xl font-bold text-gray-800">Add New Property</h1>
          <div v-if="currentUser" class="mt-2 p-3 bg-blue-50 rounded text-sm">
            <p class="text-blue-800">
              <strong>Logged in as:</strong> {{ currentUser.name }} ({{ currentUser.roleName }})
            </p>
            <p v-if="!isSuperAdmin" class="text-green-600 mt-1">
              ✓ Owner fields will be auto-filled with your information
            </p>
            <p v-else class="text-purple-600 mt-1">
              🔑 As Superadmin, you can select any owner
            </p>
          </div>
        </div>

        <!-- Form Card -->
        <div class="bg-white rounded-lg shadow-md p-8">
          <form @submit.prevent="onSubmit">
            <!-- Property Information Section -->
            <div class="grid grid-cols-2 gap-6 mb-8">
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

              <!-- Accommodation Type -->
              <div>
                <label class="text-sm font-medium text-blue-600 mb-2 block">Type</label>
                <select
                  v-model="form.accommodationType"
                  :class="getInputClass(fieldErrors.accommodationType)"
                  @change="onAccommodationTypeChange"
                  required
                >
                  <option value="">Select Type</option>
                  <option value="1">Hotel</option>
                  <option value="2">Villa</option>
                  <option value="3">Apartment</option>
                </select>
                <p v-if="fieldErrors.accommodationType" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.accommodationType }}
                </p>
              </div>

              <!-- Province -->
              <div class="col-span-2">
                <label class="text-sm font-medium text-blue-600 mb-2 block">Province</label>
                <select
                  v-model="form.provinceCode"
                  :class="getInputClass(fieldErrors.provinceCode)"
                  :disabled="loadingProvinces || provinces.length === 0"
                  required
                >
                  <option value="">
                    {{ loadingProvinces ? '⏳ Loading provinces...' : provinces.length === 0 ? '❌ No provinces available' : 'Select Province' }}
                  </option>
                  <option v-for="prov in provinces" :key="prov.code" :value="prov.code">
                    {{ prov.name }}
                  </option>
                </select>
                <p v-if="fieldErrors.provinceCode" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.provinceCode }}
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

              <!-- Owner Selection - Dropdown for Superadmin, Auto-filled for Accommodation Owner -->
              <div class="col-span-2">
                <label class="text-sm font-medium text-blue-600 mb-2 block">
                  Property Owner
                  <span v-if="!isSuperAdmin" class="text-xs text-green-600 font-semibold ml-2">✓ Auto-filled</span>
                  <span v-else class="text-xs text-purple-600 font-semibold ml-2">Select from list</span>
                </label>
                
                <!-- Dropdown for Superadmin -->
                <select
                  v-if="isSuperAdmin"
                  v-model="form.ownerId"
                  :class="getInputClass(fieldErrors.ownerId)"
                  :disabled="loadingOwners || accommodationOwners.length === 0"
                  @change="onOwnerChange"
                  required
                >
                  <option value="">
                    {{ loadingOwners ? '⏳ Loading owners...' : accommodationOwners.length === 0 ? '❌ No owners available' : 'Select Property Owner' }}
                  </option>
                  <option v-for="owner in accommodationOwners" :key="owner.id" :value="owner.id">
                    {{ owner.name }} ({{ owner.email }})
                  </option>
                </select>
                
                <!-- Read-only for Accommodation Owner -->
                <input
                  v-else
                  v-model="form.ownerName"
                  type="text"
                  :class="'w-full px-3 py-2 border rounded-lg bg-gray-100 text-gray-700 cursor-not-allowed'"
                  disabled
                  required
                />
                
                <p v-if="fieldErrors.ownerId" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.ownerId }}
                </p>
                <p v-if="fieldErrors.ownerName" class="text-red-500 text-xs mt-1">
                  {{ fieldErrors.ownerName }}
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
                class="mb-6 p-6 bg-blue-50 rounded-lg border"
                :class="roomTypeErrors[index] ? 'border-red-400' : 'border-gray-300'"
              >
                <div class="flex justify-between items-center mb-4">
                  <h3 class="font-semibold text-gray-800">Room Type {{ index + 1 }}</h3>
                  <button
                    v-if="form.roomTypes.length > 1"
                    type="button"
                    @click="removeRoomType(index)"
                    class="text-red-500 text-sm font-medium hover:text-red-700"
                  >
                    Remove
                  </button>
                </div>

                <!-- Room Type Errors Alert -->
                <div
                  v-if="roomTypeErrors[index] && roomTypeErrors[index].length > 0"
                  class="mb-4 p-3 bg-red-100 border border-red-400 rounded"
                >
                  <p class="text-red-700 text-sm font-medium mb-2">Errors:</p>
                  <ul class="text-red-600 text-xs list-disc list-inside">
                    <li v-for="(err, errIdx) in roomTypeErrors[index]" :key="errIdx">
                      {{ err }}
                    </li>
                  </ul>
                </div>

                <div class="grid grid-cols-2 gap-4">
                  <!-- Room Type Name -->
                  <div>
                    <label class="text-sm font-medium text-gray-700 mb-2 block">Name</label>
                    <select
                      v-model="roomType.name"
                      :class="getInputClass(roomTypeFieldErrors[index]?.name)"
                      :disabled="!form.accommodationType"
                      required
                    >
                      <option value="">{{ form.accommodationType ? 'Select Room Type' : 'Select type first' }}</option>
                      <option
                        v-for="roomName in getRoomTypeNames(form.accommodationType)"
                        :key="roomName"
                        :value="roomName"
                      >
                        {{ roomName }}
                      </option>
                    </select>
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
                      rows="2"
                      :class="getInputClass(roomTypeFieldErrors[index]?.description)"
                      required
                    ></textarea>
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
                type="button"
                @click="addRoomType"
                class="px-6 py-2 bg-yellow-400 text-gray-800 rounded-lg hover:bg-yellow-500 font-medium"
              >
                + Add Type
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

<style scoped>
/* Tailwind CSS handles all styling */
</style>