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
import { isAdmin, isAuthenticated, isRole, UserRole } from '@/lib/rbac'
import { toast } from 'vue-sonner/src/packages/index.js'
import { useAuthStore } from '@/stores/auth/auth.store'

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

router.beforeEach((to, _, next) => {

  // Check if the URL contains a token
  const token = to.query.token as string | undefined;
  const user = to.query.user as string | undefined;

  if (token) {
    localStorage.setItem('token', token);

    // Save the user in localStorage if it exists
    if (user) {
      const parsedUser = JSON.parse(decodeURIComponent(user));
      localStorage.setItem('user', JSON.stringify(parsedUser));
    }

    // Remove the token and user from the URL for security purposes
    const { token: _, user: __, ...queryWithoutTokenAndUser } = to.query;
    return next({ path: to.path, query: queryWithoutTokenAndUser, replace: true });
  }

  const publicPaths = new Set(['/', '/property']);
  const protectedPaths = ['/property/create', '/property/update', '/property/updateroom', '/bookings', '/reviews', '/maintenance', '/tickets'];
  const auth = isAuthenticated();

  // 🔒 Redirect unauthenticated users trying to access protected routes
  if (!auth && protectedPaths.some(p => to.path.startsWith(p)) && !publicPaths.has(to.path)) {
    toast.error('You need to login to access this page.');
    return next({ path: '/', replace: true });
  }

  // 🏠 Allow public routes
  if (publicPaths.has(to.path)) return next();

  // 👮 RBAC rules for Accommodation App
  const isOwnerOrAdmin = isAdmin() || isRole(UserRole.ACCOMMODATION_OWNER);
  
  // Property Management
  if (to.path === '/property/create' && !isOwnerOrAdmin) {
    toast.error('Only accommodation owners and administrators can create properties.');
    return next('/');
  }

  if ((to.path.startsWith('/property/update') || to.path.startsWith('/property/updateroom')) && !isOwnerOrAdmin) {
    toast.error('Only accommodation owners and administrators can manage properties.');
    return next('/');
  }

  // Bookings
  const editBookingRegex = /\/bookings\/[^/]+\/edit$/;
  if (to.path.startsWith('/bookings/create') && !isRole(UserRole.CUSTOMER)) {
    toast.error('Only customers can create bookings.');
    return next('/');
  }

  if (editBookingRegex.exec(to.path) && !isRole(UserRole.CUSTOMER)) {
    toast.error('Only customers can edit bookings.');
    return next('/');
  }

  if (to.path === '/bookings' && !auth) {
    toast.error('You need to login to view bookings.');
    return next('/');
  }

  // Reviews
  if (to.path.startsWith('/reviews/create') && !isRole(UserRole.CUSTOMER)) {
    toast.error('Only customers can create reviews.');
    return next('/');
  }

  if (to.path.startsWith('/reviews/property') && !auth) {
    toast.error('You need to login to view reviews.');
    return next('/');
  }

  if (to.path.startsWith('/reviews/customer') && !isRole(UserRole.CUSTOMER)) {
    toast.error('Only customers can view their reviews.');
    return next('/');
  }

  // Maintenance
  if (to.path.startsWith('/maintenance/create') && !isOwnerOrAdmin) {
    toast.error('Only accommodation owners and administrators can schedule maintenance.');
    return next('/');
  }

  // Support Tickets
  if (to.path.startsWith('/tickets') && !auth) {
    toast.error('You need to login to access support tickets.');
    return next('/');
  }

  // ✅ Default allow
  next();
});

export default router

