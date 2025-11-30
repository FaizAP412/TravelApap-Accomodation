package apap.ti._5.accomodation_2306221352_be.restdto.external;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlightBookingDTO {
    private String bookingId; // ID Booking
    private String userId; // ID User yang booking
    private String flightNumber; // Nomor Penerbangan
    private String airlineName; // Nama Maskapai
    private String departureAirport; // Bandara Keberangkatan
    private String arrivalAirport; // Bandara Tujuan
    private String departureTime; // Waktu Keberangkatan
    private String arrivalTime; // Waktu Kedatangan
    private String passengerName; // Nama Penumpang
    private Integer seatNumber; // Nomor Kursi
    private String classType; // Kelas (Economy, Business, First)
    private Long totalPrice; // Total Harga
    private String status; // Status booking (PENDING, CONFIRMED, CANCELLED)
}
