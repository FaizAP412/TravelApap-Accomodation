package apap.ti._5.accomodation_2306221352_be.restdto.external.rental;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponseDTO {
    private String id;
    private RentalVendor rentalVendor;          
    private VehicleType type;            
    private String brand;                
    private String model;                
    private int productionYear;          
    private String location;             
    private String licensePlate;         
    private int capacity;                
    private TransmissionType transmission; 
    private FuelType fuelType;           
    private double price;                
    private VehicleStatusEnum status;    
    private Date createdAt;              
    private Date updatedAt;              
}
