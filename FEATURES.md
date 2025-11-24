# Accommodation Booking System - Backend

## Overview
Backend application untuk sistem pemesanan akomodasi yang mencakup manajemen property, room, booking, dan support ticket.

## Tech Stack
- **Framework:** Spring Boot 3.x
- **Language:** Java 17
- **Database:** PostgreSQL
- **Build Tool:** Gradle
- **Deployment:** Docker + Kubernetes

## Features

### 1. Property Management
Mengelola data property (hotel, villa, apartment, dll) dengan fitur:
- CRUD Property
- Manage Room Types dan Rooms
- Property Dashboard dengan statistik
- Income tracking

### 2. Accommodation Booking
Sistem pemesanan akomodasi dengan fitur:
- Create booking dengan validasi lengkap
- Update booking dengan perhitungan extra pay/refund
- Payment confirmation
- Cancel dan refund booking
- Auto status update berdasarkan check-in date
- Booking chart dan analytics

### 3. Support Ticket System ✨ **NEW**
Sistem bantuan internal untuk keluhan dan laporan dengan fitur:
- **Multi-service support:** Accommodation, Flight, Vehicle Rental, Insurance, Package
- **Three-tier communication:**
  - Support Ticket (main complaint/issue)
  - Ticket Messages (chat between user and admin/vendor)
  - Support Progress (timeline of resolution steps)
- **Role-based access control:**
  - Customer: Create ticket, view own tickets, send messages
  - Superadmin: Full access to all tickets
  - Vendors: Access tickets related to their service
- **Integration with booking services:** Auto-fetch booking details
- **Status management:** Open → In Progress → Closed
- **Soft delete** for tickets and progress

### 4. Accommodation Review System ✨ **NEW**
Sistem penilaian dan review akomodasi dengan fitur:
- **Multi-aspect rating system:**
  - Cleanliness (1-5 stars)
  - Accuracy (description vs reality) (1-5 stars)
  - Value (price vs quality) (1-5 stars)
  - Location (1-5 stars)
  - Overall Rating (auto-calculated average)
- **Smart validations:**
  - Only paid bookings (status = 1) can be reviewed
  - Checkout date must have passed
  - One review per booking (no duplicates)
- **Customer-centric features:**
  - View all reviews by property
  - View all reviews by customer
  - Optional comment/feedback
- **Property insights:**
  - Average rating calculation
  - Review count per property

## API Endpoints

### Property & Booking
- `GET /api/properties` - Get all properties
- `GET /api/properties/{id}` - Get property detail
- `POST /api/properties` - Create property
- `PUT /api/properties` - Update property
- `DELETE /api/properties/{id}` - Delete property
- `GET /api/bookings` - Get all bookings
- `GET /api/bookings/{id}` - Get booking detail
- `POST /api/bookings/create` - Create booking
- `PUT /api/bookings/update` - Update booking
- `POST /api/bookings/status/pay` - Pay booking
- `PUT /api/bookings/payment/confirm` - Confirm payment (from Bill service)
- `POST /api/bookings/status/cancel` - Cancel booking
- `POST /api/bookings/status/refund` - Refund booking

### Support Ticket
- `GET /api/support-tickets` - Get all tickets (with filters)
- `GET /api/support-tickets/{id}` - Get ticket detail
- `POST /api/support-tickets` - Create ticket
- `PATCH /api/support-tickets/{id}/status` - Update ticket status
- `DELETE /api/support-tickets/{id}` - Delete ticket
- `POST /api/support-tickets/{id}/progress` - Add progress
- `DELETE /api/support-tickets/{id}/progress/{progressId}` - Delete progress
- `POST /api/support-tickets/{id}/messages` - Add message
- `GET /api/support-tickets/{id}/messages` - Get messages

### Accommodation Review
- `GET /api/reviews/property/{propertyId}` - Get all reviews by property
- `GET /api/reviews/customer/{customerId}` - Get all reviews by customer
- `GET /api/reviews/{reviewId}` - Get review detail
- `POST /api/reviews` - Create review

