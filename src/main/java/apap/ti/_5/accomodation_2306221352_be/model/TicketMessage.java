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
 * Entity class representing a message in a support ticket conversation.
 * <p>
 * Messages allow customers and support agents to communicate
 * within a ticket thread. Each message tracks the sender information
 * and their role.
 * </p>
 * 
 * <h2>Sender Roles:</h2>
 * <ul>
 *   <li>CUSTOMER - The user who created the ticket</li>
 *   <li>ADMIN - System administrator</li>
 *   <li>SUPPORT_AGENT - Support team member</li>
 * </ul>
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
@Table(name = "ticket_message")
public class TicketMessage {

    /**
     * Unique identifier for the message (UUID).
     */
    @Id
    @Column(name = "message_id")
    private UUID messageId;

    /**
     * The support ticket this message belongs to.
     * Lazy-loaded to optimize performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    @JsonIgnore
    private SupportTicket supportTicket;

    /**
     * The ID of the user who sent this message.
     */
    @Column(name = "sender_id", nullable = false)
    private UUID senderId;

    /**
     * The name of the user who sent this message.
     */
    @Column(name = "sender_name", nullable = false)
    private String senderName;

    /**
     * Role of the message sender.
     * E.g., "CUSTOMER", "ADMIN", "SUPPORT_AGENT".
     */
    @Column(name = "sender_role", nullable = false)
    private String senderRole;

    /**
     * The content of the message.
     * Stored as TEXT type for longer messages.
     */
    @Column(name = "message_body", columnDefinition = "TEXT", nullable = false)
    private String messageBody;

    /**
     * Timestamp when the message was sent.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Lifecycle callback invoked before persisting a new message.
     * Generates UUID and sets creation timestamp.
     */
    @PrePersist
    protected void onCreate() {
        this.messageId = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
    }
}
