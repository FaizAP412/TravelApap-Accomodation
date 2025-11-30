import type { RentalBooking } from './rental/rentalBooking.interface'

export interface SupportTicket {
  ticketId: string
  userId: string
  userName: string
  subject: string
  description?: string
  status: number
  statusLabel: string
  externalServiceSource: string
  externalBookingId: string
  createdAt: string
  updatedAt: string
}

export interface TicketMessage {
  messageId: string
  ticketId: string
  senderId: string
  senderName: string
  senderRole: string
  messageBody: string
  createdAt: string
}

export interface SupportProgress {
  progressId: string
  ticketId: string
  text: string
  role: string
  userId: string
  userName: string
  createdAt: string
}

export interface AccommodationBookingInfo {
  bookingID: string
  customerID: string
  customerName: string
  roomTypeName: string
  propertyName: string
  roomNumber: string
  checkInDate: string
  checkOutDate: string
  totalPrice: number
  status: number
  statusLabel: string
}

// Use RentalBooking from rental interface
export type RentalBookingInfo = RentalBooking

export interface TourPackageInfo {
  id: string
  packageName: string
  userId: string
  quota: number
  price: number
  status: string
  startDate: string
  endDate: string
  plans?: Array<{
    id: string
    name: string
    activityType: string
    price: number
    startDate: string
    endDate: string
    startLocation: string
    endLocation: string
    status: string
  }>
}

export interface FlightBookingInfo {
  // Booking fields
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

export interface InsurancePolicyInfo {
  // Policy data wrapped in policy object
  policy?: {
    id: string
    bookingId: string
    userId: string
    startDate: string
    service: string // ACCOMMODATION, FLIGHT, VEHICLE_RENTAL, TOUR_PACKAGE
    totalPrice: number
    totalCoverage: number
    status: string // CREATED, PAID, EXPIRED, PARTIALLY_CLAIMED, FULLY_CLAIMED
    createdAt: string
    updatedAt: string
    orderedPlans?: Array<{
      id: string
      status: string
      expiredDate: string
      createdAt: string
      updatedAt: string
      insurancePlan?: {
        id: string
        planName: string
        price: number
        coverage: number
        expiredByDays: number
        applicableService: string[]
      }
    }>
  }
  displayId?: string
  displayUserId?: string
}

export interface SupportTicketDetail extends SupportTicket {
  accommodationBookingInfo?: AccommodationBookingInfo | null
  rentalBookingInfo?: RentalBookingInfo | null
  tourPackageInfo?: TourPackageInfo | null
  flightBookingInfo?: FlightBookingInfo | null
  insurancePolicyInfo?: InsurancePolicyInfo | null
  bookingInfoMessage?: string | null
  messages: TicketMessage[]
  progressList: SupportProgress[]
}

export interface CreateSupportTicketRequest {
  userId: string
  userName: string
  subject: string
  description?: string
  externalServiceSource: string
  externalBookingId: string
}

export interface UpdateTicketStatusRequest {
  status: number
}

export interface AddProgressRequest {
  text: string
  role: string
  userId: string
  userName: string
}

export interface AddMessageRequest {
  senderId: string
  senderName: string
  senderRole: string
  messageBody: string
}

export interface BaseResponse<T> {
  status: number
  message: string
  timestamp: string
  data: T
}

export enum TicketStatus {
  OPEN = 0,
  IN_PROGRESS = 1,
  CLOSED = 2
}

export enum ServiceSource {
  ACCOMMODATION = 'Accommodation',
  FLIGHT = 'Flight',
  VEHICLE_RENTAL = 'Vehicle Rental',
  INSURANCE = 'Insurance',
  PACKAGE = 'Package'
}
