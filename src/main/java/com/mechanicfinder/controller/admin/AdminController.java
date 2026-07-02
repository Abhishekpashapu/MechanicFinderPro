package com.mechanicfinder.controller.admin;

import com.mechanicfinder.dto.AdminDashboardDto;
import com.mechanicfinder.dto.MechanicDto;
import com.mechanicfinder.entity.Booking;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.Review;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.service.AdminService;
import com.mechanicfinder.service.MechanicService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final MechanicService mechanicService;

    // =====================================================================
    // DASHBOARD / ANALYTICS
    // =====================================================================

    @GetMapping("/analytics/dashboard")
    public ResponseEntity<AdminDashboardDto> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    // =====================================================================
    // USERS
    // =====================================================================

    @GetMapping("/users")
    public ResponseEntity<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(adminService.getUsers(page, size, search));
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<User> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String role = body.get("role");
        return ResponseEntity.ok(adminService.updateUserRole(id, role));
    }

    @PutMapping("/users/{id}/status")
    public ResponseEntity<User> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }

    // =====================================================================
    // MECHANICS
    // =====================================================================

    @GetMapping("/mechanics")
    public ResponseEntity<List<MechanicDto>> getMechanics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search) {
        List<Mechanic> mechanics = adminService.getMechanics(page, size, search).getContent();
        List<MechanicDto> dtos = mechanics.stream()
                .map(mechanicService::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/mechanics/{id}/status")
    public ResponseEntity<Mechanic> toggleMechanicStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleMechanicStatus(id));
    }

    @PutMapping("/mechanics/{id}/verify")
    public ResponseEntity<Mechanic> verifyMechanic(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.verifyMechanic(id));
    }

    // =====================================================================
    // BOOKINGS
    // =====================================================================

    @GetMapping("/bookings")
    public ResponseEntity<Page<Booking>> getBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(adminService.getBookings(page, size, status));
    }

    @PutMapping("/bookings/{id}/status")
    public ResponseEntity<Booking> updateBookingStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String status = body.get("status");
        return ResponseEntity.ok(adminService.updateBookingStatus(id, status));
    }

    // =====================================================================
    // REVIEWS
    // =====================================================================

    @GetMapping("/reviews")
    public ResponseEntity<Page<Review>> getReviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(adminService.getReviews(page, size));
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        adminService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}
