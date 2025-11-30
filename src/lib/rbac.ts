
import type { CurrentUser } from '@/interfaces/auth.interface';
import { getLocalStorage, getAuthToken } from './auth';

export enum UserRole {
  SUPERADMIN = 'SUPERADMIN',
  ACCOMMODATION_OWNER = 'ACCOMODATION OWNER', // Match backend typo
  FLIGHT_AIRLINE = 'FLIGHT AIRLINE',
  CUSTOMER = 'CUSTOMER',
  INSURANCE_PROVIDER = 'INSURANCE PROVIDER',
  TOUR_PACKAGE_VENDOR = 'TOUR PACKAGE VENDOR',
  RENTAL_VENDOR = 'RENTAL VENDOR',
}
//
/**
 * Retrieves the current user from localStorage.
 * @returns The current user object or null if not found.
 */
export function getCurrentUser(): CurrentUser | null {
  const user = getLocalStorage<CurrentUser>('user');
  if (!user) {
    console.warn('⚠️ getCurrentUser: No user found in localStorage');
  } else if (!user.roleName) {
    console.warn('⚠️ getCurrentUser: User found but roleName is missing!', user);
  }
  return user;
}

/**
 * Checks if the user is authenticated.
 * @returns True if authenticated, false otherwise.
 */
export function isAuthenticated(): boolean {
  const token = getAuthToken();
  const user = getCurrentUser();
  return !!(token && user);
}

/**
 * Checks if the current user has admin role.
 * @returns True if the user is an admin, false otherwise.
 */
export function isAdmin(): boolean {
  const user = getCurrentUser();
  const role = user?.roleName;
  if (!role || typeof role !== 'string') return false;
  return String(role).toUpperCase() === UserRole.SUPERADMIN;
}

export function isRole(roleCheck:UserRole): boolean {
  const user = getCurrentUser();
  const role = user?.roleName;
  if (!role || typeof role !== 'string') {
    console.warn('⚠️ isRole check failed: role is', role, 'expected', roleCheck);
    return false;
  }
  const normalizedRole = String(role).toUpperCase().trim();
  const normalizedCheck = String(roleCheck).toUpperCase().trim();
  const result = normalizedRole === normalizedCheck;
  console.log('🔍 isRole check:', { 
    userRole: role, 
    normalizedRole,
    expectedRole: roleCheck,
    normalizedCheck,
    match: result 
  });
  return result;
}

/**
 * Checks if the current user is an Accommodation Owner.
 * @returns True if the user is an Accommodation Owner, false otherwise.
 */
export function isAccommodationOwner(): boolean {
  const user = getCurrentUser();
  const result = isRole(UserRole.ACCOMMODATION_OWNER);
  console.log('🏨 isAccommodationOwner check:', {
    userRole: user?.roleName,
    expectedRole: UserRole.ACCOMMODATION_OWNER,
    result
  });
  return result;
}

/**
 * Checks if the current user is a Customer.
 * @returns True if the user is a Customer, false otherwise.
 */
export function isCustomer(): boolean {
  return isRole(UserRole.CUSTOMER);
}

/**
 * Checks if the current user can manage a specific property.
 * Superadmin can manage any property. Accommodation Owner can only manage their own properties.
 * @param propertyOwnerId - The ID of the property owner
 * @returns True if the user can manage the property, false otherwise.
 */
export function canManageProperty(propertyOwnerId?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Superadmin can manage any property
  if (isAdmin()) return true;

  // Accommodation Owner can only manage their own properties
  if (isAccommodationOwner() && propertyOwnerId) {
    return user.id === propertyOwnerId;
  }

  return false;
}

/**
 * Checks if the current user can view a specific booking.
 * Superadmin can view any booking. 
 * Accommodation Owner can view bookings for their properties.
 * Customer can view their own bookings.
 * @param bookingCustomerId - The ID of the customer who made the booking
 * @param propertyOwnerId - The ID of the property owner (optional)
 * @returns True if the user can view the booking, false otherwise.
 */
