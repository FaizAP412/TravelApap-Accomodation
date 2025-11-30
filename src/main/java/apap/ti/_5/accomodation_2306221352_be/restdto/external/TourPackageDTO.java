package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TourPackageDTO {
    private String id; // ID Paket
    private String packageName; // Nama Paket
    private String userId; // ID Pengguna yang membuat
    private Integer quota; // Kuota total paket
    private Long price; // Harga total paket
    private String status; // Status paket (PENDING, PROCESSED.)
    private String startDate; // Tanggal mulai
    private String endDate; // Tanggal selesai 
}
