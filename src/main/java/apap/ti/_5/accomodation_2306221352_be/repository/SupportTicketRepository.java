package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, UUID> {
    
    List<SupportTicket> findAllByOrderByCreatedAtDesc();
    
    List<SupportTicket> findByUserIdOrderByCreatedAtDesc(UUID userId);
    
    List<SupportTicket> findByStatusOrderByCreatedAtDesc(int status);
    
    List<SupportTicket> findByExternalServiceSourceOrderByCreatedAtDesc(String serviceSource);
    
    List<SupportTicket> findByUserIdAndStatusOrderByCreatedAtDesc(UUID userId, int status);
    
    List<SupportTicket> findByUserIdAndExternalServiceSourceOrderByCreatedAtDesc(UUID userId, String serviceSource);
    
    List<SupportTicket> findByStatusAndExternalServiceSourceOrderByCreatedAtDesc(int status, String serviceSource);
    
    @Query("SELECT st FROM SupportTicket st WHERE " +
           "(:userId IS NULL OR st.userId = :userId) AND " +
           "(:status IS NULL OR st.status = :status) AND " +
           "(:serviceSource IS NULL OR st.externalServiceSource = :serviceSource) " +
           "ORDER BY st.createdAt DESC")
    List<SupportTicket> findWithFilters(
        @Param("userId") UUID userId,
        @Param("status") Integer status,
        @Param("serviceSource") String serviceSource
    );
    
    Optional<SupportTicket> findByTicketIdAndDeletedAtIsNull(UUID ticketId);
}
