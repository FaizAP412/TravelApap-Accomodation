import axios, { AxiosError } from 'axios'
import type { AccommodationBooking, BaseResponse } from '@/interfaces/booking.interface'
import { getAuthToken } from '@/lib/auth'

const baseBookingUrl = import.meta.env.VITE_API_URL + '/bookings'
const basePropertyUrl = import.meta.env.VITE_API_URL + '/property'

export class BookingService {
  private static instance: BookingService

  public static getInstance(): BookingService {
    if (!BookingService.instance) {
      BookingService.instance = new BookingService()
    }
    return BookingService.instance
  }

  /**
   * Get all bookings with optional filtering
   * @param status - Optional status filter (0-4)
   * @param search - Optional search filter (property name or room number)
   * @returns Array of bookings or empty array on error
   */
  async getAllBookings(status?: number | null, search?: string): Promise<AccommodationBooking[]> {
    const token = getAuthToken();
    try {
      const params: Record<string, any> = {}
      if (status !== null && status !== undefined) params.status = status
      if (search && search.trim()) params.search = search.trim()

      console.log('📡 Fetching bookings with params:', params)
      const response = await axios.get<BaseResponse<AccommodationBooking[]>>(baseBookingUrl, { 
        headers: { 
          Authorization: `Bearer ${token}` 
        }, 
        params 
      })
      console.log('✅ Bookings response:', response.data)
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch bookings:', err.response?.data?.message || err.message)
      return []
    }
  }

  /**
   * Get booking detail by ID
   * @param id - Booking ID
   * @returns Booking detail or null if not found
   */
  async getBookingDetail(id: string): Promise<AccommodationBooking | null> {
    try {
      console.log('📡 Fetching booking detail:', id)
      const token = getAuthToken();
      const response = await axios.get<BaseResponse<AccommodationBooking>>(`${baseBookingUrl}/${id}`, { headers: {
        Authorization: `Bearer ${token}`
      }})
      
      console.log('✅ Booking detail response:', response.data)
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch booking detail:', err.response?.data?.message || err.message)
      return null
    }
  }

