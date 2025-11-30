import type { RentalVendor } from "./rentalVendor.interface";

export enum VehicleStatusEnum {
  Available = 'Available',
  InUse = 'InUse',
  Unavailable = 'Unavailable'
}

export enum TransmissionType {
  Manual = 'Manual',
  Automatic = 'Automatic'
}

export enum FuelType {
  Bensin = 'Bensin',
  Diesel = 'Diesel',
  Hybrid = 'Hybrid',
  Listrik = 'Listrik'
}

export enum BookingStatusType {
  Upcoming = 'Upcoming',
  Ongoing = 'Ongoing',
  Done = 'Done'
}

export enum VehicleType {
  Sedan = 'Sedan',
  SUV = 'SUV',
  MPV = 'MPV',
  Luxury = 'Luxury'
}

export interface Vehicle {
  id: string;
  rentalVendor: RentalVendor;
  type: VehicleType;
  brand: string;
  model: string;
  productionYear: number;
  location: string;
  licensePlate: string;
  capacity: number;
  transmission: TransmissionType;
  fuelType: FuelType;
  price: number;
  status: VehicleStatusEnum;
  createdAt: Date;
  updatedAt: Date;
}

export interface CreateVehicleRequest {
  rentalVendorId: string | null;
  type: VehicleType | null;
  brand: string;
  model: string;
  productionYear: number | null;
  location: string;
  licensePlate: string;
  capacity: number | null;
  transmission: TransmissionType | null;
  fuelType: FuelType | null;
  price: number | null;
}

export interface UpdateVehicleRequest {
  id: string;
  rentalVendorId: string | null;
  type: VehicleType | null;
  brand: string;
  model: string;
  productionYear: number | null;
  location: string;
  licensePlate: string;
  capacity: number | null;
  transmission: TransmissionType | null;
  fuelType: FuelType | null;
  price: number | null;
  status: VehicleStatusEnum | null;
}

export interface DeleteVehicleRequest {
  id: string;
}


export interface Vehicle {
  id: string;
  rentalVendorId: number;
  type: VehicleType;
  brand: string;
  model: string;
  productionYear: number;
  location: string;
  licensePlate: string;
  capacity: number;
  transmission: TransmissionType;
  fuelType: FuelType;
  price: number;
  status: VehicleStatusEnum;
  createdAt: Date;
  updatedAt: Date;
}



export interface DeleteVehicleRequest {
  id: string;
}
