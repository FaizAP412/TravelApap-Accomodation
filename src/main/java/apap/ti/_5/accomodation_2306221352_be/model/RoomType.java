package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Entity class representing a room type within a property.
 * <p>
 * A RoomType defines the category of rooms with shared characteristics
 * such as price, capacity, facilities, and floor level. Each property
 * can have multiple room types (e.g., Standard, Deluxe, Suite).
 * </p>
 * 
 * <h2>Example Room Types:</h2>
 * <ul>
 *   <li>Standard Room - Basic amenities</li>
 *   <li>Deluxe Room - Enhanced comfort and city view</li>
 *   <li>Suite Room - Separate living area</li>
 *   <li>Presidential Suite - Premium luxury accommodation</li>
 * </ul>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see Property
 * @see Room
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "room_type")
@SQLDelete(sql = "UPDATE room_type SET deleted_at = NOW() WHERE room_type_id=?")
public class RoomType {

    @Id
    @Column(name = "room_type_id")
    private UUID roomTypeID;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false)
    private long price;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @Column(name = "facility")
    private String facility;

    @Column(name = "floor", nullable = false)
    private int floor;

    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Room> listRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    @JsonIgnore
    private Property property;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (this.roomTypeID == null) {
            this.roomTypeID = UUID.randomUUID();
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
