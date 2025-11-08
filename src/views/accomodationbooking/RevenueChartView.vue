<!-- filepath: /Users/faizakrampribadi/Documents/APAP/accomodation-app/ti-fe-2306221352/src/views/accomodationbooking/RevenueChartView.vue -->
<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { bookingService } from '@/services/booking.service'
import { toast } from 'vue-sonner'
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend } from 'chart.js'
import type { ChartOptions } from 'chart.js'
import { Bar } from 'vue-chartjs'

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend)

const router = useRouter()

// Form state
const selectedMonth = ref<number | null>(null)
const selectedYear = ref<number>(new Date().getFullYear())

// Chart data
const chartData = ref<any>(null)
const isLoading = ref(false)

// Current date
const currentDate = new Date()
const currentYear = currentDate.getFullYear()
const currentMonth = currentDate.getMonth() + 1

// Available months
const months = [
  { value: 1, label: 'January' },
  { value: 2, label: 'February' },
  { value: 3, label: 'March' },
  { value: 4, label: 'April' },
  { value: 5, label: 'May' },
  { value: 6, label: 'June' },
  { value: 7, label: 'July' },
  { value: 8, label: 'August' },
  { value: 9, label: 'September' },
  { value: 10, label: 'October' },
  { value: 11, label: 'November' },
  { value: 12, label: 'December' }
]

// Available years (last 5 years)
const years = computed(() => {
  const yearsArray = []
  for (let i = currentYear; i >= currentYear - 5; i--) {
    yearsArray.push(i)
  }
  return yearsArray
})

// ✅ Chart configuration - use transformed data from service
const chartConfig = computed(() => {
  if (!chartData.value || !chartData.value.datasets) {
    console.log('⚠️ No chart data available')
    return null
  }

  console.log('📊 Building chart config with:', {
    labels: chartData.value.labels,
    dataPoints: chartData.value.datasets[0]?.data?.length
  })

  return {
    labels: chartData.value.labels || [],
    datasets: [
      {
        label: 'Revenue (IDR)',
        data: chartData.value.datasets[0]?.data || [],
        backgroundColor: chartData.value.datasets[0]?.backgroundColor || [
          'rgba(54, 162, 235, 0.8)',
          'rgba(75, 192, 192, 0.8)',
          'rgba(153, 102, 255, 0.8)',
          'rgba(255, 159, 64, 0.8)',
          'rgba(255, 99, 132, 0.8)',
          'rgba(255, 205, 86, 0.8)',
          'rgba(201, 203, 207, 0.8)',
          'rgba(54, 235, 162, 0.8)',
        ],
        borderColor: chartData.value.datasets[0]?.borderColor || [
          'rgba(54, 162, 235, 1)',
          'rgba(75, 192, 192, 1)',
          'rgba(153, 102, 255, 1)',
          'rgba(255, 159, 64, 1)',
          'rgba(255, 99, 132, 1)',
          'rgba(255, 205, 86, 1)',
          'rgba(201, 203, 207, 1)',
          'rgba(54, 235, 162, 1)',
        ],
        borderWidth: 1,
        borderRadius: 4,
      }
    ]
  }
})
const chartOptions: ChartOptions<'bar'> = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      position: 'top' as const,
      labels: {
        font: {
          size: 12,
          weight: 'bold' as const
        },
        padding: 15,
        color: '#333'
      }
    },
    title: {
      display: true,
      text: 'Revenue by Property',
      font: {
        size: 16,
        weight: 'bold' as const
      },
      color: '#333',
      padding: {
        bottom: 20
      }
    },
    tooltip: {
      backgroundColor: 'rgba(0, 0, 0, 0.8)',
      padding: 12,
      titleFont: {
        size: 13,
        weight: 'bold' as const
      },
      bodyFont: {
        size: 12
      },
      callbacks: {
        label: function(context: any) {
          return 'Revenue: Rp ' + new Intl.NumberFormat('id-ID').format(context.parsed.y)
        }
      }
    }
  },
  scales: {
    y: {
      beginAtZero: true,
      ticks: {
        callback: function(value: any) {
          return 'Rp ' + new Intl.NumberFormat('id-ID').format(value)
        },
        font: {
          size: 11
        }
      },
      grid: {
        color: 'rgba(0, 0, 0, 0.05)'
      }
    },
    x: {
      ticks: {
        font: {
          size: 11
        }
      },
      grid: {
        display: false
      }
    }
  }
}

