package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "accommodation_booking")
@SQLDelete(sql = "UPDATE accommodation_booking SET deleted_at = NOW() WHERE booking_id=?")
public class AccommodationBooking {

    @Id
    @Column(name = "booking_id")
    private UUID bookingID;

    @Column(name = "check_in_date", nullable = false)
    private LocalDateTime checkInDate;

    @Column(name = "check_out_date", nullable = false)
    private LocalDateTime checkOutDate;

    @Column(name = "total_days", nullable = false)
    private int totalDays;

    @Column(name = "total_price", nullable = false)
    private long totalPrice;

    // Status: 0=Waiting for Payment, 1=Payment Confirmed, 2=Cancelled, 3=Request Refund, 4=Done
    @Builder.Default
    @Column(name = "status", nullable = false)
    private int status = 0;

    @Column(name = "customer_id", nullable = false)
    private UUID customerID;

    @Column(name = "customer_name", nullable = false)
    private String customerName;

    @Column(name = "customer_email", nullable = false)
    private String customerEmail;

    @Column(name = "customer_phone", nullable = false)
    private String customerPhone;

    @Column(name = "is_breakfast", nullable = false)
    private boolean isBreakfast;

    @Builder.Default
    @Column(name = "refund")
    private long refund = 0;

    @Builder.Default
    @Column(name = "extra_pay")
    private long extraPay = 0;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    @JsonIgnore
    private Room room;

    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.bookingID == null) {
            this.bookingID = UUID.randomUUID();
        }
        this.createdDate = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}