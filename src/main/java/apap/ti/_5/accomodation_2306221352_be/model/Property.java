package apap.ti._5.accomodation_2306221352_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "property")
@SQLDelete(sql = "UPDATE property SET deleted_at = NOW() WHERE property_id=?")
public class Property {

    @Id
    @Column(name = "property_id")
    private UUID propertyID;

    @Column(name = "property_name", nullable = false)
    private String propertyName;

    @Column(name = "type", nullable = false)
    private int type;

    @Column(name = "address", nullable = false)
    private String address;

    @Column(name = "province", nullable = false)
    private int province;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "total_room", nullable = false)
    private int totalRoom;

    @Column(name = "active_status", nullable = false)
    private int activeStatus;

    @Builder.Default
    @Column(name = "income", nullable = false)
    private int income = 0;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoomType> listRoomType;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerID;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        if (this.propertyID == null) {
            this.propertyID = UUID.randomUUID();
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}