// ✅ Computed properties for summary using transformed data
const summaryData = computed(() => {
  if (!chartData.value || !chartData.value.summary) {
    return {
      totalRevenue: 0,
      totalBookings: 0,
      topProperty: 'N/A',
      averageRevenue: 0
    }
  }

  return chartData.value.summary
})

// Methods
const loadRevenueChart = async () => {
  isLoading.value = true
  try {
    console.log('📊 Loading revenue chart with:', {
      month: selectedMonth.value,
      year: selectedYear.value
    })

    const data = await bookingService.getRevenueChart(
      selectedMonth.value || undefined,
      selectedYear.value || undefined
    )

    if (data) {
      chartData.value = data
      console.log('✅ Chart data loaded and transformed:', data)
      toast.success('Chart data loaded successfully')
    } else {
      console.warn('⚠️ No data returned from service')
      chartData.value = null
      toast.error('No data available for selected period')
    }
  } catch (error: any) {
    console.error('❌ Error loading chart:', error)
    chartData.value = null
    toast.error(`Error: ${error.message || 'Failed to load chart data'}`)
  } finally {
    isLoading.value = false
  }
}

const handleFilterChange = () => {
  console.log('🔄 Filter changed, reloading chart')
  loadRevenueChart()
}

const resetFilters = () => {
  selectedMonth.value = null
  selectedYear.value = currentYear
  console.log('🔄 Filters reset')
  loadRevenueChart()
}

const exportChart = () => {
  if (!chartData.value) {
    toast.error('No chart data to export')
    return
  }

  // Export with summary data
  const exportData = {
    period: {
      month: selectedMonth.value || 'All',
      year: selectedYear.value
    },
    summary: summaryData.value,
    propertyRevenues: chartData.value.rawData,
    exportedAt: new Date().toISOString()
  }

  const dataStr = JSON.stringify(exportData, null, 2)
  const element = document.createElement('a')
  element.setAttribute('href', 'data:text/json;charset=utf-8,' + encodeURIComponent(dataStr))
  element.setAttribute('download', `revenue-chart-${selectedMonth.value || 'all'}-${selectedYear.value}.json`)
  element.style.display = 'none'
  document.body.appendChild(element)
  element.click()
  document.body.removeChild(element)
  toast.success('Chart data exported successfully')
}

const goBack = () => {
  router.push('/bookings')
}

onMounted(() => {
  console.log('🚀 RevenueChartView mounted')
  loadRevenueChart()
})
</script>

