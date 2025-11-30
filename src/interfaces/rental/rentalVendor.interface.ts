export interface RentalVendor {
  id: string;
  name: string;
  email: string;
  phone: string;
  listOfLocations: string[];
  createdAt: Date;
  updatedAt: Date;
  deletedAt: Date | null;
}

export interface AddRentalVendorRequest {
  username: string;
  password: string;
  name: string;
  email: string;
  gender: boolean;
  phone: string;
  listOfLocations: string[];
}
