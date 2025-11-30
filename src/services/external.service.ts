import axios, { AxiosError } from 'axios'
import { getAuthToken } from '@/lib/auth'
import type { RentalBooking as RentalBookingRaw } from '@/interfaces/rental/rentalBooking.interface'

const RENTAL_APP_URL = import.meta.env.VITE_PROFILE_API_URL || 'http://localhost:8080/api'
const TOUR_APP_URL = import.meta.env.VITE_TOUR_API_URL || 'http://localhost:8083/api'
const FLIGHT_APP_URL = import.meta.env.VITE_FLIGHT_API_URL || 'http://localhost:8081/api'

// Normalized Rental Booking for UI (flattened structure for easier use)
export interface RentalBookingNormalized {
  bookingId: string
  customerId: string
  customerName: string
  vehicleId: string
  vehicleName: string
  pickUpLocation: string
  dropOffLocation: string
  pickUpTime: string
  dropOffTime: string
  totalPrice: number
  status: string
}

export interface TourPackage {
  id: string
  packageName: string
  userId: string
  quota: number
  price: number
  status: string
  startDate: string
  endDate: string
}

export interface FlightBooking {
  bookingId: string
  userId: string
  flightNumber: string
  airlineName: string
  departureAirport: string
  arrivalAirport: string
  departureTime: string
  arrivalTime: string
  passengerName: string
  seatNumber: number
  classType: string
  totalPrice: number
  status: string
}

export interface BaseResponse<T> {
  status: number
  message: string
  timestamp: string
  data: T
}

export class ExternalService {
  private static instance: ExternalService

  public static getInstance(): ExternalService {
    if (!ExternalService.instance) {
      ExternalService.instance = new ExternalService()
    }
    return ExternalService.instance
  }

  /**
   * Get rental bookings for a specific customer
   * Since rental-app doesn't have customer-specific endpoint, we fetch all and filter
   * @param customerId - Customer ID
   * @returns Array of rental bookings filtered by customer or empty array on error
   */
  async getRentalBookings(customerId: string): Promise<RentalBookingNormalized[]> {
    try {
      const allBookings = await this.getAllRentalBookings()
      // Filter bookings by customer ID
      return allBookings.filter(booking => booking.customerId === customerId)
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch rental bookings:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get all rental bookings (for testing)
   * @returns Array of rental bookings or empty array on error
   */
  async getAllRentalBookings(): Promise<RentalBookingNormalized[]> {
    try {
      console.log(getAuthToken())
      const response = await axios.get<BaseResponse<RentalBookingRaw[]>>(
        `${RENTAL_APP_URL}/bookings`,
        { headers: { Authorization: `Bearer ${getAuthToken()}` } }
      )
      console.log(response.data)
      
      // Transform raw API data to normalized format
      const rawBookings = response.data.data || []
      return rawBookings.map((raw): RentalBookingNormalized => ({
        bookingId: raw.id,
        customerId: raw.customer?.id || '',
        customerName: raw.customer?.name || '',
        vehicleId: raw.vehicle?.id || '',
        vehicleName: `${raw.vehicle?.brand || ''} ${raw.vehicle?.model || ''}`.trim() || 'Unknown Vehicle',
        pickUpLocation: raw.pickUpLocation || '',
        dropOffLocation: raw.dropOffLocation || '',
        pickUpTime: String(raw.pickUpTime) || '',
        dropOffTime: String(raw.dropOffTime) || '',
        totalPrice: raw.totalPrice || 0,
        status: String(raw.status) || 'Unknown'
      }))
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch all rental bookings:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get tour packages for a specific user
   * @param userId - User ID
   * @returns Array of tour packages or empty array on error
   */
  async getTourPackages(userId: string): Promise<TourPackage[]> {
    try {
      const response = await axios.get<BaseResponse<TourPackage[]>>(
        `${TOUR_APP_URL}/package`,
        {
          params: { userId },
          headers: { Authorization: `Bearer ${getAuthToken()}` }
        }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch tour packages:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get flight bookings for a specific user
   * @param userId - User ID
   * @returns Array of flight bookings or empty array on error
   */
  async getFlightBookings(userId: string): Promise<FlightBooking[]> {
    try {
      const response = await axios.get<BaseResponse<FlightBooking[]>>(
        `${FLIGHT_APP_URL}/bookings`,
        {
          params: { userId },
          headers: { Authorization: `Bearer ${getAuthToken()}` }
        }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch flight bookings:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }
}

export default ExternalService.getInstance()