export function canViewBooking(bookingCustomerId?: string, propertyOwnerId?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Superadmin can view any booking
  if (isAdmin()) return true;

  // Customer can view their own bookings
  if (isCustomer() && bookingCustomerId) {
    return user.id === bookingCustomerId;
  }

  // Accommodation Owner can view bookings for their properties
  if (isAccommodationOwner() && propertyOwnerId) {
    return user.id === propertyOwnerId;
  }

  return false;
}

/**
 * Checks if the current user can create/edit booking.
 * Only customers can create or edit bookings.
 * @param bookingCustomerId - The ID of the customer who made the booking (for edit)
 * @returns True if the user can create/edit booking, false otherwise.
 */
export function canManageBooking(bookingCustomerId?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Only customers can manage bookings
  if (!isCustomer()) return false;

  // For edit: customer can only edit their own bookings
  if (bookingCustomerId) {
    return user.id === bookingCustomerId;
  }

  // For create: any authenticated customer can create
  return true;
}

/**
 * Checks if the current user can create a review.
 * Only customers can create reviews.
 * @returns True if the user can create review, false otherwise.
 */
export function canCreateReview(): boolean {
  return isCustomer();
}

/** Checks if the current user can access a specific profile.
 * @param profileId - The ID of the profile to check access for.
 * @returns True if the user can access the profile, false otherwise.
 */
export function canAccessProfile(profileId: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  if (isAdmin()) return true; // Admin can access any profile

  // Regular users can only access their own profile
  return user.id === profileId;
}

/**
 * Checks if the current user is a vendor (any type of vendor).
 * @returns True if the user is a vendor, false otherwise.
 */
export function isVendor(): boolean {
  return isAccommodationOwner() || 
         isRole(UserRole.FLIGHT_AIRLINE) || 
         isRole(UserRole.RENTAL_VENDOR) || 
         isRole(UserRole.INSURANCE_PROVIDER) || 
         isRole(UserRole.TOUR_PACKAGE_VENDOR);
}

/**
 * Checks if the current user can view a support ticket.
 * - Superadmin can view all tickets
 * - Customer can view their own tickets
 * - Vendor can view tickets related to their service
 * @param ticketCustomerId - The ID of the customer who created the ticket
 * @param ticketServiceSource - The service source (ACCOMMODATION, FLIGHT, RENTAL, INSURANCE, TOUR_PACKAGE)
 * @returns True if the user can view the ticket, false otherwise.
 */
export function canViewSupportTicket(ticketCustomerId?: string, ticketServiceSource?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Superadmin can view all tickets
  if (isAdmin()) return true;

  // Customer can view their own tickets
  if (isCustomer() && ticketCustomerId) {
    return user.id === ticketCustomerId;
  }

  // Vendor can view tickets related to their service
  if (ticketServiceSource) {
    const source = ticketServiceSource.toUpperCase();
    if (source === 'ACCOMMODATION' && isAccommodationOwner()) return true;
    if (source === 'FLIGHT' && isRole(UserRole.FLIGHT_AIRLINE)) return true;
    if ((source === 'VEHICLE RENTAL' || source === 'RENTAL') && isRole(UserRole.RENTAL_VENDOR)) return true;
    if (source === 'INSURANCE' && isRole(UserRole.INSURANCE_PROVIDER)) return true;
    if ((source === 'PACKAGE' || source === 'TOUR_PACKAGE') && isRole(UserRole.TOUR_PACKAGE_VENDOR)) return true;
  }

  return false;
}

/**
 * Checks if the current user can update support ticket status.
 * Only Superadmin and relevant vendors can update status.
 * @param ticketServiceSource - The service source (ACCOMMODATION, FLIGHT, VEHICLE RENTAL, INSURANCE, PACKAGE)
 * @returns True if the user can update status, false otherwise.
 */
