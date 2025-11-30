<script setup lang="ts">
import { ref, onMounted, onActivated } from 'vue'
import { RouterLink } from 'vue-router'
import VButton from '../../components/common/VButton.vue'
import { usePropertyStore } from '@/stores/property/property.store'
import type { PropertyFilter } from '../../interfaces/property.interface'
import { isAdmin, isAccommodationOwner } from '@/lib/rbac'

const propertyStore = usePropertyStore()

// Debug localStorage
console.log('📦 localStorage content:', {
  token: localStorage.getItem('token') ? '✅ exists' : '❌ missing',
  user: localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : '❌ missing'
})

const canCreateProperty = isAdmin() || isAccommodationOwner()

console.log('🏠 PropertyView - canCreateProperty:', {
  isAdmin: isAdmin(),
  isAccommodationOwner: isAccommodationOwner(),
  canCreateProperty
})

const searchQuery = ref(propertyStore.filters.name || '')
const selectedType = ref<number | null>(propertyStore.filters.type || null)
const selectedStatus = ref<number | null>(propertyStore.filters.status !== undefined ? propertyStore.filters.status : null)

const typeOptions = [
  { value: 1, label: 'Hotel' },
  { value: 2, label: 'Villa' },
  { value: 3, label: 'Apartment' }
]

const statusOptions = [
  { value: 1, label: 'Active' },
  { value: 0, label: 'Non-Active' }
]

const getTypeName = (type: number) => {
  const typeMap: Record<number, string> = {
    1: 'Hotel',
    2: 'Villa',
    3: 'Apartment'
  }
  return typeMap[type] || 'Unknown'
}

const getStatusColor = (status: number) => {
  return status === 1 ? 'text-green-600' : 'text-red-600'
}

const getStatusLabel = (status: number) => {
  return status === 1 ? 'Active' : 'Non-Active'
}

const loadProperties = async () => {
  const hasFilters = propertyStore.filters.name || 
                     propertyStore.filters.type !== null || 
                     propertyStore.filters.status !== null

  if (hasFilters) {
    await propertyStore.fetchPropertiesByFilter(propertyStore.filters)
  } else {
    await propertyStore.fetchAllProperties()
  }
}

const fetchProperties = async () => {
  const filters: PropertyFilter = {
    name: searchQuery.value || '',
    type: selectedType.value,
    status: selectedStatus.value
  }

  propertyStore.setFilters(filters)

  if (filters.name || filters.type !== null || filters.status !== null) {
    await propertyStore.fetchPropertiesByFilter(filters)
  } else {
    await propertyStore.fetchAllProperties()
  }
}

const resetFilters = () => {
  searchQuery.value = ''
  selectedType.value = null
  selectedStatus.value = null
  propertyStore.clearFilters()
  propertyStore.fetchAllProperties()
}

onMounted(() => {
  loadProperties()
})

onActivated(() => {
  loadProperties()
})
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <!-- Main Content -->
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-7xl mx-auto h-full flex flex-col">
        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
          <h1 class="text-3xl font-bold text-gray-800">Property List</h1>
          <RouterLink v-if="canCreateProperty" to="/property/create">
            <button class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors font-semibold">
              Add Property
            </button>
          </RouterLink>
        </div>

        <!-- Filters -->
        <div class="bg-white rounded-lg shadow-md p-6 mb-6">
          <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
            <!-- Search -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Search Property</label>
              <input
                v-model="searchQuery"
                type="text"
                placeholder="Search properties..."
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
            </div>

            <!-- Type Filter -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Type</label>
              <select
                v-model.number="selectedType"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option :value="null">All Types</option>
                <option v-for="type in typeOptions" :key="type.value" :value="type.value">
                  {{ type.label }}
                </option>
              </select>
            </div>

            <!-- Status Filter -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Status</label>
              <select
                v-model.number="selectedStatus"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option :value="null">All Status</option>
                <option v-for="status in statusOptions" :key="status.value" :value="status.value">
                  {{ status.label }}
                </option>
              </select>
            </div>

            <!-- Action Buttons -->
            <div class="flex items-end gap-2">
              <button
                @click="fetchProperties"
                class="flex-1 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors font-semibold"
              >
                Search
              </button>
              <button
                @click="resetFilters"
                class="flex-1 bg-gray-400 text-white px-4 py-2 rounded-lg hover:bg-gray-500 transition-colors font-semibold"
              >
                Reset
              </button>
            </div>
          </div>
        </div>

        <!-- Table -->
        <div class="bg-white rounded-lg shadow-md overflow-hidden">
          <div v-if="propertyStore.loading" class="p-8 text-center text-gray-500">
            Loading properties...
          </div>

          <div v-else-if="propertyStore.properties.length === 0" class="p-8 text-center text-gray-500">
            No properties found
          </div>

          <table v-else class="w-full">
            <thead class="bg-blue-100 border-b border-blue-300">
              <tr>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">ID</th>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">Name</th>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">Type</th>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">Status</th>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">Total Rooms</th>
                <th class="px-6 py-3 text-center text-sm font-semibold text-gray-700">Action</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="property in propertyStore.properties" :key="property.propertyID" class="border-b border-gray-200 hover:bg-gray-50">
                <td class="px-6 py-4 text-center text-sm text-gray-700">{{ property.propertyID }}</td>
                <td class="px-6 py-4 text-center text-sm text-gray-700 font-medium">{{ property.propertyName }}</td>
                <td class="px-6 py-4 text-center text-sm text-gray-700">{{ getTypeName(property.type) }}</td>
                <td class="px-6 py-4 text-center text-sm font-semibold" :class="getStatusColor(property.activeStatus)">
                  {{ getStatusLabel(property.activeStatus) }}
                </td>
                <td class="px-6 py-4 text-center text-sm text-gray-700">{{ property.totalRoom }}</td>
                <td class="px-6 py-4 text-center">
                  <RouterLink :to="`/property/${property.propertyID}`">
                    <button class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors text-sm font-semibold">
                      Detail
                    </button>
                  </RouterLink>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>