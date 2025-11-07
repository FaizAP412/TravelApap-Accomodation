import axios, { AxiosError } from 'axios'
import type { DashboardStats } from '@/interfaces/dashboard.interface'

const baseDashboardUrl = import.meta.env.VITE_API_URL + '/dashboard-stats'

export class DashboardService {
  private static instance: DashboardService

  public static getInstance(): DashboardService {
    if (!DashboardService.instance) {
      DashboardService.instance = new DashboardService()
    }
    return DashboardService.instance
  }

  async getDashboardStats(): Promise<DashboardStats | null> {
    try {
      const response = await axios.get<DashboardStats>(baseDashboardUrl)
      return response.data || null
    } catch (error) {
      const err = error as AxiosError<any>
      console.error('❌ Failed to fetch dashboard stats:', err.response?.data?.message || err.message)
      return null
    }
  }
}

export const dashboardService = DashboardService.getInstance()