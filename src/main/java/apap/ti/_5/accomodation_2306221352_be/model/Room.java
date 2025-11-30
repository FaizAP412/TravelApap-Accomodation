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

/**
 * Entity class representing an individual room within a room type.
 * <p>
 * A Room is a specific bookable unit identified by a room number.
 * Each room belongs to a RoomType and can be booked by customers.
 * Rooms can be set for maintenance during specific periods.
 * </p>
 * 
 * <h2>Availability Status:</h2>
 * <ul>
 *   <li>0 - Not Available (booked or under maintenance)</li>
 *   <li>1 - Available for booking</li>
 * </ul>
 * 
 * <h2>Active Room Status:</h2>
 * <ul>
 *   <li>0 - Inactive (not in service)</li>
 *   <li>1 - Active (in service)</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see RoomType
 * @see AccommodationBooking
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room")
@SQLDelete(sql = "UPDATE room SET deleted_at = NOW() WHERE room_id=?")
public class Room {

    @Id
    @Column(name = "room_id")
    private UUID roomID;

    @Column(name = "room_number", nullable = false)
    private String roomNumber;

    @Column(name = "availability_status", nullable = false)
    private int availabilityStatus;

    @Column(name = "active_room", nullable = false)
    private int activeRoom;

    @Column(name = "maintenance_start")
    private LocalDateTime maintenanceStart;

    @Column(name = "maintenance_end")
    private LocalDateTime maintenanceEnd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_type_id", nullable = false)
    @JsonIgnore
    private RoomType roomType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (this.roomID == null) {
            this.roomID = UUID.randomUUID();
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.availabilityStatus = 1; // Set default availability status to available
        this.activeRoom = 1; // Set default active room status to active
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}