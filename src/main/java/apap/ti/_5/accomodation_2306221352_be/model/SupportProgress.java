package apap.ti._5.accomodation_2306221352_be.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity class representing a progress entry in a support ticket.
 * <p>
 * Progress entries track status changes, actions taken, and updates
 * made to a support ticket. Each entry records who made the change
 * and what action was performed.
 * </p>
 * 
 * <h2>Common Progress Actions:</h2>
 * <ul>
 *   <li>Ticket opened</li>
 *   <li>Status changed to In Progress</li>
 *   <li>Assigned to support agent</li>
 *   <li>Resolution provided</li>
 *   <li>Ticket closed</li>
 * </ul>
 * 
 * <p>
 * This entity uses soft delete - records are not physically removed
 * but marked with a deleted_at timestamp.
 * </p>
 * 
 * @author APAP Team 5
 * @version 1.0.0
 * @see SupportTicket
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "support_progress")
@SQLDelete(sql = "UPDATE support_progress SET deleted_at = NOW() WHERE progress_id=?")
@Where(clause = "deleted_at IS NULL")
public class SupportProgress {

    /**
     * Unique identifier for the progress entry (UUID).
     */
    @Id
    @Column(name = "progress_id")
    private UUID progressId;

    /**
     * The support ticket this progress entry belongs to.
     * Lazy-loaded to optimize performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    @JsonIgnore
    private SupportTicket supportTicket;

    /**
     * Description text of the progress update or action taken.
     * Stored as TEXT type for longer content.
     */
    @Column(name = "text", columnDefinition = "TEXT", nullable = false)
    private String text;

    /**
     * Role of the user who made this progress entry.
     * E.g., "ADMIN", "CUSTOMER", "SUPPORT_AGENT".
     */
    @Column(name = "role", nullable = false)
    private String role;

    /**
     * The ID of the user who created this progress entry.
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * The name of the user who created this progress entry.
     */
    @Column(name = "user_name", nullable = false)
    private String userName;

    /**
     * Timestamp when the progress entry was created.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Timestamp when the progress entry was soft-deleted.
     * NULL if the entry is active.
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * Lifecycle callback invoked before persisting a new progress entry.
     * Generates UUID and sets creation timestamp.
     */
    @PrePersist
    protected void onCreate() {
        this.progressId = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
    }
}
