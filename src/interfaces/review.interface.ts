export interface AccommodationReview {
  reviewId: string
  accommodationBookingId: string
  customerId: string
  customerName: string
  propertyId: string
  propertyName: string
  overallRating: number
  cleanlinessRating: number
  locationRating: number
  accuracyRating: number
  valueRating: number
  comment: string
  createdAt: string
  updatedAt: string
}

export interface CreateReviewRequest {
  accommodationBookingId: string
  cleanlinessRating: number
  locationRating: number
  accuracyRating: number
  valueRating: number
  comment: string
}

export interface ReviewFilter {
  propertyId?: string
  customerId?: string
}

export interface BaseResponse<T> {
  status: number
  message: string
  timestamp: string
  data: T
}
