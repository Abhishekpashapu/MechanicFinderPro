package com.mechanicfinder.controller;

import com.mechanicfinder.dto.BookingDto;
import com.mechanicfinder.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bookings", description = "Booking management endpoints")
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    @Operation(summary = "Get user bookings", description = "Returns paginated list of current user's bookings")
    public ResponseEntity<Page<BookingDto>> getUserBookings(
            Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bookingService.getUserBookings(principal.getName(), page, size));
    }

    @GetMapping("/mechanic/{mechanicId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MECHANIC')")
    @Operation(summary = "Get mechanic bookings", description = "Returns paginated list of a mechanic's bookings")
    public ResponseEntity<Page<BookingDto>> getMechanicBookings(
            @PathVariable Long mechanicId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bookingService.getMechanicBookings(mechanicId, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID", description = "Returns a specific booking")
    public ResponseEntity<BookingDto> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    @PostMapping
    @Operation(summary = "Create booking", description = "Create a new booking with a mechanic")
    public ResponseEntity<BookingDto> createBooking(
            Principal principal,
            @Valid @RequestBody BookingDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.createBooking(principal.getName(), dto));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MECHANIC')")
    @Operation(summary = "Update booking status", description = "Update the status of a booking")
    public ResponseEntity<BookingDto> updateBookingStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel booking", description = "Cancel a booking")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long id,
            Principal principal) {
        bookingService.cancelBooking(id, principal.getName());
        return ResponseEntity.noContent().build();
    }
}
