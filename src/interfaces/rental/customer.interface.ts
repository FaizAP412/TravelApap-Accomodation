export interface Customer {
  id: string;
  username: string;
  roleName: string;
  name: string;
  email: string;
  gender?: boolean;
  createdAt?: Date;
  updatedAt?: Date;
  isDeleted?: boolean;
  saldo?: number | null;
}
