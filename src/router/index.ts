import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import PropertyView from '../views/property/PropertyView.vue'
import DetailProperty from '@/views/property/DetailProperty.vue'
import CreateProperty from '@/views/property/CreateProperty.vue'
import UpdateProperty from '@/views/property/UpdateProperty.vue'
import AddRoomType from '@/views/property/AddRoomType.vue'
import AccomodationBookingView from '@/views/accomodationbooking/AccomodationBookingView.vue'
import BookingDetailView from '@/views/accomodationbooking/BookingDetailView.vue'
import CreateBookingView from '@/views/accomodationbooking/CreateBookingView.vue'
import EditBookingView from '@/views/accomodationbooking/EditBookingView.vue'
import RevenueChartView from '@/views/accomodationbooking/RevenueChartView.vue'
import PropertyReviewsView from '@/views/review/PropertyReviewsView.vue'
import CustomerReviewsView from '@/views/review/CustomerReviewsView.vue'
import CreateReviewView from '@/views/review/CreateReviewView.vue'
import CreateMaintenanceView from '@/views/maintenance/CreateMaintenanceView.vue'
import SupportTicketListView from '@/views/supportticket/SupportTicketListView.vue'
import SupportTicketDetailView from '@/views/supportticket/SupportTicketDetailView.vue'
import CreateSupportTicketView from '@/views/supportticket/CreateSupportTicketView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },
    {
      path: '/property/',
      name: 'property',
      component: PropertyView,
    },
    {
      path: '/property/:id',
      name: 'property-detail',
      component: DetailProperty,
    },
    {
      path: '/property/create',
      name: 'property-create',
      component: CreateProperty,
    },
    {
      path: '/property/update/:id',
      name: 'property-update',
      component: UpdateProperty,
    },
    {
      path: '/property/updateroom/:id',
      name: 'property-update-room',
      component: AddRoomType,
    },
    {
      path: '/bookings/create/:roomId?',
      name: 'accomodation-booking-create',
      component: CreateBookingView,
    },
    {
      path: '/bookings/',
      name: 'accomodation-booking',
      component: AccomodationBookingView,
    },
    {
      path: '/bookings/:id',
      name: 'accomodation-booking-detail',
      component: BookingDetailView,
    },
    {
      path: '/bookings/:id/edit',
      name: 'accomodation-booking-edit',
      component: EditBookingView,
    },
    {
      path: '/bookings/revenue/chart',
      name: 'accomodation-booking-revenue-chart',
      component: RevenueChartView,
    },
    // Review Routes
    {
      path: '/reviews/property/:propertyId',
      name: 'property-reviews',
      component: PropertyReviewsView,
    },
    {
      path: '/reviews/customer/:customerId',
      name: 'customer-reviews',
      component: CustomerReviewsView,
    },
    {
      path: '/reviews/create/:bookingId',
      name: 'create-review',
      component: CreateReviewView,
    },
    // Maintenance Routes
    {
      path: '/maintenance/create/:roomId',
      name: 'create-maintenance',
      component: CreateMaintenanceView,
    },
    // Support Ticket Routes
    {
      path: '/tickets',
      name: 'support-tickets',
      component: SupportTicketListView,
    },
    {
      path: '/tickets/:id',
      name: 'support-ticket-detail',
      component: SupportTicketDetailView,
    },
    {
      path: '/tickets/create',
      name: 'create-support-ticket',
      component: CreateSupportTicketView,
    },
  ],
})

export default router
