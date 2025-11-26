<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import supportTicketService from '@/services/supportticket.service'
import type { SupportTicket } from '@/interfaces/supportticket.interface'

const router = useRouter()

const tickets = ref<SupportTicket[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

// User info - temporary input until auth store is implemented
const currentUserId = ref<string>('')
const currentUserRole = ref<string>('Customer')

// Filters
const filterStatus = ref<number | undefined>(undefined)
const filterServiceSource = ref<string>('')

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
    // Customer only sees own tickets
    const userId = currentUserRole.value === 'Customer' ? currentUserId.value : undefined
    
    const result = await supportTicketService.getAllTickets(
      userId,
      filterStatus.value,
      filterServiceSource.value,
      currentUserRole.value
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
  if (!confirm(`Are you sure you want to delete ticket "${ticket.subject}"?`)) {
    return
  }

  if (ticket.status !== 0) {
    alert('Only tickets with Open status can be deleted')
    return
  }

  try {
    await supportTicketService.deleteTicket(
      ticket.ticketId,
      currentUserId.value,
      currentUserRole.value
    )
    
    // Reload tickets
    loadTickets()
  } catch (err: any) {
    alert(err.message || 'Failed to delete ticket')
  }
}

const canDeleteTicket = (ticket: SupportTicket) => {
  // Superadmin or ticket owner can delete if status is Open
  const isOwner = ticket.userId === currentUserId.value
  const isSuperadmin = currentUserRole.value === 'Superadmin'
  const isOpen = ticket.status === 0
  
  return (isOwner || isSuperadmin) && isOpen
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
          <h1 class="text-3xl font-bold text-gray-800">Support Tickets</h1>
          <button
            v-if="currentUserRole === 'Customer'"
            @click="createTicket"
            class="bg-blue-600 text-white px-6 py-3 rounded-lg hover:bg-blue-700 transition-colors font-semibold flex items-center gap-2"
          >
            <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 4v16m8-8H4" />
            </svg>
            Create Ticket
          </button>
        </div>

        <!-- User Info (Temporary) -->
        <div class="bg-white rounded-lg shadow-md p-4 mb-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label for="listUserId" class="block text-sm font-medium text-gray-700 mb-2">User ID</label>
              <input
                id="listUserId"
                v-model="currentUserId"
                type="text"
                placeholder="Enter your user ID"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              />
            </div>
            <div>
              <label for="listUserRole" class="block text-sm font-medium text-gray-700 mb-2">User Role</label>
              <select
                id="listUserRole"
                v-model="currentUserRole"
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              >
                <option value="Customer">Customer</option>
                <option value="Superadmin">Superadmin</option>
                <option value="Accommodation Owner">Accommodation Owner</option>
                <option value="Flight Provider">Flight Provider</option>
                <option value="Rental Provider">Rental Provider</option>
                <option value="Insurance Provider">Insurance Provider</option>
                <option value="Package Provider">Package Provider</option>
              </select>
            </div>
          </div>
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
                      v-if="canDeleteTicket(ticket)"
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
          <p class="text-gray-500">No support tickets found</p>
          <button
            v-if="currentUserRole === 'Customer'"
            @click="createTicket"
            class="mt-4 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
          >
            Create Your First Ticket
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
