package apap.ti._5.accomodation_2306221352_be.repository;

import apap.ti._5.accomodation_2306221352_be.model.Property;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PropertyRepository extends JpaRepository<Property, String> {

    @Query("SELECT p FROM Property p WHERE " +
           "(:name IS NULL OR LOWER(p.propertyName) LIKE :name) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "(:status IS NULL OR p.activeStatus = :status)")
    List<Property> findByNameTypeAndStatus(
            @Param("name") String name,
            @Param("type") Integer type,
            @Param("status") Integer status,
            Sort sort);

    /**
     * Find all properties owned by specific user (for Accommodation Owner role)
     */
    List<Property> findByOwnerID(UUID ownerID);
}