For detailed API documentation, see:
- [SUPPORT_TICKET_API.md](SUPPORT_TICKET_API.md) - Complete Support Ticket API documentation
- [SUPPORT_TICKET_IMPLEMENTATION.md](SUPPORT_TICKET_IMPLEMENTATION.md) - Implementation details
- [ACCOMMODATION_REVIEW_API.md](ACCOMMODATION_REVIEW_API.md) - Complete Accommodation Review API documentation

## Project Structure
```
src/main/java/apap/ti/_5/accomodation_2306221352_be/
├── config/                 # Configuration classes
├── model/                  # Entity models
│   ├── Property.java
│   ├── RoomType.java
│   ├── Room.java
│   ├── AccommodationBooking.java
│   ├── AccommodationReview.java
│   ├── SupportTicket.java
│   ├── TicketMessage.java
│   └── SupportProgress.java
├── repository/             # JPA Repositories
├── restcontroller/         # REST Controllers
├── restservice/            # Service layer
│   ├── AccommodationBookingRestService.java
│   ├── AccommodationReviewRestService.java
│   ├── PropertyRestService.java
│   └── SupportTicketRestService.java
└── restdto/               # Data Transfer Objects
    ├── request/
    └── response/
```

## Database Schema

### Main Tables
- `property` - Property information
- `room_type` - Room types per property
- `room` - Individual rooms
- `accommodation_booking` - Booking records
- `accommodation_review` - Customer reviews and ratings
- `support_ticket` - Support tickets
- `ticket_message` - Messages in tickets
- `support_progress` - Progress timeline

## Running the Application

### Local Development
```bash
# Build
./gradlew build

# Run
./gradlew bootRun

# Run tests
./gradlew test

# Generate coverage report
./gradlew jacocoTestReport
```

### Docker
```bash
# Build image
docker build -t accomodation-be .

# Run container
docker run -p 8080:8080 accomodation-be
```

### Kubernetes Deployment
```bash
# Apply configurations
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/ingress.yaml
```

## Environment Variables
- `DATABASE_URL_PROD` - Database connection string
- `DATABASE_USERNAME_PROD` - Database username
- `DATABASE_PASSWORD_PROD` - Database password
- Other configurations in ConfigMap and Secret

## Business Rules

### Booking Rules
1. Check-in date cannot be in the past
2. Check-out must be after check-in (minimum 1 day)
3. Room must be available (no conflicts)
4. Room must not be under maintenance
5. Capacity cannot exceed room type capacity
6. Status auto-update based on check-in date
7. Payment confirmation updates property income

### Support Ticket Rules
1. Ticket can only be deleted if status is Open
2. Only ticket owner or superadmin can delete ticket
3. Cannot add progress to closed tickets
4. Progress auto-changes ticket status from Open to In Progress
5. Only progress creator can delete their progress
6. Vendors can only access tickets related to their service
7. Booking validation required when creating ticket

### Accommodation Review Rules
1. Only paid bookings (status = 1) can be reviewed
2. Checkout date must have passed before review
3. One review per booking (no duplicate reviews)
4. All ratings must be between 1-5 stars
5. Overall rating auto-calculated as average of 4 individual ratings
6. Comment is optional
7. Review is permanently linked to booking (one-to-one relationship)

## Testing
The application includes unit tests with JaCoCo coverage reporting:
- Run tests: `./gradlew test`
- View coverage: `build/jacocoHtml/index.html`

## CI/CD Pipeline
Automated deployment using GitLab CI/CD:
1. **Build:** Compile Java code with Gradle
2. **Docker Push:** Build and push Docker image
3. **Deploy:** Apply to Kubernetes cluster

## Contributors
- NPM: 2306221352
- Name: Faiza Kram Pribadi

## License
This project is for educational purposes (APAP - Universitas Indonesia)
