package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity class representing an accommodation booking.
 * <p>
 * A Booking records a customer's reservation for a specific room
 * during a defined check-in and check-out period. It tracks payment status,
 * breakfast inclusion, and any refunds or extra payments.
 * </p>
 * 
 * <h2>Booking Status Codes:</h2>
 * <ul>
 *   <li>0 - Waiting for Payment</li>
 *   <li>1 - Payment Confirmed</li>
 *   <li>2 - Cancelled</li>
 *   <li>3 - Request Refund</li>
 *   <li>4 - Done (Completed)</li>
 * </ul>
 * 
 * <h2>Price Calculation:</h2>
 * <p>
 * Total price = (Room type price × Total days) + Breakfast fee (if applicable) + Extra pay - Refund
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see Room
 * @see AccommodationReview
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "accommodation_booking")
public class AccommodationBooking {

    /**
     * Unique identifier for the booking (UUID).
     */
    @Id
    @Column(name = "booking_id")
    private UUID bookingID;

    /**
     * The date and time when guest checks in.
     */
    @Column(name = "check_in_date", nullable = false)
    private LocalDateTime checkInDate;

    /**
     * The date and time when guest checks out.
     */
    @Column(name = "check_out_date", nullable = false)
    private LocalDateTime checkOutDate;

    /**
     * Total number of days for the stay.
     */
    @Column(name = "total_days", nullable = false)
    private int totalDays;

    /**
     * Total price for the booking in IDR.
     * Calculated as: (Room price × Days) + Breakfast + Extra Pay - Refund
     */
    @Column(name = "total_price", nullable = false)
    private long totalPrice;

    /**
     * Booking status code.
     * <ul>
     *   <li>0 - Waiting for Payment</li>
     *   <li>1 - Payment Confirmed</li>
     *   <li>2 - Cancelled</li>
     *   <li>3 - Request Refund</li>
     *   <li>4 - Done (Completed)</li>
     * </ul>
     */
    @Builder.Default
    @Column(name = "status", nullable = false)
    private int status = 0;

    /**
     * Unique identifier of the customer making the booking.
     */
    @Column(name = "customer_id", nullable = false)
    private UUID customerID;

    /**
     * Full name of the customer.
     */
    @Column(name = "customer_name", nullable = false)
    private String customerName;

    /**
     * Email address of the customer.
     */
    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    /**
     * Phone number of the customer.
     */
    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    /**
     * Indicates whether breakfast is included in the booking.
     */
    @Column(name = "is_breakfast", nullable = false)
    private boolean isBreakfast;

    /**
     * Refund amount in IDR (default 0).
     */
    @Builder.Default
    @Column(name = "refund")
    private long refund = 0;

    /**
     * Extra payment amount in IDR (default 0).
     * Applied for additional services or upgrades.
     */
    @Builder.Default
    @Column(name = "extra_pay")
    private long extraPay = 0;

    /**
     * Number of guests for this booking.
     */
    @Column(name = "capacity", nullable = false)
    private int capacity;

    /**
     * The room associated with this booking.
     * Lazy-loaded to optimize performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    @JsonIgnore
    private Room room;

    /**
     * Timestamp when the booking was created.
     */
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    /**
     * Timestamp when the booking was last updated.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Lifecycle callback invoked before persisting a new booking.
     * Generates UUID and sets creation/update timestamps.
     */
    @PrePersist
    protected void onCreate() {
        if (this.bookingID == null) {
            this.bookingID = UUID.randomUUID();
        }
        this.createdDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Lifecycle callback invoked before updating an existing booking.
     * Updates the updatedAt timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}