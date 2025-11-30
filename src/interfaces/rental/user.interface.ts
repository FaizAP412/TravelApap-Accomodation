export interface EndUser {
  id: string;
  username: string;
  roleName: string;
  name: string;
  email: string;
  gender: boolean;
  createdAt: Date;
  updatedAt: Date;
  isDeleted: boolean;
  saldo: number | null;
}

export interface AddEndUserRequest {
  username: string;
  password: string;
  roleName: string;
  name: string;
  email: string;
  gender: boolean;
}

export interface UpdateEndUserRequest {
  id: string;
  username: string;
  password?: string;
  name: string;
  email: string;
  gender: boolean;
  saldo?: number;
}

export interface CurrentUser {
  id: string;
  name: string;
  username: string;
  email: string;
  roleName: string;
  nickname: string
}
