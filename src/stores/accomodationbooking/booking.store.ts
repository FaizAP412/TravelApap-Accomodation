import type { AccommodationBooking, BookingFilter, CommonResponseInterface } from '../../interfaces/booking.interface'
import { defineStore } from 'pinia'
import axios from 'axios'
import { toast } from 'vue-sonner'
import { getAuthToken } from '@/lib/auth'

const baseBookingUrl = import.meta.env.VITE_API_URL + '/bookings'

console.log('🚀 Booking Store initialized - baseBookingUrl:', baseBookingUrl)

export const useBookingStore = defineStore('booking', {
  state: () => ({
    bookings: [] as AccommodationBooking[],
    currentBooking: null as AccommodationBooking | null,
    loading: false,
    error: null as null | string,
    filters: {
      status: null,
      search: ''
    } as BookingFilter
  }),

  getters: {
    filteredBookings: (state) => state.bookings,
    totalBookings: (state) => state.bookings.length,
    waitingPaymentBookings: (state) => state.bookings.filter(b => b.status === 0).length,
    confirmationBookings: (state) => state.bookings.filter(b => b.status === 1).length,
    cancelledBookings: (state) => state.bookings.filter(b => b.status === 2).length,
    refundRequestBookings: (state) => state.bookings.filter(b => b.status === 3).length,
    doneBookings: (state) => state.bookings.filter(b => b.status === 4).length,
  },

  actions: {
    async fetchAllBookings() {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Fetching all bookings from:', baseBookingUrl)
        const response = await axios.get<CommonResponseInterface<AccommodationBooking[]>>(baseBookingUrl, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        })
        console.log('✅ API Response:', response.data)

        this.bookings = response.data.data

        if (this.bookings.length === 0) {
          toast.warning('Data pemesanan kosong')
        } else {
          toast.success(`${this.bookings.length} pemesanan berhasil dimuat`)
        }

        return this.bookings
      } catch (error: any) {
        console.error('❌ Error fetching bookings:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat pemesanan: ${this.error}`)
        this.bookings = []
      } finally {
        this.loading = false
      }
    },

    async fetchBookingsByFilter(filters: BookingFilter) {
      this.loading = true
      this.error = null

      try {
        let url = baseBookingUrl
        const params = new URLSearchParams()
        const token = getAuthToken();

        if (filters.status !== null && filters.status !== undefined) params.append('status', filters.status.toString())
        if (filters.search && filters.search.trim()) params.append('search', filters.search.trim())

        if (params.toString()) {
          url += `?${params.toString()}`
        }

        console.log('📡 Fetching bookings with filters from:', url)
        const response = await axios.get<CommonResponseInterface<AccommodationBooking[]>>(url, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        })
        console.log('✅ API Response:', response.data)

        this.bookings = response.data.data

        if (this.bookings.length === 0) {
          toast.warning('Data pemesanan dengan filter tersebut tidak ditemukan')
        } else {
          toast.success(`${this.bookings.length} pemesanan berhasil dimuat`)
        }

        return this.bookings
      } catch (error: any) {
        console.error('❌ Error fetching bookings with filter:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat pemesanan: ${this.error}`)
        this.bookings = []
      } finally {
        this.loading = false
      }
    },

    async getBookingById(bookingId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Fetching booking by ID:', bookingId)
        const response = await axios.get<CommonResponseInterface<AccommodationBooking>>(`${baseBookingUrl}/${bookingId}`, {
          headers: {
            Authorization: `Bearer ${token}`
          }
        })
        console.log('✅ Booking by ID response:', response.data)

        this.currentBooking = response.data.data
        return response.data.data
      } catch (error: any) {
        console.error('❌ Error fetching booking by ID:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memuat pemesanan: ${this.error}`)
        this.currentBooking = null
        return null
      } finally {
        this.loading = false
      }
    },

    async createBooking(bookingData: any) {
      this.loading = true
      this.error = null

      try {
        console.log('📡 Creating booking:', bookingData)
        const response = await axios.post<CommonResponseInterface<AccommodationBooking>>(
          `${baseBookingUrl}/create`,
          bookingData
        )
        console.log('✅ Create booking response:', response.data)

        if (response.status === 201) {
          this.bookings.push(response.data.data)
          toast.success('Pemesanan berhasil dibuat')
          return response.data.data
        }
      } catch (error: any) {
        console.error('❌ Error creating booking:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat membuat pemesanan: ${this.error}`)
      } finally {
        this.loading = false
      }
    },

    async updateBooking(bookingData: any) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Updating booking:', bookingData)
        const response = await axios.put<CommonResponseInterface<AccommodationBooking>>(
          `${baseBookingUrl}/update`,
          bookingData,
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Update booking response:', response.data)

        if (response.status === 200) {
          const index = this.bookings.findIndex(b => b.bookingID === bookingData.bookingID)
          if (index !== -1) {
            this.bookings[index] = response.data.data
          }
          this.currentBooking = response.data.data
          toast.success('Pemesanan berhasil diperbarui')
          return response.data.data
        }
        return null
      } catch (error: any) {
        console.error('❌ Error updating booking:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat memperbarui pemesanan: ${this.error}`)
        return null
      } finally {
        this.loading = false
      }
    },

    async payBooking(bookingId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Confirming payment:', bookingId)
        const response = await axios.put<CommonResponseInterface<AccommodationBooking>>(
          `${baseBookingUrl}/status/pay`,
          { bookingID: bookingId },
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Payment confirmed response:', response.data)

        if (response.status === 200) {
          const index = this.bookings.findIndex(b => b.bookingID === bookingId)
          if (index !== -1) {
            this.bookings[index] = response.data.data
          }
          this.currentBooking = response.data.data
          toast.success('Pembayaran berhasil dikonfirmasi')
          return response.data.data
        }
        return null
      } catch (error: any) {
        console.error('❌ Error confirming payment:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat mengkonfirmasi pembayaran: ${this.error}`)
        return null
      } finally {
        this.loading = false
      }
    },

    async cancelBooking(bookingId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Cancelling booking:', bookingId)
        const response = await axios.put<CommonResponseInterface<AccommodationBooking>>(
          `${baseBookingUrl}/status/cancel`,
          { bookingID: bookingId },
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Cancel booking response:', response.data)

        if (response.status === 200) {
          const index = this.bookings.findIndex(b => b.bookingID === bookingId)
          if (index !== -1) {
            this.bookings[index] = response.data.data
          }
          this.currentBooking = response.data.data
          toast.success('Pemesanan berhasil dibatalkan')
          return response.data.data
        }
        return null
      } catch (error: any) {
        console.error('❌ Error cancelling booking:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat membatalkan pemesanan: ${this.error}`)
        return null
      } finally {
        this.loading = false
      }
    },

    async refundBooking(bookingId: string) {
      this.loading = true
      this.error = null

      try {
        const token = getAuthToken();
        console.log('📡 Requesting refund:', bookingId)
        const response = await axios.post<CommonResponseInterface<AccommodationBooking>>(
          `${baseBookingUrl}/status/refund`,
          { bookingID: bookingId },
          {
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        )
        console.log('✅ Refund request response:', response.data)

        if (response.status === 200) {
          const index = this.bookings.findIndex(b => b.bookingID === bookingId)
          if (index !== -1) {
            this.bookings[index] = response.data.data
          }
          this.currentBooking = response.data.data
          toast.success('Permintaan refund berhasil dibuat')
          return response.data.data
        }
        return null
      } catch (error: any) {
        console.error('❌ Error requesting refund:', error)
        this.error = error.response?.data?.message || error.message || 'Unknown error'
        toast.error(`Error saat membuat permintaan refund: ${this.error}`)
        return null
      } finally {
        this.loading = false
      }
    },

    clearFilters() {
      this.filters = {
        status: null,
        search: ''
      }
    },

    setFilters(newFilters: BookingFilter) {
      this.filters = { ...newFilters }
    },

    clearError() {
      this.error = null
    },

    clearCurrentBooking() {
      this.currentBooking = null
    }
  }
})