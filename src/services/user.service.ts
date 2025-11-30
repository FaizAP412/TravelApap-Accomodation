import axios, { AxiosError } from 'axios'
import { getAuthToken } from '@/lib/auth'

export interface AccommodationOwner {
  id: string
  name: string
  username: string
  email: string
}

export interface UserListResponse {
  status: number
  message: string
  timestamp: string
  data: AccommodationOwner[]
}

export class UserService {
  private static instance: UserService
  private cachedOwners: AccommodationOwner[] | null = null

  public static getInstance(): UserService {
    if (!UserService.instance) {
      UserService.instance = new UserService()
    }
    return UserService.instance
  }

  /**
   * Get all accommodation owners from profile service
   * @returns Array of accommodation owners
   */
  async getAccommodationOwners(): Promise<AccommodationOwner[]> {
    try {
      // Return cached data if available
      if (this.cachedOwners && this.cachedOwners.length > 0) {
        console.log('📦 Returning cached accommodation owners:', this.cachedOwners.length)
        return this.cachedOwners
      }

      console.log('🔄 Fetching accommodation owners from profile service...')
      
      // Get JWT token for authentication
      const token = getAuthToken()
      if (!token) {
        console.warn('⚠️  No auth token found - user may not be logged in')
        return []
      }
      
      // URL profile service - sesuaikan dengan rental-app atau profile service Anda
      const profileServiceUrl = import.meta.env.VITE_PROFILE_API_URL || 'http://localhost:8080/api'
      
      const response = await axios.get<UserListResponse>(
        `${profileServiceUrl}/user`,
        {
          params: {
            role: 'Accomodation Owner' // atau 'Accomodation Owner' sesuai backend
          },
          headers: {
            Authorization: `Bearer ${token}`
          },
          timeout: 10000
        }
      )

      const owners = response.data.data || []

      // Cache the result
      this.cachedOwners = owners

      console.log('✅ Accommodation owners loaded:', owners.length, 'owners')
      return owners
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch accommodation owners:')
      console.error('   Error:', err.message)
      console.error('   Status:', err.response?.status)
      console.error('   Response:', err.response?.data)
      
      // Return empty array on error
      return []
    }
  }

  /**
   * Clear cached owners
   */
  clearCache(): void {
    this.cachedOwners = null
    console.log('🗑️  Cleared cached accommodation owners')
  }
}

export const userService = UserService.getInstance()
