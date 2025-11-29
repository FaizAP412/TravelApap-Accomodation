import axios, { AxiosError } from 'axios'
import type { AccommodationReview, CreateReviewRequest, BaseResponse } from '@/interfaces/review.interface'
import { getAuthToken } from '@/lib/auth'

const baseReviewUrl = import.meta.env.VITE_API_URL + '/reviews'

export class ReviewService {
  private static instance: ReviewService

  public static getInstance(): ReviewService {
    if (!ReviewService.instance) {
      ReviewService.instance = new ReviewService()
    }
    return ReviewService.instance
  }

  /**
   * Get all reviews by property ID
   * @param propertyId - Property ID
   * @param ownerId - Optional owner ID untuk validasi (jika role = Accommodation Owner)
   * @param userRole - Optional user role
   * @returns Array of reviews or empty array on error
   */
  async getReviewsByProperty(
    propertyId: string,
    ownerId?: string,
    userRole?: string
  ): Promise<AccommodationReview[]> {
    try {
      const token = getAuthToken();
      const params: Record<string, any> = {}
      if (ownerId) params.ownerId = ownerId
      if (userRole) params.userRole = userRole

      const response = await axios.get<BaseResponse<AccommodationReview[]>>(
        `${baseReviewUrl}/property/${propertyId}`,
        { 
          headers: {
            Authorization: `Bearer ${token}`
          },
          params 
        }
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch reviews by property:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get all reviews by customer ID
   * @param customerId - Customer UUID
   * @returns Array of reviews or empty array on error
   */
  async getReviewsByCustomer(customerId: string): Promise<AccommodationReview[]> {
    try {
      const token = getAuthToken();
      const response = await axios.get<BaseResponse<AccommodationReview[]>>(
        `${baseReviewUrl}/customer/${customerId}`,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch reviews by customer:',
        err.response?.data?.message || err.message
      )
      return []
    }
  }

  /**
   * Get review detail by review ID
   * @param reviewId - Review UUID
   * @param userId - Optional user ID untuk validasi
   * @param userRole - Optional user role
   * @returns Review detail or null if not found
   */
  async getReviewDetail(
    reviewId: string,
    userId?: string,
    userRole?: string
  ): Promise<AccommodationReview | null> {
    try {
      const params: Record<string, any> = {}
      if (userId) params.userId = userId
      if (userRole) params.userRole = userRole
      const token = getAuthToken();
      const response = await axios.get<BaseResponse<AccommodationReview>>(
        `${baseReviewUrl}/${reviewId}`,
        { 
          headers: {
            Authorization: `Bearer ${token}`
          },
          params 
        }
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error(
        '❌ Failed to fetch review detail:',
        err.response?.data?.message || err.message
      )
      return null
    }
  }

  /**
   * Create a new review
   * @param request - Review data
   * @param customerId - Customer UUID
   * @returns Created review or null on error
   */
  async createReview(
    request: CreateReviewRequest,
    customerId: string
  ): Promise<AccommodationReview | null> {
    try {
      const token = getAuthToken();
      const response = await axios.post<BaseResponse<AccommodationReview>>(
        baseReviewUrl,
        request,
        {
          headers: {
            Authorization: `Bearer ${token}`
          },
          params: { customerId }
        }
      )
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message
      console.error('❌ Failed to create review:', errorMessage)
      throw new Error(errorMessage)
    }
  }
}

export default ReviewService.getInstance()
