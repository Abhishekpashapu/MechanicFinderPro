package com.mechanicfinder.service;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.entity.*;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;

    // =========================================================================
    // USERS
    // =========================================================================

    public Page<User> getUsers(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);
        if (search != null && !search.isBlank()) {
            return userRepository.searchUsers(search.trim(), pageable);
        }
        return userRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public User updateUserRole(Long userId, String newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));

        Set<Role> roles = new HashSet<>();
        try {
            roles.add(Role.valueOf("ROLE_" + newRole.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + newRole);
        }
        user.setRoles(roles);
        return userRepository.save(user);
    }

    @Transactional
    public User toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setActive(!user.getActive());
        return userRepository.save(user);
    }

    // =========================================================================
    // MECHANICS
    // =========================================================================

    public Page<Mechanic> getMechanics(int page, int size, String search) {
        Pageable pageable = PageRequest.of(page, size);
        if (search != null && !search.isBlank()) {
            return mechanicRepository.searchMechanics(search, null, null, null, pageable);
        }
        return mechanicRepository.findByActiveTrue(pageable);
    }

    @Transactional
    public Mechanic toggleMechanicStatus(Long mechanicId) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found: " + mechanicId));
        mechanic.setActive(!mechanic.getActive());
        return mechanicRepository.save(mechanic);
    }

    @Transactional
    public Mechanic verifyMechanic(Long mechanicId) {
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found: " + mechanicId));
        mechanic.setVerified(!mechanic.getVerified());
        return mechanicRepository.save(mechanic);
    }

    // =========================================================================
    // BOOKINGS
    // =========================================================================

    public Page<Booking> getBookings(int page, int size, String statusFilter) {
        Pageable pageable = PageRequest.of(page, size);
        if (statusFilter != null && !statusFilter.isBlank()) {
            try {
                BookingStatus status = BookingStatus.valueOf(statusFilter.toUpperCase());
                return bookingRepository.findByStatusFilter(status, pageable);
            } catch (IllegalArgumentException e) {
                return bookingRepository.findAllByOrderByCreatedAtDesc(pageable);
            }
        }
        return bookingRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional
    public Booking updateBookingStatus(Long bookingId, String newStatus) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
        try {
            BookingStatus status = BookingStatus.valueOf(newStatus.toUpperCase());
            booking.setStatus(status);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid booking status: " + newStatus);
        }
        return bookingRepository.save(booking);
    }

    // =========================================================================
    // REVIEWS
    // =========================================================================

    public Page<Review> getReviews(int page, int size) {
        return reviewRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));
        reviewRepository.delete(review);
    }

    // =========================================================================
    // DASHBOARD / ANALYTICS
    // =========================================================================

    public AdminDashboardDto getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalMechanics = mechanicRepository.count();
        long totalBookings = bookingRepository.count();
        long totalReviews = reviewRepository.count();

        LocalDateTime startOfMonth = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long newUsersThisMonth = userRepository.countNewUsersSince(startOfMonth);
        long newBookingsThisMonth = bookingRepository.countBookingsSince(startOfMonth);
        long pendingBookings = bookingRepository.countByStatus(BookingStatus.PENDING);
        long activeMechanics = mechanicRepository.findByActiveTrue(PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();

        // Bookings over time (last 30 days)
        List<AdminDashboardDto.ChartDataPoint> bookingsOverTime = getBookingsOverTime(30);

        // Bookings by status
        Map<String, Long> bookingsByStatus = new LinkedHashMap<>();
        bookingsByStatus.put("PENDING", bookingRepository.countByStatus(BookingStatus.PENDING));
        bookingsByStatus.put("CONFIRMED", bookingRepository.countByStatus(BookingStatus.CONFIRMED));
        bookingsByStatus.put("IN_PROGRESS", bookingRepository.countByStatus(BookingStatus.IN_PROGRESS));
        bookingsByStatus.put("COMPLETED", bookingRepository.countByStatus(BookingStatus.COMPLETED));
        bookingsByStatus.put("CANCELLED", bookingRepository.countByStatus(BookingStatus.CANCELLED));

        // Top mechanics by booking count
        List<Mechanic> allMechanics = mechanicRepository.findByActiveTrue(PageRequest.of(0, 10)).getContent();
        List<AdminDashboardDto.MechanicStats> topMechanics = allMechanics.stream()
                .sorted((a, b) -> Long.compare(
                        bookingRepository.countByMechanicAndStatus(b, BookingStatus.COMPLETED),
                        bookingRepository.countByMechanicAndStatus(a, BookingStatus.COMPLETED)))
                .limit(5)
                .map(m -> AdminDashboardDto.MechanicStats.builder()
                        .id(m.getId())
                        .shopName(m.getShopName())
                        .bookingCount(bookingRepository.countByMechanicAndStatus(m, BookingStatus.COMPLETED))
                        .averageRating(m.getAverageRating())
                        .build())
                .collect(Collectors.toList());

        // User growth (last 12 months) - simplified
        List<AdminDashboardDto.ChartDataPoint> userGrowth = new ArrayList<>();
        for (int i = 11; i >= 0; i--) {
            LocalDate monthStart = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.withDayOfMonth(monthStart.lengthOfMonth());
            long count = userRepository.countNewUsersSince(monthStart.atStartOfDay());
            long prevMonthCount = i > 0 ? userRepository.countNewUsersSince(
                    monthStart.minusMonths(1).atStartOfDay()) : 0;
            long monthlyNew = count - prevMonthCount;
            String label = monthStart.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            userGrowth.add(AdminDashboardDto.ChartDataPoint.builder()
                    .label(label)
                    .value(Math.max(0, monthlyNew))
                    .build());
        }

        return AdminDashboardDto.builder()
                .totalUsers(totalUsers)
                .totalMechanics(totalMechanics)
                .totalBookings(totalBookings)
                .totalReviews(totalReviews)
                .newUsersThisMonth(newUsersThisMonth)
                .newBookingsThisMonth(newBookingsThisMonth)
                .pendingBookings(pendingBookings)
                .activeMechanics(activeMechanics)
                .bookingsOverTime(bookingsOverTime)
                .userGrowth(userGrowth)
                .topMechanics(topMechanics)
                .bookingsByStatus(bookingsByStatus)
                .build();
    }

    private List<AdminDashboardDto.ChartDataPoint> getBookingsOverTime(int days) {
        List<AdminDashboardDto.ChartDataPoint> points = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();
            long count = bookingRepository.countBookingsSince(dayStart);
            long prevCount = i > 0 ? bookingRepository.countBookingsSince(date.minusDays(1).atStartOfDay()) : 0;
            long dailyCount = count - prevCount;
            points.add(AdminDashboardDto.ChartDataPoint.builder()
                    .label(date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + date.getDayOfMonth())
                    .value(Math.max(0, dailyCount))
                    .build());
        }
        return points;
    }
}
