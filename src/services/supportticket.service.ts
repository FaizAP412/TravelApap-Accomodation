import axios, { AxiosError } from 'axios'
import type {
  SupportTicket,
  SupportTicketDetail,
  TicketMessage,
  CreateSupportTicketRequest,
  UpdateTicketStatusRequest,
  AddProgressRequest,
  AddMessageRequest,
  BaseResponse
} from '@/interfaces/supportticket.interface'

const baseSupportTicketUrl = import.meta.env.VITE_API_URL + '/support-tickets'

export class SupportTicketService {
  private static instance: SupportTicketService

  public static getInstance(): SupportTicketService {
    if (!SupportTicketService.instance) {
      SupportTicketService.instance = new SupportTicketService()
    }
    return SupportTicketService.instance
  }

  /**
   * Get all support tickets with filtering
   * @param userId - Optional user ID filter
   * @param status - Optional status filter (0=Open, 1=In Progress, 2=Closed)
   * @param serviceSource - Optional service source filter
   * @param userRole - Optional user role for authorization
   * @returns Array of support tickets or empty array on error
   */
  async getAllTickets(
    userId?: string,
    status?: number,
    serviceSource?: string,
    userRole?: string
  ): Promise<SupportTicket[]> {
    try {
      const params: Record<string, any> = {}
      if (userId) params.userId = userId
      if (status !== undefined) params.status = status
      if (serviceSource) params.serviceSource = serviceSource
      if (userRole) params.userRole = userRole

      const response = await axios.get<BaseResponse<SupportTicket[]>>(
        baseSupportTicketUrl,
        { params }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch support tickets:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get support ticket detail by ID
   * @param ticketId - Ticket ID
   * @returns Ticket detail with booking info, messages, and progress list
   */
  async getTicketDetail(ticketId: string): Promise<SupportTicketDetail | null> {
    try {
      const response = await axios.get<BaseResponse<SupportTicketDetail>>(
        `${baseSupportTicketUrl}/${ticketId}`
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch ticket detail:',
        err.response?.data?.message || err.message
      )
      return null
    }
  }

  /**
   * Create a new support ticket
   * @param request - Create ticket request data
   * @returns Created ticket or null on error
   */
  async createTicket(
    request: CreateSupportTicketRequest
  ): Promise<SupportTicket | null> {
    try {
      const response = await axios.post<BaseResponse<SupportTicket>>(
        baseSupportTicketUrl,
        request
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to create ticket:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Update ticket status
   * @param ticketId - Ticket ID
   * @param request - Update status request
   * @returns Updated ticket or null on error
   */
  async updateTicketStatus(
    ticketId: string,
    request: UpdateTicketStatusRequest
  ): Promise<SupportTicket | null> {
    try {
      const response = await axios.patch<BaseResponse<SupportTicket>>(
        `${baseSupportTicketUrl}/${ticketId}/status`,
        request
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to update ticket status:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Delete support ticket
   * @param ticketId - Ticket ID
   * @param userId - User ID performing delete
   * @param userRole - User role
   * @returns Success boolean
   */
  async deleteTicket(
    ticketId: string,
    userId: string,
    userRole: string
  ): Promise<boolean> {
    try {
      await axios.delete(`${baseSupportTicketUrl}/${ticketId}`, {
        params: { userId, userRole }
      })
      return true
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to delete ticket:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Add progress to ticket
   * @param ticketId - Ticket ID
   * @param request - Add progress request
   * @returns Created progress or null on error
   */
  async addProgress(
    ticketId: string,
    request: AddProgressRequest
  ): Promise<any | null> {
    try {
      const response = await axios.post<BaseResponse<any>>(
        `${baseSupportTicketUrl}/${ticketId}/progress`,
        request
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to add progress:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Delete progress from ticket
   * @param ticketId - Ticket ID
   * @param progressId - Progress ID
   * @param userId - User ID performing delete
   * @returns Success boolean
   */
  async deleteProgress(
    ticketId: string,
    progressId: string,
    userId: string
  ): Promise<boolean> {
    try {
      await axios.delete(
        `${baseSupportTicketUrl}/${ticketId}/progress/${progressId}`,
        { params: { userId } }
      )
      return true
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to delete progress:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Add message to ticket
   * @param ticketId - Ticket ID
   * @param request - Add message request
   * @returns Created message or null on error
   */
  async addMessage(
    ticketId: string,
    request: AddMessageRequest
  ): Promise<TicketMessage | null> {
    try {
      const response = await axios.post<BaseResponse<TicketMessage>>(
        `${baseSupportTicketUrl}/${ticketId}/messages`,
        request
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to add message:', errorMessage)
      throw new Error(errorMessage)
    }
  }

  /**
   * Get all messages for a ticket
   * @param ticketId - Ticket ID
   * @returns Array of messages or empty array on error
   */
  async getMessages(ticketId: string): Promise<TicketMessage[]> {
    try {
      const response = await axios.get<BaseResponse<TicketMessage[]>>(
        `${baseSupportTicketUrl}/${ticketId}/messages`
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch messages:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }
}

export default SupportTicketService.getInstance()
