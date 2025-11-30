package apap.ti._5.accomodation_2306221352_be.restcontroller;

import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddMessageRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.AddProgressRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.CreateSupportTicketRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.request.supportticket.UpdateTicketStatusRequestDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.BaseResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportProgressResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketDetailResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.SupportTicketResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restdto.response.supportticket.TicketMessageResponseDTO;
import apap.ti._5.accomodation_2306221352_be.restservice.SupportTicketRestService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Support Ticket", description = "Customer support ticket management APIs")
public class SupportTicketRestController {

    private final SupportTicketRestService supportTicketService;

    public static final String BASE_URL = "/support-tickets";
    public static final String DETAIL_URL = BASE_URL + "/{id}";
    public static final String UPDATE_STATUS_URL = BASE_URL + "/{id}/status";
    public static final String ADD_PROGRESS_URL = BASE_URL + "/{id}/progress";
    public static final String DELETE_PROGRESS_URL = BASE_URL + "/{id}/progress/{progressId}";
    public static final String ADD_MESSAGE_URL = BASE_URL + "/{id}/messages";
    public static final String GET_MESSAGES_URL = BASE_URL + "/{id}/messages";

    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<List<SupportTicketResponseDTO>>> getAllTickets(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String serviceSource,
            @RequestParam(required = false) String userRole) {

        var baseResponseDTO = new BaseResponseDTO<List<SupportTicketResponseDTO>>();

        try {
            List<SupportTicketResponseDTO> tickets = supportTicketService.getAllTickets(
                    userId, status, serviceSource, userRole);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get all support tickets");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(tickets);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving support tickets: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(DETAIL_URL)
    public ResponseEntity<BaseResponseDTO<SupportTicketDetailResponseDTO>> getTicketDetail(
            @PathVariable UUID id) {

        var baseResponseDTO = new BaseResponseDTO<SupportTicketDetailResponseDTO>();

        try {
            SupportTicketDetailResponseDTO ticket = supportTicketService.getTicketDetail(id);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get ticket detail");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(ticket);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.NOT_FOUND.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving ticket detail: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<SupportTicketResponseDTO>> createTicket(
            @Valid @RequestBody CreateSupportTicketRequestDTO request,
            @RequestHeader("Authorization") String authHeader,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<SupportTicketResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error ->
                    errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            // Extract user info dari JWT token untuk memastikan user yang login
            // Token sudah divalidasi di AuthTokenFilter
            // Di sini kita ambil info user dari token untuk logging/audit
            
            SupportTicketResponseDTO ticket = supportTicketService.createTicket(request);

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Support ticket created successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(ticket);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error creating support ticket: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PatchMapping(UPDATE_STATUS_URL)
    public ResponseEntity<BaseResponseDTO<SupportTicketResponseDTO>> updateTicketStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTicketStatusRequestDTO request,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<SupportTicketResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error ->
                    errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            SupportTicketResponseDTO ticket = supportTicketService.updateTicketStatus(id, request);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Ticket status updated successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(ticket);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error updating ticket status: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(DETAIL_URL)
    public ResponseEntity<BaseResponseDTO<Void>> deleteTicket(
            @PathVariable UUID id,
            @RequestParam UUID userId,
            @RequestParam String userRole) {

        var baseResponseDTO = new BaseResponseDTO<Void>();

        try {
            supportTicketService.deleteTicket(id, userId, userRole);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Support ticket deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error deleting support ticket: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(ADD_PROGRESS_URL)
    public ResponseEntity<BaseResponseDTO<SupportProgressResponseDTO>> addProgress(
            @PathVariable UUID id,
            @Valid @RequestBody AddProgressRequestDTO request,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<SupportProgressResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error ->
                    errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            SupportProgressResponseDTO progress = supportTicketService.addProgress(id, request);

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Progress added successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(progress);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error adding progress: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(DELETE_PROGRESS_URL)
    public ResponseEntity<BaseResponseDTO<Void>> deleteProgress(
            @PathVariable UUID id,
            @PathVariable UUID progressId,
            @RequestParam UUID userId) {

        var baseResponseDTO = new BaseResponseDTO<Void>();

        try {
            supportTicketService.deleteProgress(id, progressId, userId);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Progress deleted successfully");
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error deleting progress: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping(ADD_MESSAGE_URL)
    public ResponseEntity<BaseResponseDTO<TicketMessageResponseDTO>> addMessage(
            @PathVariable UUID id,
            @Valid @RequestBody AddMessageRequestDTO request,
            BindingResult bindingResult) {

        var baseResponseDTO = new BaseResponseDTO<TicketMessageResponseDTO>();

        if (bindingResult.hasErrors()) {
            StringBuilder errorMessages = new StringBuilder();
            bindingResult.getAllErrors().forEach(error ->
                    errorMessages.append(error.getDefaultMessage()).append("; ")
            );

            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(errorMessages.toString());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        }

        try {
            TicketMessageResponseDTO message = supportTicketService.addMessage(id, request);

            baseResponseDTO.setStatus(HttpStatus.CREATED.value());
            baseResponseDTO.setMessage("Message added successfully");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(message);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error adding message: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(GET_MESSAGES_URL)
    public ResponseEntity<BaseResponseDTO<List<TicketMessageResponseDTO>>> getMessages(
            @PathVariable UUID id) {

        var baseResponseDTO = new BaseResponseDTO<List<TicketMessageResponseDTO>>();

        try {
            List<TicketMessageResponseDTO> messages = supportTicketService.getMessages(id);

            baseResponseDTO.setStatus(HttpStatus.OK.value());
            baseResponseDTO.setMessage("Success get messages");
            baseResponseDTO.setTimestamp(new Date());
            baseResponseDTO.setData(messages);
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            baseResponseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
            baseResponseDTO.setMessage(e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            baseResponseDTO.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            baseResponseDTO.setMessage("Error retrieving messages: " + e.getMessage());
            baseResponseDTO.setTimestamp(new Date());
            return new ResponseEntity<>(baseResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
