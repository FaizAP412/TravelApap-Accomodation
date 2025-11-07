export interface RoomType {
  roomTypeID: string
  name: string
  price: number
  description: string
  capacity: number
  facility: string
  floor: number
  rooms: Room[]
}

export interface Room {
  roomID: string
  roomNumber: string
  status: number
  availabilityStatus: number
  maintenanceStart?: string
  maintenanceEnd?: string
}

export interface Property {
  propertyID: string
  propertyName: string
  type: number
  address: string
  province: number
  description: string
  totalRoom: number
  activeStatus: number
  income: number
  ownerName: string
  ownerID: string
  createdAt: string
  updatedAt: string
  listRoomType: RoomType[]
}

export interface PropertyRequest {
  propertyName: string
  type: number
  address: string
  province: number
  description: string
  ownerName: string
  ownerID: string
  roomTypes: CreateRoomTypeRequest[]
}

export interface AddRoomTypesRequest {
  propertyID: string
  roomTypes: CreateRoomTypeRequest[]
}

export interface CreateRoomTypeRequest {
  name: string
  price: number
  description: string
  capacity: number
  facility: string
  floor: number
  quantityRooms: number
}

export interface UpdateRoomTypeRequest {
  roomTypeID?: string
  name?: string
  price: number
  description: string
  capacity: number
  facility: string
}

export interface UpdatePropertyRequest {
  propertyID: string
  propertyName: string
  address: string
  description: string
  roomTypes: UpdateRoomTypeRequest[]
}

export interface PropertyFilter {
  name?: string
  type?: number | null
  status?: number | null
}

export interface BaseResponse<T> {
  status: number
  message: string
  timestamp: string
  data?: T
}