<template>
  <div class="w-full min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 pt-20 pb-12">
    <div class="max-w-6xl mx-auto px-4">
      <!-- Back Button -->
      <button
        @click="goBack"
        class="mb-6 flex items-center gap-2 text-blue-600 hover:text-blue-800 font-semibold transition-colors"
      >
        <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"></path>
        </svg>
        Back to Bookings
      </button>

      <!-- Header -->
      <div class="bg-white rounded-lg shadow-lg overflow-hidden mb-6">
        <div class="bg-gradient-to-r from-blue-600 to-blue-800 text-white p-6">
          <h1 class="text-3xl font-bold">📊 Revenue Statistics</h1>
          <p class="text-blue-100 mt-2">View booking revenue by property for selected period</p>
        </div>
      </div>

      <!-- Filters -->
      <div class="bg-white rounded-lg shadow-lg p-6 mb-6">
        <h3 class="text-lg font-bold text-gray-800 mb-4">Filter Options</h3>
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <!-- Month Filter -->
          <div>
            <label class="block text-sm font-semibold text-gray-700 mb-2">Month (Optional)</label>
            <select
              v-model.number="selectedMonth"
              @change="handleFilterChange"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option :value="null">All Months</option>
              <option v-for="month in months" :key="month.value" :value="month.value">
                {{ month.label }}
              </option>
            </select>
          </div>

          <!-- Year Filter -->
          <div>
            <label class="block text-sm font-semibold text-gray-700 mb-2">Year</label>
            <select
              v-model.number="selectedYear"
              @change="handleFilterChange"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option v-for="year in years" :key="year" :value="year">
                {{ year }}
              </option>
            </select>
          </div>

          <!-- Action Buttons -->
          <div class="flex items-end gap-2">
            <button
              @click="resetFilters"
              class="flex-1 px-4 py-2 bg-gray-400 text-white font-semibold rounded-lg hover:bg-gray-500 transition-colors"
            >
              Reset Filters
            </button>
            <button
              @click="loadRevenueChart"
              :disabled="isLoading"
              class="flex-1 px-4 py-2 bg-blue-600 text-white font-semibold rounded-lg hover:bg-blue-700 transition-colors disabled:opacity-50"
            >
              {{ isLoading ? 'Loading...' : 'Refresh' }}
            </button>
          </div>
        </div>
      </div>

      <!-- Chart -->
      <div class="bg-white rounded-lg shadow-lg p-6 mb-6">
        <div v-if="isLoading" class="flex items-center justify-center py-12">
          <div class="animate-spin">
            <svg class="w-12 h-12 text-blue-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"></path>
            </svg>
          </div>
          <p class="text-gray-600 ml-3">Loading chart data...</p>
        </div>

        <!-- ✅ Chart container with proper height -->
        <div v-else-if="chartData && chartConfig && chartConfig.datasets && chartConfig.datasets[0] && chartConfig.datasets[0].data && chartConfig.datasets[0].data.length > 0" class="relative" style="height: 400px">
          <Bar :data="chartConfig" :options="chartOptions" />
        </div>

        <!-- No data state -->
        <div v-else class="flex items-center justify-center py-12">
          <div class="text-center">
            <svg class="w-12 h-12 text-gray-400 mx-auto mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z"></path>
            </svg>
            <p class="text-gray-600">No data available for selected period</p>
          </div>
        </div>
      </div>

      <!-- Statistics Summary -->
      <div v-if="chartData" class="bg-white rounded-lg shadow-lg p-6 mb-6">
        <h3 class="text-lg font-bold text-gray-800 mb-4">Summary</h3>
        <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
          <!-- Total Revenue -->
          <div class="bg-gradient-to-br from-blue-50 to-blue-100 p-4 rounded-lg border border-blue-200">
            <p class="text-sm text-gray-600 font-semibold">Total Revenue</p>
            <p class="text-2xl font-bold text-blue-600 mt-2">
              Rp {{ new Intl.NumberFormat('id-ID').format(summaryData.totalRevenue || 0) }}
            </p>
          </div>

          <!-- Total Properties with Revenue -->
          <div class="bg-gradient-to-br from-green-50 to-green-100 p-4 rounded-lg border border-green-200">
            <p class="text-sm text-gray-600 font-semibold">Properties</p>
            <p class="text-2xl font-bold text-green-600 mt-2">
              {{ summaryData.totalBookings || 0 }}
            </p>
          </div>

          <!-- Top Property -->
          <div class="bg-gradient-to-br from-purple-50 to-purple-100 p-4 rounded-lg border border-purple-200">
            <p class="text-sm text-gray-600 font-semibold">Top Property</p>
            <p class="text-lg font-bold text-purple-600 mt-2 truncate">
              {{ summaryData.topProperty || '-' }}
            </p>
          </div>

          <!-- Average Revenue -->
          <div class="bg-gradient-to-br from-orange-50 to-orange-100 p-4 rounded-lg border border-orange-200">
            <p class="text-sm text-gray-600 font-semibold">Average Revenue</p>
            <p class="text-2xl font-bold text-orange-600 mt-2">
              Rp {{ new Intl.NumberFormat('id-ID').format(summaryData.averageRevenue || 0) }}
            </p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Tailwind CSS handles all styling */
</style>