  /**
   * Get prefilled booking data by room ID
   * @param roomId - Room ID
   * @param checkInDate - Optional check-in date (YYYY-MM-DD)
   * @param checkOutDate - Optional check-out date (YYYY-MM-DD)
   * @returns Prefilled booking data (room details)
   * @throws AxiosError if retrieval fails
   */
  async getPrefillBookingByRoom(
    roomId: string,
    checkInDate?: string,
    checkOutDate?: string
  ): Promise<any> {
    try {
      const params: Record<string, any> = {}
      if (checkInDate) params.checkInDate = checkInDate
      if (checkOutDate) params.checkOutDate = checkOutDate
      const token = getAuthToken();

      console.log('📡 Fetching prefill booking data for room:', roomId, params)
      const response = await axios.get<BaseResponse<any>>(
        `${baseBookingUrl}/create/${roomId}`,
        { 
          headers: {
            Authorization: `Bearer ${token}`
          },
          params 
        }
      )

      console.log('✅ Prefill booking response:', response.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch prefill booking:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Get available properties for dropdown
   * @returns Array of active properties
   */
  async getPropertiesForBooking(): Promise<any[]> {
    try {
      const token = getAuthToken();
      console.log('📡 Fetching properties for booking')
      const response = await axios.get<BaseResponse<any[]>>(
        `${basePropertyUrl}?status=1`,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      console.log('✅ Properties response:', response.data)
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch properties:', err.response?.data?.message || err.message)
      return []
    }
  }

  /**
   * Get room types by property ID
   * @param propertyId - Property ID
   * @returns Array of room types
   */
  async getRoomTypesByProperty(propertyId: string): Promise<any[]> {
    try {
      const token = getAuthToken();
      console.log('📡 Fetching room types for property:', propertyId)
      const response = await axios.get<BaseResponse<any>>(
        `${basePropertyUrl}/${propertyId}`,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (response.data.data?.listRoomType) {
        console.log('✅ Room types response:', response.data.data.listRoomType)
        return response.data.data.listRoomType
      }
      return []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch room types:', err.response?.data?.message || err.message)
      return []
    }
  }

  /**
   * Get available rooms by room type
   * @param roomTypeId - Room Type ID
   * @param checkInDate - Optional check-in date (YYYY-MM-DD)
   * @param checkOutDate - Optional check-out date (YYYY-MM-DD)
   * @returns Array of available rooms
   * 
   * Note: This endpoint is NOT available in the backend controller.
   * Backend needs to implement: GET /property/roomtype/{roomTypeId}/available-rooms
   */
  async getAvailableRoomsByType(
    roomTypeId: string,
    checkInDate?: string,
    checkOutDate?: string
  ): Promise<any[]> {
    try {
      const params: Record<string, any> = {}
      if (checkInDate) params.checkInDate = checkInDate
      if (checkOutDate) params.checkOutDate = checkOutDate
      const token = getAuthToken();

      console.log('📡 Fetching available rooms for room type:', roomTypeId, params)
      const response = await axios.get<BaseResponse<any[]>>(
        `${basePropertyUrl}/roomtype/${roomTypeId}/available-rooms`,
        { 
          headers: {
            Authorization: `Bearer ${token}`
          },
          params 
        }
      )

      console.log('✅ Available rooms response:', response.data)
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch available rooms:', err.response?.data?.message || err.message)
      return []
    }
  }

  /**
   * Create a new booking
   * @param payload - Booking data
   * @returns Created booking data
   * @throws AxiosError if creation fails
   */
  async createBooking(payload: any): Promise<AccommodationBooking> {
    try {
      const token = getAuthToken();
      console.log('📤 Creating booking:', payload)
      const response = await axios.post<BaseResponse<AccommodationBooking>>(
        `${baseBookingUrl}/create`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to create booking')
      }

      console.log('✅ Booking created successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to create booking:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Update an existing booking
   * @param payload - Updated booking data
   * @returns Updated booking data
   * @throws AxiosError if update fails
   */
  async updateBooking(payload: any): Promise<AccommodationBooking> {
    try {
      const token = getAuthToken();
      console.log('📤 Updating booking:', payload)
      const response = await axios.put<BaseResponse<AccommodationBooking>>(
        `${baseBookingUrl}/update`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to update booking')
      }

      console.log('✅ Booking updated successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to update booking:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Confirm payment for booking
   * @param payload - Object dengan bookingID
   * @returns Updated booking data
   * @throws AxiosError if payment confirmation fails
   */
  async payBooking(payload: { bookingID: string }): Promise<AccommodationBooking> {
    try {
      const token = getAuthToken();
      console.log('📤 Confirming payment:', payload)
      const response = await axios.post<BaseResponse<AccommodationBooking>>(
        `${baseBookingUrl}/status/pay`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to confirm payment')
      }

      console.log('✅ Payment confirmed successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to confirm payment:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Cancel a booking
   * @param payload - Object dengan bookingID
   * @returns Updated booking data
   * @throws AxiosError if cancellation fails
   */
  async cancelBooking(payload: { bookingID: string }): Promise<AccommodationBooking> {
    try {
      const token = getAuthToken();
      console.log('📤 Cancelling booking:', payload)
      const response = await axios.post<BaseResponse<AccommodationBooking>>(
        `${baseBookingUrl}/status/cancel`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to cancel booking')
      }

      console.log('✅ Booking cancelled successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to cancel booking:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Request refund for booking
   * @param payload - Object dengan bookingID
   * @returns Updated booking data
   * @throws AxiosError if refund request fails
   */
  async refundBooking(payload: { bookingID: string }): Promise<AccommodationBooking> {
    try {
      const token = getAuthToken();
      console.log('📤 Requesting refund:', payload)
      const response = await axios.post<BaseResponse<AccommodationBooking>>(
        `${baseBookingUrl}/status/refund`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to request refund')
      }

      console.log('✅ Refund requested successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to request refund:', err.response?.data?.message || err.message)
      throw err
    }
  }
  
  /**
   * Get revenue chart data
   * @param month - Optional month (1-12)
   * @param year - Optional year
   * @returns Chart data transformed for Chart.js
   * @throws AxiosError if retrieval fails
   */
  async getRevenueChart(month?: number, year?: number): Promise<any> {
    try {
      const token = getAuthToken();
      const params: Record<string, any> = {}
      if (month) params.month = month
      if (year) params.year = year

      console.log('📡 Fetching revenue chart data:', params)
      const response = await axios.get<BaseResponse<any>>(
        `${baseBookingUrl}/chart`,
        { 
          headers: {
            Authorization: `Bearer ${token}`
          },
          params 
        }
      )

      console.log('✅ Revenue chart raw response:', response.data.data)

      // ✅ TRANSFORM backend response to Chart.js format
      if (response.data.data && response.data.data.propertyRevenues) {
        const chartData = response.data.data
        const activeProperties = chartData.propertyRevenues.filter(
          (p: any) => p.revenue > 0
        )

        const transformedData = {
          month: chartData.month,
          year: chartData.year,
          // Format untuk Chart.js
          labels: chartData.propertyRevenues.map((p: any) => p.propertyName),
          datasets: [
            {
              label: 'Revenue (IDR)',
              data: chartData.propertyRevenues.map((p: any) => p.revenue),
              backgroundColor: [
                '#3B82F6', // Blue
                '#10B981', // Green
                '#F59E0B', // Amber
                '#EF4444', // Red
                '#8B5CF6', // Purple
                '#EC4899'  // Pink
              ],
              borderColor: [
                '#1E40AF',
                '#065F46',
                '#D97706',
                '#991B1B',
                '#6D28D9',
                '#BE185D'
              ],
              borderWidth: 1
            }
          ],
          // Data untuk summary cards
          summary: {
            totalRevenue: chartData.totalRevenue,
            totalBookings: chartData.propertyRevenues.length,
            topProperty: activeProperties.length > 0 
              ? activeProperties[0].propertyName 
              : 'N/A',
            averageRevenue: chartData.propertyRevenues.length > 0
              ? Math.floor(chartData.totalRevenue / chartData.propertyRevenues.length)
              : 0,
            propertiesWithRevenue: activeProperties.length
          },
          // Raw data for reference
          rawData: chartData.propertyRevenues
        }

        console.log('✅ Transformed chart data:', transformedData)
        return transformedData
      }

      return null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch revenue chart:', err.response?.data?.message || err.message)
      throw err
    }
  }
}

export const bookingService = BookingService.getInstance()