<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import supportTicketService from '@/services/supportticket.service'
import type { SupportTicket } from '@/interfaces/supportticket.interface'
import { getCurrentUser, isCustomer, isAdmin, isVendor, canDeleteSupportTicket, UserRole, isRole } from '@/lib/rbac'
import { toast } from 'vue-sonner'

const router = useRouter()
const currentUser = getCurrentUser()

const tickets = ref<SupportTicket[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

// Filters
const filterStatus = ref<number | undefined>(undefined)
const filterServiceSource = ref<string>('')

// Helper to get vendor's service source
const getVendorServiceSource = (): string | undefined => {
  if (!currentUser) return undefined
  if (isRole(UserRole.ACCOMMODATION_OWNER)) return 'Accommodation'
  if (isRole(UserRole.FLIGHT_AIRLINE)) return 'Flight'
  if (isRole(UserRole.RENTAL_VENDOR)) return 'Vehicle Rental'
  if (isRole(UserRole.INSURANCE_PROVIDER)) return 'Insurance'
  if (isRole(UserRole.TOUR_PACKAGE_VENDOR)) return 'Package'
  return undefined
}

// Computed
const isCustomerRole = computed(() => isCustomer())

const statusOptions = [
  { value: undefined, label: 'All Status' },
  { value: 0, label: 'Open' },
  { value: 1, label: 'In Progress' },
  { value: 2, label: 'Closed' }
]

const serviceSourceOptions = [
  { value: '', label: 'All Services' },
  { value: 'Accommodation', label: 'Accommodation' },
  { value: 'Flight', label: 'Flight' },
  { value: 'Vehicle Rental', label: 'Vehicle Rental' },
  { value: 'Insurance', label: 'Insurance' },
  { value: 'Package', label: 'Package' }
]

const getStatusBadgeClass = (status: number) => {
  switch (status) {
    case 0:
      return 'bg-yellow-100 text-yellow-800'
    case 1:
      return 'bg-blue-100 text-blue-800'
    case 2:
      return 'bg-green-100 text-green-800'
    default:
      return 'bg-gray-100 text-gray-800'
  }
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('id-ID', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const loadTickets = async () => {
  loading.value = true
  error.value = null

  try {
    if (!currentUser) {
      error.value = 'User not authenticated'
      return
    }

    // RBAC filtering:
    // - Admin: sees all tickets (userId = undefined)
    // - Customer: sees only own tickets (userId = currentUser.id)
    // - Vendor: sees tickets for their service (serviceSource based on role)
    let userId: string | undefined = undefined
    let serviceSource: string | undefined = filterServiceSource.value

    if (isCustomer()) {
      // Customer sees only their own tickets
      userId = currentUser.id
    } else if (isVendor() && !isAdmin()) {
      // Vendor sees tickets for their service
      // If no filter is applied, auto-filter by vendor's service
      if (!filterServiceSource.value) {
        serviceSource = getVendorServiceSource()
      }
    }
    // Admin sees all (userId = undefined, serviceSource from filter only)
    
    const result = await supportTicketService.getAllTickets(
      userId,
      filterStatus.value,
      serviceSource,
      currentUser.roleName
    )
    
    tickets.value = result
  } catch (err: any) {
    error.value = err.message || 'Failed to load support tickets'
    console.error('Error loading tickets:', err)
  } finally {
    loading.value = false
  }
}

const viewDetail = (ticketId: string) => {
  router.push(`/tickets/${ticketId}`)
}

const createTicket = () => {
  router.push('/tickets/create')
}

const deleteTicket = async (ticket: SupportTicket) => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!confirm(`Are you sure you want to delete ticket "${ticket.subject}"?`)) {
    return
  }

  if (ticket.status !== 0) {
    toast.error('Only tickets with Open status can be deleted')
    return
  }

  try {
    await supportTicketService.deleteTicket(
      ticket.ticketId,
      currentUser.id,
      currentUser.roleName
    )
    
    toast.success('Ticket deleted successfully')
    // Reload tickets
    loadTickets()
  } catch (err: any) {
    toast.error(err.message || 'Failed to delete ticket')
  }
}

const canDelete = (ticket: SupportTicket) => {
  return canDeleteSupportTicket(ticket.userId, ticket.statusLabel)
}

onMounted(() => {
  loadTickets()
})
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-7xl mx-auto">
        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
          <div>
            <h1 class="text-3xl font-bold text-gray-800">Support Tickets</h1>
            <p class="text-gray-600 mt-1">
              {{ isCustomerRole ? 'Manage your support requests' : 'Manage customer support tickets' }}
            </p>
          </div>
          <button
            v-if="isCustomerRole"
            @click="createTicket"
            class="bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold flex items-center gap-2"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
            </svg>
            Create Ticket
          </button>
        </div>

        <!-- Filters -->
        <div class="bg-white rounded-lg shadow-md p-6 mb-6">
          <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Status</label>
              <select
                v-model="filterStatus"
                @change="loadTickets"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option v-for="opt in statusOptions" :key="opt.label" :value="opt.value">
                  {{ opt.label }}
                </option>
              </select>
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Service Source</label>
              <select
                v-model="filterServiceSource"
                @change="loadTickets"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option v-for="opt in serviceSourceOptions" :key="opt.value" :value="opt.value">
                  {{ opt.label }}
                </option>
              </select>
            </div>
            <div class="flex items-end">
              <button
                @click="loadTickets"
                class="w-full bg-gray-600 text-white px-4 py-2 rounded-lg hover:bg-gray-700 transition-colors"
              >
                Refresh
              </button>
            </div>
          </div>
        </div>

        <!-- Loading State -->
        <div v-if="loading" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-gray-600">Loading tickets...</p>
        </div>

        <!-- Error State -->
        <div v-else-if="error" class="bg-red-50 border border-red-200 rounded-lg p-4">
          <p class="text-red-600">{{ error }}</p>
        </div>

        <!-- Tickets Table -->
        <div v-else-if="tickets.length > 0" class="bg-white rounded-lg shadow-md overflow-hidden">
          <div class="overflow-x-auto">
            <table class="w-full">
              <thead class="bg-gray-50">
                <tr>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Ticket ID
                  </th>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Subject
                  </th>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Status
                  </th>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Service Source
                  </th>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Booking Reference
                  </th>
                  <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Created At
                  </th>
                  <th class="px-6 py-3 text-center text-xs font-medium text-gray-500 uppercase tracking-wider">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody class="bg-white divide-y divide-gray-200">
                <tr v-for="ticket in tickets" :key="ticket.ticketId" class="hover:bg-gray-50">
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                    {{ ticket.ticketId }}
                  </td>
                  <td class="px-6 py-4 text-sm text-gray-900">
                    {{ ticket.subject }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap">
                    <span
                      :class="getStatusBadgeClass(ticket.status)"
                      class="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full"
                    >
                      {{ ticket.statusLabel }}
                    </span>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                    {{ ticket.externalServiceSource }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {{ ticket.externalBookingId }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {{ formatDate(ticket.createdAt) }}
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-center text-sm font-medium">
                    <button
                      @click="viewDetail(ticket.ticketId)"
                      class="text-blue-600 hover:text-blue-900 mr-3"
                    >
                      View
                    </button>
                    <button
                      v-if="canDelete(ticket)"
                      @click="deleteTicket(ticket)"
                      class="text-red-600 hover:text-red-900"
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Empty State -->
        <div v-else class="bg-white rounded-lg shadow-md p-8 text-center">
          <div class="text-6xl mb-4">🎫</div>
          <h3 class="text-xl font-semibold text-gray-700 mb-2">No Support Tickets Found</h3>
          <p class="text-gray-500 mb-6">
            {{ isCustomerRole ? 'You haven\'t created any support tickets yet' : 'No tickets match your filters' }}
          </p>
          <button
            v-if="isCustomerRole"
            @click="createTicket"
            class="bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
          >
            Create Your First Ticket
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
