<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import supportTicketService from '@/services/supportticket.service'
import type { SupportTicketDetail, AddProgressRequest, AddMessageRequest } from '@/interfaces/supportticket.interface'
import { 
  getCurrentUser, 
  canUpdateTicketStatus, 
  canManageTicketProgress, 
  canDeleteProgress as canDeleteProgressRBAC 
} from '@/lib/rbac'
import { toast } from 'vue-sonner'

const route = useRoute()
const router = useRouter()
const currentUser = getCurrentUser()

const ticket = ref<SupportTicketDetail | null>(null)
const loading = ref(true)
const error = ref<string | null>(null)

// Update Status
const showStatusModal = ref(false)
const newStatus = ref<number>(0)
const statusNote = ref('')

// Add Progress
const showProgressForm = ref(false)
const progressText = ref('')

// Messages
const showMessagesSection = ref(true)
const activeMessageTab = ref<'all' | 'thread'>('all')
const newMessage = ref('')

const ticketId = computed(() => route.params.id as string)

const canUpdateStatus = computed(() => {
  if (!ticket.value || !currentUser) return false
  return canUpdateTicketStatus(ticket.value.externalServiceSource)
})

const canAddProgress = computed(() => {
  if (!ticket.value || !currentUser) return false
  return canManageTicketProgress(ticket.value.externalServiceSource, ticket.value.statusLabel)
})

const canDeleteProgressEntry = (progressUserId: string) => {
  if (!ticket.value || !currentUser) return false
  return canDeleteProgressRBAC(progressUserId, ticket.value.statusLabel)
}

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

const getMessageColor = (role: string) => {
  const roleUpper = role.toUpperCase()
  
  // Customer messages - light gray background
  if (roleUpper.includes('CUSTOMER')) return 'bg-gray-100 text-gray-800 border-l-4 border-gray-400'
  
  // Admin messages - blue background
  if (roleUpper.includes('ADMIN') || roleUpper.includes('SUPERADMIN')) return 'bg-blue-50 text-blue-900 border-l-4 border-blue-500'
  
  // Vendor messages - green background (Accommodation Owner, Flight Airline, etc.)
  return 'bg-green-50 text-green-900 border-l-4 border-green-500'
}

const getRoleColor = (role: string) => {
  if (role.toLowerCase().includes('customer')) return 'bg-gray-100 text-gray-700'
  if (role.toLowerCase().includes('admin')) return 'bg-blue-100 text-blue-700'
  return 'bg-green-100 text-green-700' // Vendor roles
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

const formatBookingKey = (key: string) => {
  // Convert camelCase or snake_case to Title Case
  return key
    .replace(/([A-Z])/g, ' $1') // Add space before capital letters
    .replace(/_/g, ' ') // Replace underscores with spaces
    .replace(/^./, (str) => str.toUpperCase()) // Capitalize first letter
    .trim()
}

const loadTicketDetail = async () => {
  loading.value = true
  error.value = null

  try {
    const result = await supportTicketService.getTicketDetail(ticketId.value)
    ticket.value = result
  } catch (err: any) {
    error.value = err.message || 'Failed to load ticket detail'
    console.error('Error loading ticket detail:', err)
  } finally {
    loading.value = false
  }
}

const updateStatus = async () => {
  if (!ticket.value || !currentUser) return

  try {
    await supportTicketService.updateTicketStatus(ticketId.value, {
      status: newStatus.value
    })

    showStatusModal.value = false
    statusNote.value = ''
    toast.success('Ticket status updated successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to update status')
  }
}

const addProgress = async () => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!progressText.value.trim()) {
    toast.error('Progress text is required')
    return
  }

  try {
    const request: AddProgressRequest = {
      userId: currentUser.id,
      userName: currentUser.name || currentUser.username,
      role: currentUser.roleName,
      text: progressText.value
    }

    await supportTicketService.addProgress(ticketId.value, request)
    
    progressText.value = ''
    showProgressForm.value = false
    toast.success('Progress added successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to add progress')
  }
}

