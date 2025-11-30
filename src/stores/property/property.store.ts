import type { Property, PropertyFilter, PropertyRequest, UpdatePropertyRequest } from '@/interfaces/property.interface'
import { defineStore } from 'pinia'
import axios from 'axios'
import { toast } from 'vue-sonner'
import type { CommonResponseInterface } from '@/interfaces/common.interface'
import { getAuthToken } from '@/lib/auth'

const basePropertyUrl = import.meta.env.VITE_API_URL + '/property'

console.log('🚀 Property Store initialized - basePropertyUrl:', basePropertyUrl)

export const usePropertyStore = defineStore('property', {
  state: () => ({
    properties: [] as Property[],
    currentProperty: null as Property | null,
    loading: false,
    error: null as null | string,
    filters: {
      name: '',
      type: null,
      status: null
    } as PropertyFilter
  }),

  getters: {
    filteredProperties: (state) => state.properties,
    totalProperties: (state) => state.properties.length,
    activeProperties: (state) => state.properties.filter(p => p.activeStatus === 1).length,
    nonActiveProperties: (state) => state.properties.filter(p => p.activeStatus === 0).length,
    totalRooms: (state) => state.properties.reduce((sum, p) => sum + p.totalRoom, 0),
  },

  actions: {
    async fetchAllProperties() {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Fetching all properties from:', basePropertyUrl)
        const response = await axios.get<CommonResponseInterface<Property[]>>(basePropertyUrl,
          { headers: {
            Authorization: `Bearer ${token}`
          }}
        )
        console.log('✅ API Response:', response.data)

        this.properties = response.data.data

        if (this.properties.length === 0) {
          toast.warning('Data properti kosong')
        } else {
          toast.success(`${this.properties.length} properti berhasil dimuat`)
        }

        return this.properties
      } catch (error: any) {
        console.error('❌ Error fetching properties:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat properti: ${this.error}`)
        this.properties = []
      } finally {
        this.loading = false
      }
    },

    async fetchPropertiesByFilter(filters: PropertyFilter) {
      this.loading = true
      this.error = null

      try {
        let url = basePropertyUrl
        const params = new URLSearchParams()
        const token = getAuthToken();

        if (filters.name) params.append('name', filters.name)
        if (filters.type !== null && filters.type !== undefined) params.append('type', filters.type.toString())
        if (filters.status !== null && filters.status !== undefined) params.append('status', filters.status.toString())

        if (params.toString()) {
          url += `?${params.toString()}`
        }

        console.log('📡 Fetching properties with filters from:', url)
        const response = await axios.get<CommonResponseInterface<Property[]>>(url, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        })
        console.log('✅ API Response:', response.data)

        this.properties = response.data.data

        if (this.properties.length === 0) {
          toast.warning('Data properti dengan filter tersebut tidak ditemukan')
        } else {
          toast.success(`${this.properties.length} properti berhasil dimuat`)
        }

        return this.properties
      } catch (error: any) {
        console.error('❌ Error fetching properties with filter:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat properti: ${this.error}`)
        this.properties = []
      } finally {
        this.loading = false
      }
    },

    async getPropertyById(propertyId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Fetching property by ID:', propertyId)
        const response = await axios.get<CommonResponseInterface<Property>>(`${basePropertyUrl}/${propertyId}`, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        })
        console.log('✅ Property by ID response:', response.data)

        this.currentProperty = response.data.data
        return response.data.data
      } catch (error: any) {
        console.error('❌ Error fetching property by ID:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat properti: ${this.error}`)
        this.currentProperty = null
        return null
      } finally {
        this.loading = false
      }
    },

    async createProperty(propertyData: PropertyRequest) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Creating property:', propertyData)
        const response = await axios.post<CommonResponseInterface<Property>>(
          `${basePropertyUrl}/create`,
          propertyData,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Create property response:', response.data)

        if (response.status === 201) {
          this.properties.push(response.data.data)
          toast.success('Properti berhasil dibuat')
          return response.data.data
        } else if (response.status === 400) {
          toast.warning('Gagal membuat properti: Data tidak valid atau ada kesalahan pada permintaan.')
        }
      } catch (error: any) {
        console.error('❌ Error creating property:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat membuat properti: ${this.error}`)
      } finally {
        this.loading = false
      }
    },

    async updateProperty(propertyData: UpdatePropertyRequest) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Updating property:', propertyData)
        const response = await axios.put<CommonResponseInterface<Property>>(
          `${basePropertyUrl}/update`,
          propertyData,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Update property response:', response.data)

        if (response.status === 200) {
          const index = this.properties.findIndex(p => p.propertyID === propertyData.propertyID)
          if (index !== -1) {
            this.properties[index] = response.data.data
          }
          this.currentProperty = response.data.data
          toast.success('Properti berhasil diperbarui')
          return response.data.data
        } else if (response.status === 400) {
          toast.warning('Gagal memperbarui properti: Data tidak valid atau ada kesalahan pada permintaan.')
        } else if (response.status === 404) {
          toast.warning('Properti tidak ditemukan: Data properti yang akan diperbarui tidak ditemukan.')
        }
        return null
      } catch (error: any) {
        console.error('❌ Error updating property:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memperbarui properti: ${this.error}`)
        return null
      } finally {
        this.loading = false
      }
    },

    async deleteProperty(propertyId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Deleting property:', propertyId)
        const response = await axios.delete<CommonResponseInterface<void>>(
          `${basePropertyUrl}/delete`,
          {
            data: { id: propertyId },
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Delete property response:', response.data)

        if (response.status === 200) {
          this.properties = this.properties.filter(p => p.propertyID !== propertyId)
          await this.fetchAllProperties()
          toast.success('Properti berhasil dihapus')
          return true
        } else if (response.status === 404) {
          toast.warning('Properti tidak ditemukan: Data properti yang akan dihapus tidak ditemukan.')
        }
      } catch (error: any) {
        console.error('❌ Error deleting property:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat menghapus properti: ${this.error}`)
        return false
      } finally {
        this.loading = false
      }
    },

    clearFilters() {
      this.filters = {
        name: '',
        type: null,
        status: null
      }
    },

    setFilters(newFilters: PropertyFilter) {
      this.filters = { ...newFilters }
    },

    clearError() {
      this.error = null
    },

    clearCurrentProperty() {
      this.currentProperty = null
    }
  }
})