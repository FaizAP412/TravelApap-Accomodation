import axios, { AxiosError } from 'axios'
import { getAuthToken } from '@/lib/auth'
import type { RentalBooking as RentalBookingRaw } from '@/interfaces/rental/rentalBooking.interface'

const RENTAL_APP_URL = import.meta.env.VITE_PROFILE_API_URL || 'http://localhost:8080/api'
const TOUR_APP_URL = import.meta.env.VITE_TOUR_API_URL || 'http://localhost:8083/api'
const FLIGHT_APP_URL = import.meta.env.VITE_FLIGHT_API_URL || 'http://localhost:8084/api'
const INSURANCE_APP_URL = import.meta.env.VITE_INSURANCE_API_URL || 'http://localhost:8085/api'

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
  // Booking fields from BookingDetailDTO
  id: string
  contactEmail: string
  contactPhone: string
  passengerCount: number
  status: number // 0=Unpaid, 1=Paid, 2=Cancelled
  isDeleted: boolean
  totalPrice: number
  createdAt: string
  updatedAt: string

  // Nested objects
  flight?: {
    id: string
    originAirportCode: string
    destinationAirportCode: string
    departureTime: string
    arrivalTime: string
    terminal: string
    gate: string
    baggageAllowance: number
    status: string
    isDeleted: boolean
    airline?: {
      id: string
      name: string
    }
    airplane?: {
      id: string
      model: string
    }
  }
  classFlight?: {
    id: number
    classType: string
    seatCapacity: number
    availableSeats: number
    price: number
  }
  bookingPassengers?: Array<{
    passenger?: {
      id: string
      fullName: string
      birthDate: string
      gender: number
      idPassport: string
    }
    seat?: {
      id: number
      seatCode: string
    }
  }>
}

export interface InsurancePolicy {
  id: string
  displayId?: string
  bookingId: string
  userId: string
  displayUserId?: string
  service: string
  startDate: string
  totalPrice: number
  totalCoverage: number
  status: string // CREATED, PAID, EXPIRED, FULLY_CLAIMED, PARTIALLY_CLAIMED
  orderedPlans?: Array<{
    id: string
    status: string
    expiredDate: string
    insurancePlan?: {
      id: string
      planName: string
      description: string
      price: number
      totalCoverage: number
      detailedCoverage: string
    }
  }>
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
   * Get flight bookings for a specific user by email
   * Fetches all bookings and filters by contact email
   * @param userEmail - User email address
   * @returns Array of flight bookings or empty array on error
   */
  async getFlightBookings(userEmail: string): Promise<FlightBooking[]> {
    try {
      const allBookings = await this.getAllFlightBookings()
      // Filter bookings by contact email
      return allBookings.filter(booking => 
        booking.contactEmail?.toLowerCase() === userEmail?.toLowerCase()
      )
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch flight bookings:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get all flight bookings
   * @returns Array of all flight bookings or empty array on error
   */
  async getAllFlightBookings(): Promise<FlightBooking[]> {
    try {
      // Flight-app endpoint: /api/bookings/all
      // Returns List<Booking> directly (not wrapped in BaseResponse)
      const response = await axios.get<any[]>(
        `${FLIGHT_APP_URL}/bookings/all`,
        {
          headers: { Authorization: `Bearer ${getAuthToken()}` }
        }
      )
      
      // Filter out deleted bookings and map to FlightBooking format
      const bookings = response.data || []
      return bookings
        .filter((b: any) => !b.isDeleted)
        .map((b: any): FlightBooking => ({
          id: b.id,
          contactEmail: b.contactEmail,
          contactPhone: b.contactPhone,
          passengerCount: b.passengerCount,
          status: this.mapFlightStatus(b.status),
          isDeleted: b.isDeleted,
          totalPrice: b.totalPrice,
          createdAt: b.createdAt,
          updatedAt: b.updatedAt,
          flight: b.flight,
          classFlight: b.classFlight,
          bookingPassengers: b.passengers
        }))
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch all flight bookings:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Map flight status string to number
   */
  private mapFlightStatus(status: string): number {
    const statusMap: Record<string, number> = {
      'Unpaid': 0,
      'Paid': 1,
      'Cancelled': 2
    }
    return statusMap[status] ?? 0
  }

  /**
   * Get insurance policies for a specific user
   * @param userId - User ID
   * @returns Array of insurance policies or empty array on error
   */
  async getInsurancePolicies(userId: string): Promise<InsurancePolicy[]> {
    try {
      const response = await axios.get<BaseResponse<InsurancePolicy[]>>(
        `${INSURANCE_APP_URL}/policies`,
        {
          params: { userId },
          headers: { Authorization: `Bearer ${getAuthToken()}` }
        }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch insurance policies:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get all insurance policies (for admin/testing)
   * @returns Array of all insurance policies or empty array on error
   */
  async getAllInsurancePolicies(): Promise<InsurancePolicy[]> {
    try {
      const response = await axios.get<BaseResponse<InsurancePolicy[]>>(
        `${INSURANCE_APP_URL}/policies`,
        {
          headers: { Authorization: `Bearer ${getAuthToken()}` }
        }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch all insurance policies:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }
}

export default ExternalService.getInstance()
