export interface AccommodationBooking {
  bookingID: string
  checkInDate: string
  checkOutDate: string
  totalDays: number
  totalPrice: number
  status: number
  customerID: string
  customerName: string
  customerEmail: string
  customerPhone: string
  isBreakfast: boolean
  refund: number
  extraPay: number
  capacity: number
  roomID: string
  roomNumber: string
  roomTypeName: string
  propertyID: string
  propertyName: string
  createdDate: string
  updatedAt: string
}

export interface BookingFilter {
  status?: number | null
  search?: string
}

export interface BaseResponse<T> {
  status: number
  message: string
  timestamp: string
  data?: T
}

export interface CommonResponseInterface<T> {
  status: number
  message: string
  timestamp: string
  data: T
}

export interface CreateBookingRequest {
  roomID?: string
  checkInDate: string
  checkOutDate: string
  customerID: string
  customerName: string
  customerEmail: string
  customerPhone: string
  isBreakfast: boolean
  capacity: number
}

export interface UpdateBookingRequest {
  bookingID: string
  roomID: string
  checkInDate: string
  checkOutDate: string
  customerID: string
  isBreakfast: boolean
  capacity: number
}

export interface RoomAvailability {
  roomID: string
  roomNumber: string
  availableDates: string[]
}

export interface PropertyDropdown {
  propertyID: string
  propertyName: string
}

export interface RoomTypeDropdown {
  roomTypeID: string
  name: string
  price: number
  capacity: number
}

export interface RoomDropdown {
  roomID: string
  roomNumber: string
  roomTypeID: string
}