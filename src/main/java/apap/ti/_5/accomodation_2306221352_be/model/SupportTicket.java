package apap.ti._5.accomodation_2306221352_be.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "support_ticket")
@SQLDelete(sql = "UPDATE support_ticket SET deleted_at = NOW() WHERE ticket_id=?")
@Where(clause = "deleted_at IS NULL")
public class SupportTicket {

    @Id
    @Column(name = "ticket_id")
    private UUID ticketId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column(name = "subject", nullable = false, length = 500)
    private String subject;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Status: 0=Open, 1=In Progress, 2=Closed
    @Builder.Default
    @Column(name = "status", nullable = false)
    private int status = 0;

    // Service Source: Accommodation, Flight, Vehicle Rental, Insurance, Package
    @Column(name = "external_service_source", nullable = false)
    private String externalServiceSource;

    @Column(name = "external_booking_id", nullable = false)
    private String externalBookingId;

    @OneToMany(mappedBy = "supportTicket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TicketMessage> messages;

    @OneToMany(mappedBy = "supportTicket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupportProgress> progressList;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        this.ticketId = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
