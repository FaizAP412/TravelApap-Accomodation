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

export interface SupportTicketDetail extends SupportTicket {
  bookingInfo?: any // Dynamic based on service source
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
