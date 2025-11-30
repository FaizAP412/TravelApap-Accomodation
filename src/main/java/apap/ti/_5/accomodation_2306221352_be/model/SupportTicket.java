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

/**
 * Entity class representing a support ticket.
 * <p>
 * Support tickets allow users to request assistance for bookings
 * from various external services (Accommodation, Flight, Vehicle Rental,
 * Insurance, Package). Each ticket can have multiple messages and progress entries.
 * </p>
 * 
 * <h2>Ticket Status Codes:</h2>
 * <ul>
 *   <li>0 - Open (New ticket, awaiting response)</li>
 *   <li>1 - In Progress (Being handled by support team)</li>
 *   <li>2 - Closed (Resolved or no further action needed)</li>
 * </ul>
 * 
 * <h2>Supported External Services:</h2>
 * <ul>
 *   <li>Accommodation</li>
 *   <li>Flight</li>
 *   <li>Vehicle Rental</li>
 *   <li>Insurance</li>
 *   <li>Package</li>
 * </ul>
 * 
 * <p>
 * This entity uses soft delete - records are not physically removed
 * but marked with a deleted_at timestamp.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see TicketMessage
 * @see SupportProgress
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "support_ticket")
@SQLDelete(sql = "UPDATE support_ticket SET deleted_at = NOW() WHERE ticket_id=?")
@Where(clause = "deleted_at IS NULL")
public class SupportTicket {

    /**
     * Unique identifier for the support ticket (UUID).
     */
    @Id
    @Column(name = "ticket_id")
    private UUID ticketId;

    /**
     * The ID of the user who created the ticket.
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * The name of the user who created the ticket.
     */
    @Column(name = "user_name", nullable = false)
    private String userName;

    /**
     * Brief subject/title of the support ticket.
     * Maximum length: 500 characters.
     */
    @Column(name = "subject", nullable = false, length = 500)
    private String subject;

    /**
     * Detailed description of the issue or request.
     * Stored as TEXT type for longer content.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Current status of the ticket.
     * <ul>
     *   <li>0 - Open</li>
     *   <li>1 - In Progress</li>
     *   <li>2 - Closed</li>
     * </ul>
     */
    @Builder.Default
    @Column(name = "status", nullable = false)
    private int status = 0;

    /**
     * The external service source related to the ticket.
     * Values: Accommodation, Flight, Vehicle Rental, Insurance, Package.
     */
    @Column(name = "external_service_source", nullable = false)
    private String externalServiceSource;

    /**
     * The booking ID from the external service.
     * Used to reference the original booking in the source system.
     */
    @Column(name = "external_booking_id", nullable = false)
    private String externalBookingId;

    /**
     * List of messages exchanged in this ticket.
     * Cascade all operations and remove orphans when parent is deleted.
     */
    @OneToMany(mappedBy = "supportTicket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TicketMessage> messages;

    /**
     * List of progress entries tracking ticket handling stages.
     * Cascade all operations and remove orphans when parent is deleted.
     */
    @OneToMany(mappedBy = "supportTicket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SupportProgress> progressList;

    /**
     * Timestamp when the ticket was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the ticket was last updated.
     */
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Timestamp when the ticket was soft-deleted.
     * NULL if the ticket is active.
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * Lifecycle callback invoked before persisting a new ticket.
     * Generates UUID and sets creation/update timestamps.
     */
    @PrePersist
    protected void onCreate() {
        this.ticketId = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Lifecycle callback invoked before updating an existing ticket.
     * Updates the updatedAt timestamp.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
