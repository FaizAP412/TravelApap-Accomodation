import axios, { AxiosError } from 'axios'
import type { Property, BaseResponse, PropertyRequest, UpdatePropertyRequest, CreateRoomTypeRequest, CreateRoomMaintenanceRequest, RoomMaintenanceResponse } from '@/interfaces/property.interface'
import { getAuthToken } from '@/lib/auth'

const basePropertyUrl = import.meta.env.VITE_API_URL + '/property'

export class PropertyService {
  private static instance: PropertyService

  public static getInstance(): PropertyService {
    if (!PropertyService.instance) {
      PropertyService.instance = new PropertyService()
    }
    return PropertyService.instance
  }

  /**
   * Get all properties with optional filtering and sorting
   * @param name - Optional property name filter
   * @param type - Optional property type filter (1=Hotel, 2=Villa, 3=Apartment)
   * @param status - Optional status filter (1=Active, 0=Inactive)
   * @param sortBy - Sort order ('ASC' or 'DESC')
   * @returns Array of properties or empty array on error
   */
  async getAllProperties(
    name?: string,
    type?: number,
    status?: number,
    sortBy?: string
  ): Promise<Property[]> {
    try {
      const params: Record<string, any> = {}
      if (name) params.name = name
      if (type !== undefined) params.type = type
      if (status !== undefined) params.status = status
      if (sortBy) params.sortBy = sortBy
      const token = getAuthToken();
      const response = await axios.get<BaseResponse<Property[]>>(basePropertyUrl, { 
        headers: { 
          Authorization: `Bearer ${token}` 
        }, 
        params 
      })
      return response.data.data || []
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch properties:', err.response?.data?.message || err.message)
      return []
    }
  }

  /**
   * Get property detail by ID
   * @param id - Property ID
   * @param checkInDate - Optional check-in date (YYYY-MM-DD)
   * @param checkOutDate - Optional check-out date (YYYY-MM-DD)
   * @returns Property detail or null if not found
   */
  async getPropertyDetail(
    id: string,
    checkInDate?: string,
    checkOutDate?: string
  ): Promise<Property | null> {
    try {
      const params: Record<string, any> = {}
      if (checkInDate) params.checkInDate = checkInDate
      if (checkOutDate) params.checkOutDate = checkOutDate
      const token = getAuthToken();

      const response = await axios.get<BaseResponse<Property>>(`${basePropertyUrl}/${id}`, { 
        headers: { 
          Authorization: `Bearer ${token}` 
        }, 
        params 
      })
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch property detail:', err.response?.data?.message || err.message)
      return null
    }
  }

  /**
   * Create a new property
   * @param payload - Property data with room types
   * @returns Created property data
   * @throws AxiosError if creation fails
   */
  async createProperty(payload: PropertyRequest): Promise<Property> {
    try {
      const token = getAuthToken();
      const response = await axios.post<BaseResponse<Property>>(
        `${basePropertyUrl}/create`,
        payload, { headers: {
        Authorization: `Bearer ${token}`
        }
      })

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to create property')
      }

      console.log('✅ Property created successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to create property:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Get property for editing
   * @param id - Property ID
   * @returns Property detail for editing or null if not found
   */
  async getPropertyForEdit(id: string): Promise<Property | null> {
    try {
      const token = getAuthToken();
      const response = await axios.get<BaseResponse<Property>>(`${basePropertyUrl}/update/${id}`, { headers: {
        Authorization: `Bearer ${token}`
      }})
      return response.data.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch property for edit:', err.response?.data?.message || err.message)
      return null
    }
  }

  /**
   * Update an existing property
   * @param payload - Updated property data
   * @returns Updated property data
   * @throws AxiosError if update fails
   */
  async updateProperty(payload: UpdatePropertyRequest): Promise<Property> {
    try {
      const token = getAuthToken();
      const response = await axios.put<BaseResponse<Property>>(
        `${basePropertyUrl}/update`,
        payload,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      if (!response.data.data) {
        throw new Error(response.data.message || 'Failed to update property')
      }

      console.log('✅ Property updated successfully:', response.data.data)
      return response.data.data
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to update property:', err.response?.data?.message || err.message)
      throw err
    }
  }

  /**
   * Soft delete (deactivate) a property
   * @param id - Property ID
   * @returns Success message
   * @throws AxiosError if deletion fails
   */
  async deleteProperty(id: string): Promise<string> {
    try {
      const token = getAuthToken();
      const response = await axios.delete<BaseResponse<any>>(
        `${basePropertyUrl}/delete/${id}`,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      const message = response.data.message || 'Property deactivated successfully'
      console.log('✅ Property deactivated:', message)
      return message
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message || 'Failed to deactivate property'
      console.error('❌ Failed to delete property:', errorMessage)
      throw err
    }
  }

  /**
   * Add room types to a property
   * @param propertyId - Property ID
   * @param roomTypes - Array of room types to add
   * @returns Success message
   * @throws AxiosError if addition fails
   */
  async addRoomTypes(propertyId: string, roomTypes: CreateRoomTypeRequest[]): Promise<string> {
    try {
      const payload = {
        propertyID: propertyId,
        roomTypes: roomTypes
      }
      const token = getAuthToken();
      console.log('📤 Sending payload:', JSON.stringify(payload, null, 2))

      const response = await axios.post<BaseResponse<any>>(
        `${basePropertyUrl}/updateroom`,
        payload, { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      const message = response.data.message || 'Room types added successfully'
      console.log('✅ Room types added:', message)
      return message
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message || 'Failed to add room types'
      console.error('❌ Failed to add room types:', errorMessage)
      throw err
    }
  }

  /**
   * Create room maintenance schedule
   * @param maintenanceRequest - Room maintenance data with start and end dates
   * @returns Room maintenance response
   * @throws AxiosError if creation fails
   */
  async createRoomMaintenance(maintenanceRequest: CreateRoomMaintenanceRequest): Promise<RoomMaintenanceResponse> {
    try {
      console.log('📤 Creating room maintenance:', JSON.stringify(maintenanceRequest, null, 2))
      const token = getAuthToken();
      const response = await axios.post<BaseResponse<RoomMaintenanceResponse>>(
        `${basePropertyUrl}/maintenance/add`,
        maintenanceRequest,
        { headers: {
          Authorization: `Bearer ${token}`
        }}
      )

      const message = response.data.message || 'Room maintenance scheduled successfully'
      console.log('✅ Room maintenance created:', message)
      return response.data.data!
    } catch (error) {
      const err = error as AxiosError<any>
      const errorMessage = err.response?.data?.message || err.message || 'Failed to create room maintenance'
      console.error('❌ Failed to create room maintenance:', errorMessage)
      console.error('📋 Error details:', err.response?.data)
      throw err
    }
  }
}

export const propertyService = PropertyService.getInstance()