export function canUpdateTicketStatus(ticketServiceSource?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Superadmin can update any ticket
  if (isAdmin()) return true;

  // Vendor can update tickets related to their service
  if (ticketServiceSource) {
    const source = ticketServiceSource.toUpperCase();
    if (source === 'ACCOMMODATION' && isAccommodationOwner()) return true;
    if (source === 'FLIGHT' && isRole(UserRole.FLIGHT_AIRLINE)) return true;
    if ((source === 'VEHICLE RENTAL' || source === 'RENTAL') && isRole(UserRole.RENTAL_VENDOR)) return true;
    if (source === 'INSURANCE' && isRole(UserRole.INSURANCE_PROVIDER)) return true;
    if ((source === 'PACKAGE' || source === 'TOUR_PACKAGE') && isRole(UserRole.TOUR_PACKAGE_VENDOR)) return true;
  }

  return false;
}

/**
 * Checks if the current user can delete a support ticket.
 * Only Superadmin and the ticket creator (Customer) can delete tickets.
 * Tickets can only be deleted if status is OPEN.
 * @param ticketCustomerId - The ID of the customer who created the ticket
 * @param ticketStatus - The current status of the ticket
 * @returns True if the user can delete the ticket, false otherwise.
 */
export function canDeleteSupportTicket(ticketCustomerId?: string, ticketStatus?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Only OPEN tickets can be deleted
  if (ticketStatus && ticketStatus.toUpperCase() !== 'OPEN') return false;

  // Superadmin can delete any ticket
  if (isAdmin()) return true;

  // Customer can delete their own tickets
  if (isCustomer() && ticketCustomerId) {
    return user.id === ticketCustomerId;
  }

  return false;
}

/**
 * Checks if the current user can add/delete progress on a support ticket.
 * Only Superadmin and relevant vendors can manage progress.
 * @param ticketServiceSource - The service source (ACCOMMODATION, FLIGHT, RENTAL, INSURANCE, TOUR_PACKAGE)
 * @param ticketStatus - The current status of the ticket (can't add/delete if CLOSED)
 * @returns True if the user can manage progress, false otherwise.
 */
export function canManageTicketProgress(ticketServiceSource?: string, ticketStatus?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Can't manage progress on closed tickets
  if (ticketStatus && ticketStatus.toUpperCase() === 'CLOSED') return false;

  // Superadmin can manage progress on any ticket
  if (isAdmin()) return true;

  // Vendor can manage progress on tickets related to their service
  if (ticketServiceSource) {
    const source = ticketServiceSource.toUpperCase();
    if (source === 'ACCOMMODATION' && isAccommodationOwner()) return true;
    if (source === 'FLIGHT' && isRole(UserRole.FLIGHT_AIRLINE)) return true;
    if ((source === 'VEHICLE RENTAL' || source === 'RENTAL') && isRole(UserRole.RENTAL_VENDOR)) return true;
    if (source === 'INSURANCE' && isRole(UserRole.INSURANCE_PROVIDER)) return true;
    if ((source === 'PACKAGE' || source === 'TOUR_PACKAGE') && isRole(UserRole.TOUR_PACKAGE_VENDOR)) return true;
  }

  return false;
}

/**
 * Checks if the current user can delete a specific progress entry.
 * Only the creator of the progress or Superadmin can delete it.
 * @param progressCreatorId - The ID of the user who created the progress
 * @param ticketStatus - The current status of the ticket
 * @returns True if the user can delete the progress, false otherwise.
 */
export function canDeleteProgress(progressCreatorId?: string, ticketStatus?: string): boolean {
  const user = getCurrentUser();
  if (!user) return false;

  // Can't delete progress on closed tickets
  if (ticketStatus && ticketStatus.toUpperCase() === 'CLOSED') return false;

  // Superadmin can delete any progress
  if (isAdmin()) return true;

  // User can delete their own progress
  if (progressCreatorId) {
    return user.id === progressCreatorId;
  }

  return false;
}
