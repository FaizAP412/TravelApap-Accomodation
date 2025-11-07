import axios, { AxiosError } from 'axios'

export interface Province {
  code: string | number
  name: string
}

export interface LocationApiResponse {
  data: Province[]
  meta: {
    administrative_area_level: number
    updated_at: string
  }
}

export class LocationService {
  private static instance: LocationService
  private cachedProvinces: Province[] | null = null

  public static getInstance(): LocationService {
    if (!LocationService.instance) {
      LocationService.instance = new LocationService()
    }
    return LocationService.instance
  }

  /**
   * Get all provinces from wilayah.id API
   * @returns Array of provinces with caching
   */
  async getProvinces(): Promise<Province[]> {
    try {
      // Return cached data if available
      if (this.cachedProvinces && this.cachedProvinces.length > 0) {
        console.log('📦 Returning cached provinces:', this.cachedProvinces.length)
        return this.cachedProvinces
      }

      console.log('🔄 Fetching provinces from API...')
      
      // Gunakan proxy URL (hanya untuk development)
      const apiUrl = import.meta.env.DEV 
        ? '/api/wilayah/provinces.json'
        : 'https://wilayah.id/api/provinces.json'
      
      const response = await axios.get<LocationApiResponse>(
        apiUrl,
        {
          timeout: 10000,
          headers: {
            'Accept': 'application/json'
          }
        }
      )

      // Extract data from response
      const data = response.data.data

      if (!Array.isArray(data)) {
        throw new Error('Response data is not an array')
      }

      const provinces: Province[] = data.map((prov: any) => ({
        code: prov.code || prov.id,
        name: prov.name
      }))

      // Cache the result
      this.cachedProvinces = provinces

      console.log('✅ Provinces loaded successfully:', provinces.length, 'provinces')
      console.log('📋 First 5 provinces:', provinces.slice(0, 5))
      return provinces
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch provinces from API:')
      console.error('   Error:', err.message)
      console.error('   Status:', err.response?.status)
      console.error('   Data:', err.response?.data)
      return []
    }
  }

  /**
   * Get regencies/cities for a specific province
   * @param provinceCode - Province code
   * @returns Array of regencies/cities
   */
  async getRegencies(provinceCode: string | number): Promise<Province[]> {
    try {
      console.log(`🔄 Fetching regencies for province ${provinceCode}...`)
      
      const apiUrl = import.meta.env.DEV
        ? `/api/wilayah/regencies/${provinceCode}.json`
        : `https://wilayah.id/api/regencies/${provinceCode}.json`
      
      const response = await axios.get<LocationApiResponse>(
        apiUrl,
        {
          timeout: 10000,
          headers: {
            'Accept': 'application/json'
          }
        }
      )

      // Extract data from response
      const data = response.data.data

      if (!Array.isArray(data)) {
        throw new Error('Response data is not an array')
      }

      const regencies: Province[] = data.map((reg: any) => ({
        code: reg.code || reg.id,
        name: reg.name
      }))

      console.log('✅ Regencies loaded successfully:', regencies.length, 'regencies')
      console.log('📋 First 5 regencies:', regencies.slice(0, 5))
      return regencies
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch regencies:', err.message)
      console.error('   Status:', err.response?.status)
      return []
    }
  }

  /**
   * Get districts for a specific regency
   * @param regencyCode - Regency code
   * @returns Array of districts
   */
  async getDistricts(regencyCode: string | number): Promise<Province[]> {
    try {
      console.log(`🔄 Fetching districts for regency ${regencyCode}...`)
      
      const apiUrl = import.meta.env.DEV
        ? `/api/wilayah/districts/${regencyCode}.json`
        : `https://wilayah.id/api/districts/${regencyCode}.json`
      
      const response = await axios.get<LocationApiResponse>(
        apiUrl,
        {
          timeout: 10000,
          headers: {
            'Accept': 'application/json'
          }
        }
      )

      // Extract data from response
      const data = response.data.data

      if (!Array.isArray(data)) {
        throw new Error('Response data is not an array')
      }

      const districts: Province[] = data.map((dist: any) => ({
        code: dist.code || dist.id,
        name: dist.name
      }))

      console.log('✅ Districts loaded successfully:', districts.length, 'districts')
      return districts
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch districts:', err.message)
      return []
    }
  }

  /**
   * Clear cached provinces
   */
  clearCache(): void {
    this.cachedProvinces = null
    console.log('🗑️  Cleared cached provinces')
  }
}

export const locationService = LocationService.getInstance()