const deleteProgress = async (progressId: string) => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!confirm('Are you sure you want to delete this progress?')) {
    return
  }

  try {
    await supportTicketService.deleteProgress(ticketId.value, progressId, currentUser.id)
    toast.success('Progress deleted successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to delete progress')
  }
}

const sendMessage = async () => {
  if (!currentUser) {
    toast.error('User not authenticated')
    return
  }

  if (!newMessage.value.trim()) {
    toast.error('Message text is required')
    return
  }

  try {
    const request: AddMessageRequest = {
      senderId: currentUser.id,
      senderName: currentUser.name || currentUser.username,
      senderRole: currentUser.roleName,
      messageBody: newMessage.value
    }

    await supportTicketService.addMessage(ticketId.value, request)
    
    newMessage.value = ''
    toast.success('Message sent successfully')
    loadTicketDetail()
  } catch (err: any) {
    toast.error(err.message || 'Failed to send message')
  }
}

onMounted(() => {
  if (!currentUser) {
    toast.error('Please log in to view ticket details')
    router.push('/login')
    return
  }
  loadTicketDetail()
})
</script>

<template>
  <div class="w-full min-h-screen bg-linear-to-br from-blue-50 to-indigo-100 flex flex-col">
    <div class="flex-1 pt-20 px-4 pb-12">
      <div class="max-w-5xl mx-auto">
        <!-- Back Button -->
        <button
          @click="router.push('/tickets')"
          class="mb-4 text-blue-600 hover:text-blue-800 flex items-center gap-2"
        >
          <svg class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7" />
          </svg>
          Back to Tickets
        </button>



        <!-- Loading State -->
        <div v-if="loading" class="bg-white rounded-lg shadow-md p-8 text-center">
          <p class="text-gray-600">Loading ticket detail...</p>
        </div>

        <!-- Error State -->
        <div v-else-if="error" class="bg-red-50 border border-red-200 rounded-lg p-4">
          <p class="text-red-600">{{ error }}</p>
        </div>

        <!-- Ticket Detail -->
        <div v-else-if="ticket" class="space-y-6">
          <!-- Ticket Header -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-start">
              <div>
                <h1 class="text-2xl font-bold text-gray-800 mb-2">{{ ticket.subject }}</h1>
                <p class="text-sm text-gray-500">{{ ticket.ticketId }}</p>
              </div>
              <div class="flex items-center gap-3">
                <span
                  :class="getStatusBadgeClass(ticket.status)"
                  class="px-3 py-1 inline-flex text-sm font-semibold rounded-full"
                >
                  {{ ticket.statusLabel }}
                </span>
                <button
                  v-if="canUpdateStatus"
                  @click="showStatusModal = true; newStatus = ticket.status"
                  class="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors text-sm"
                >
                  Update Status
                </button>
              </div>
            </div>
            <div class="mt-4 grid grid-cols-2 gap-4 text-sm">
              <div>
                <span class="text-gray-500">Service:</span>
                <span class="ml-2 font-medium">{{ ticket.externalServiceSource }}</span>
              </div>
              <div>
                <span class="text-gray-500">Booking Reference:</span>
                <span class="ml-2 font-medium">{{ ticket.externalBookingId }}</span>
              </div>
              <div>
                <span class="text-gray-500">Created By:</span>
                <span class="ml-2 font-medium">{{ ticket.userName }}</span>
              </div>
              <div>
                <span class="text-gray-500">Created At:</span>
                <span class="ml-2 font-medium">{{ formatDate(ticket.createdAt) }}</span>
              </div>
            </div>
          </div>

          <!-- Booking Info Section -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <h2 class="text-xl font-bold text-gray-800 mb-4">Booking Information</h2>
            <div v-if="ticket.bookingInfo" class="grid grid-cols-1 md:grid-cols-2 gap-3">
              <!-- Display booking info dynamically based on service source -->
              <div v-for="(value, key) in ticket.bookingInfo" :key="key" class="flex flex-col p-3 bg-gray-50 rounded-lg">
                <span class="text-xs text-gray-500 uppercase font-medium mb-1">{{ formatBookingKey(key) }}</span>
                <span class="text-sm font-semibold text-gray-800">{{ value }}</span>
              </div>
            </div>
            <div v-else-if="ticket.bookingInfoMessage" class="text-sm text-gray-600 p-4 bg-yellow-50 rounded-lg">
              {{ ticket.bookingInfoMessage }}
            </div>
            <div v-else class="text-sm text-gray-500 text-center py-4">
              No booking information available
            </div>
          </div>

          <!-- Progress Timeline -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-center mb-4">
              <h2 class="text-xl font-bold text-gray-800">Progress Timeline</h2>
              <button
                v-if="canAddProgress && !showProgressForm"
                @click="showProgressForm = true"
                class="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors text-sm"
              >
                Add Progress
              </button>
            </div>

            <!-- Add Progress Form -->
            <div v-if="showProgressForm" class="mb-4 p-4 bg-gray-50 rounded-lg">
              <textarea
                v-model="progressText"
                placeholder="Enter progress update..."
                class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-transparent"
                rows="3"
              />
              <div class="flex gap-2 mt-2">
                <button
                  @click="addProgress"
                  class="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition-colors text-sm"
                >
                  Submit
                </button>
                <button
                  @click="showProgressForm = false; progressText = ''"
                  class="bg-gray-300 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-400 transition-colors text-sm"
                >
                  Cancel
                </button>
              </div>
            </div>

            <!-- Progress List -->
            <div v-if="ticket.progressList && ticket.progressList.length > 0" class="space-y-3">
              <div
                v-for="progress in ticket.progressList"
                :key="progress.progressId"
                class="border-l-4 border-blue-500 pl-4 py-2"
              >
                <div class="flex justify-between items-start">
                  <div class="flex-1">
                    <p class="text-sm text-gray-800">{{ progress.text }}</p>
                    <div class="flex items-center gap-2 mt-1">
                      <span :class="getRoleColor(progress.role)" class="px-2 py-0.5 text-xs rounded">
                        {{ progress.role }}
                      </span>
                      <span class="text-xs text-gray-500">{{ progress.userName }}</span>
                      <span class="text-xs text-gray-400">{{ formatDate(progress.createdAt) }}</span>
                    </div>
                  </div>
                  <button
                    v-if="canDeleteProgressEntry(progress.userId)"
                    @click="deleteProgress(progress.progressId)"
                    class="text-red-600 hover:text-red-800 text-xs"
                  >
                    Delete
                  </button>
                </div>
              </div>
            </div>
            <div v-else class="text-sm text-gray-500">
              No progress updates yet
            </div>
          </div>

          <!-- Messages Section -->
          <div class="bg-white rounded-lg shadow-md p-6">
            <div class="flex justify-between items-center mb-4 cursor-pointer" @click="showMessagesSection = !showMessagesSection">
              <h2 class="text-xl font-bold text-gray-800">Messages</h2>
              <svg
                class="w-5 h-5 transition-transform"
                :class="{ 'rotate-180': !showMessagesSection }"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7" />
              </svg>
            </div>

            <div v-show="showMessagesSection">
              <!-- Message Tabs -->
              <div class="border-b border-gray-200 mb-4">
                <nav class="flex gap-4">
                  <button
                    @click="activeMessageTab = 'all'"
                    :class="activeMessageTab === 'all' 
                      ? 'border-b-2 border-blue-500 text-blue-600 font-semibold' 
                      : 'text-gray-500 hover:text-gray-700'"
                    class="py-2 px-4 transition-colors"
                  >
                    All Messages
                  </button>
                  <button
                    @click="activeMessageTab = 'thread'"
                    :class="activeMessageTab === 'thread' 
                      ? 'border-b-2 border-blue-500 text-blue-600 font-semibold' 
                      : 'text-gray-500 hover:text-gray-700'"
                    class="py-2 px-4 transition-colors"
                  >
                    Thread View
                  </button>
                </nav>
              </div>

              <!-- Tab Content: All Messages -->
              <div v-show="activeMessageTab === 'all'">
                <!-- Messages List -->
                <div class="space-y-3 mb-4 max-h-96 overflow-y-auto">
                  <div
                    v-for="message in ticket.messages"
                    :key="message.messageId"
                    :class="getMessageColor(message.senderRole)"
                    class="p-3 rounded-lg"
                  >
                    <div class="flex items-center gap-2 mb-1">
                      <span class="text-xs font-semibold">{{ message.senderName }}</span>
                      <span class="text-xs opacity-75">({{ message.senderRole }})</span>
                      <span class="text-xs opacity-60 ml-auto">{{ formatDate(message.createdAt) }}</span>
                    </div>
                    <p class="text-sm">{{ message.messageBody }}</p>
                  </div>
                  <div v-if="!ticket.messages || ticket.messages.length === 0" class="text-sm text-gray-500">
                    No messages yet
                  </div>
                </div>

                <!-- Send Message Form -->
                <div class="border-t pt-4">
                  <textarea
                    v-model="newMessage"
                    placeholder="Type your message..."
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    rows="3"
                  />
                  <button
                    @click="sendMessage"
                    class="mt-2 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                  >
                    Send Message
                  </button>
                </div>
              </div>

              <!-- Tab Content: Thread View -->
              <div v-show="activeMessageTab === 'thread'">
                <div class="space-y-4 mb-4 max-h-96 overflow-y-auto">
                  <!-- Group messages by sender -->
                  <div
                    v-for="message in ticket.messages"
                    :key="message.messageId"
                    :class="getMessageColor(message.senderRole)"
                    class="p-4 rounded-lg"
                  >
                    <div class="flex items-start gap-3">
                      <div class="flex-shrink-0 w-10 h-10 rounded-full bg-white flex items-center justify-center font-bold text-sm">
                        {{ message.senderName.charAt(0).toUpperCase() }}
                      </div>
                      <div class="flex-1">
                        <div class="flex items-center gap-2 mb-1">
                          <span class="text-sm font-semibold">{{ message.senderName }}</span>
                          <span class="text-xs opacity-75">({{ message.senderRole }})</span>
                          <span class="text-xs opacity-60 ml-auto">{{ formatDate(message.createdAt) }}</span>
                        </div>
                        <p class="text-sm">{{ message.messageBody }}</p>
                      </div>
                    </div>
                  </div>
                  <div v-if="!ticket.messages || ticket.messages.length === 0" class="text-sm text-gray-500 text-center py-8">
                    No messages in this thread yet
                  </div>
                </div>

                <!-- Send Message Form -->
                <div class="border-t pt-4">
                  <textarea
                    v-model="newMessage"
                    placeholder="Type your message..."
                    class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-transparent"
                    rows="3"
                  />
                  <button
                    @click="sendMessage"
                    class="mt-2 bg-blue-600 text-white px-6 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                  >
                    Send Message
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Update Status Modal -->
        <div
          v-if="showStatusModal"
          class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50"
          @click.self="showStatusModal = false"
        >
          <div class="bg-white rounded-lg p-6 max-w-md w-full mx-4">
            <h3 class="text-xl font-bold mb-4">Update Ticket Status</h3>
            <div class="space-y-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">New Status</label>
                <select
                  v-model="newStatus"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                >
                  <option :value="0">Open</option>
                  <option :value="1">In Progress</option>
                  <option :value="2">Closed</option>
                </select>
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Note (optional)</label>
                <textarea
                  v-model="statusNote"
                  class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500"
                  rows="3"
                  placeholder="Add a note about this status change..."
                />
              </div>
              <div class="flex gap-2">
                <button
                  @click="updateStatus"
                  class="flex-1 bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition-colors"
                >
                  Update
                </button>
                <button
                  @click="showStatusModal = false"
                  class="flex-1 bg-gray-300 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-400 transition-colors"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
