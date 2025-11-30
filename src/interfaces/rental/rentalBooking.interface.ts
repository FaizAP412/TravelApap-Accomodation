import type { Vehicle } from "./vehicle.interface";
import type { RentalAddOn } from "./rentalAddOn.interface";
import { TransmissionType } from "./vehicle.interface";
import type { Customer } from "./customer.interface";

export enum BookingStatusType {
  Upcoming = 'Upcoming',
  Ongoing = 'Ongoing',
  Done = 'Done'
}

export interface RentalBooking {
  id: string;
  customer: Customer
  vehicle: Vehicle;
  pickUpTime: Date;
  dropOffTime: Date;
  pickUpLocation: string;
  dropOffLocation: string;
  capacityNeeded: number;
  transmissionNeeded: TransmissionType;
  totalPrice: number;
  includeDriver: boolean;
  status: BookingStatusType;
  listOfAddOns: RentalAddOn[];
  createdAt: Date;
  updatedAt: Date;
}

export interface CreateRentalBookingRequest {
  vehicleId: string;
  customerId: string;
  pickUpTime: Date | null;
  dropOffTime: Date | null;
  pickUpLocation: string;
  dropOffLocation: string;
  capacityNeeded: number | null;
  transmissionNeeded: TransmissionType | null;
  includeDriver: boolean | null;
  totalPrice: number | null;
  addOnIds: string[];
}

export interface UpdateRentalBookingRequest {
  vehicleId: string;
  pickUpTime: Date | null;
  dropOffTime: Date | null;
  pickUpLocation: string;
  dropOffLocation: string;
  capacityNeeded: number | null;
  transmissionNeeded: TransmissionType | null;
  includeDriver: boolean | null;
  totalPrice: number | null;
}

export interface UpdateAddonsRentalBookingRequest {
  id: string;
  addOnIds: string[];
}

export interface UpdateStatusRentalBookingRequest {
  id: string;
  newStatus: BookingStatusType | null;
}

export interface DeleteRentalBookingRequest {
  id: string;
}
