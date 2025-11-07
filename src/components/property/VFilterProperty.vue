<template>
  <div class="card mb-4">
    <div class="card-body">
      <div class="row g-3 align-items-end">
        <!-- Add Property Button -->
        <div class="col-auto">
          <router-link to="/property/create" class="btn btn-primary">
            <i class="bi bi-plus"></i> Add Property
          </router-link>
        </div>

        <!-- Type Filter -->
        <div class="col-md-2">
          <label class="form-label">Type</label>
          <select v-model.number="localFilters.type" class="form-select">
            <option :value="null">All Types</option>
            <option :value="1">Hotel</option>
            <option :value="2">Villa</option>
            <option :value="3">Apartment</option>
          </select>
        </div>

        <!-- Status Filter -->
        <div class="col-md-2">
          <label class="form-label">Status</label>
          <select v-model.number="localFilters.status" class="form-select">
            <option :value="null">All Status</option>
            <option :value="1">Active</option>
            <option :value="0">Non-Active</option>
          </select>
        </div>

        <!-- Search Input -->
        <div class="col-md-3">
          <input 
            v-model="localFilters.name" 
            type="text" 
            class="form-control" 
            placeholder="Search properties..."
            @keyup.enter="handleSearch"
          />
        </div>

        <!-- Search Button -->
        <div class="col-auto">
          <button @click="handleSearch" class="btn btn-outline-secondary">
            <i class="bi bi-search"></i> Search
          </button>
        </div>

        <!-- Clear Filters Button -->
        <div class="col-auto">
          <button @click="handleClearFilters" class="btn btn-outline-secondary">
            <i class="bi bi-x-circle"></i> Clear
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue'
import { usePropertyStore } from '@/stores/property/property.store'
import type { PropertyFilter } from '@/interfaces/property.interface'

const propertyStore = usePropertyStore()

const localFilters = ref<PropertyFilter>({
  name: propertyStore.filters.name || '',
  type: propertyStore.filters.type || null,
  status: propertyStore.filters.status || null
})

const emit = defineEmits<{
  filter: [filters: PropertyFilter]
}>()

const handleSearch = () => {
  emit('filter', localFilters.value)
}

const handleClearFilters = () => {
  localFilters.value = {
    name: '',
    type: null,
    status: null
  }
  propertyStore.clearFilters()
  emit('filter', localFilters.value)
}

watch(() => propertyStore.filters, (newFilters) => {
  localFilters.value = { ...newFilters }
})
</script>

<style scoped>
.card {
  box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
  border: none;
}
</style>