package com.mechanicfinder.service;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.MechanicAvailability;
import com.mechanicfinder.entity.MechanicServiceItem;
import com.mechanicfinder.entity.Review;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.MechanicAvailabilityRepository;
import com.mechanicfinder.repository.MechanicRepository;
import com.mechanicfinder.repository.MechanicServiceItemRepository;
import com.mechanicfinder.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MechanicService {

    private final MechanicRepository mechanicRepository;
    private final MechanicServiceItemRepository serviceItemRepository;
    private final MechanicAvailabilityRepository availabilityRepository;
    private final ReviewRepository reviewRepository;

    @Transactional(readOnly = true)
    public Page<MechanicDto> getAllMechanics(int page, int size) {
        log.info("Fetching mechanics page {} size {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        return mechanicRepository.findByActiveTrue(pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public MechanicDto getMechanicById(Long id) {
        Mechanic mechanic = mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));
        return toDto(mechanic);
    }

    @Transactional(readOnly = true)
    public MechanicDetailDto getMechanicDetails(Long id, Double userLat, Double userLng) {
        Mechanic mechanic = mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));

        // Fetch services
        List<MechanicServiceItem> services = serviceItemRepository
                .findByMechanicIdAndActiveTrueOrderByCategoryAscServiceNameAsc(id);

        // Fetch availability
        List<MechanicAvailability> availability = availabilityRepository
                .findByMechanicIdOrderByDayOfWeekAsc(id);

        // Fetch recent reviews via repository instead of lazy collection
        List<Review> recentReviews = reviewRepository
                .findTopByMechanicIdOrderByCreatedAtDesc(id, PageRequest.of(0, 10));

        // Calculate open now status
        boolean openNow = isOpenNow(availability);

        // Calculate distance if user location provided
        String distance = null;
        if (userLat != null && userLng != null && mechanic.getLatitude() != null && mechanic.getLongitude() != null) {
            double dist = haversine(userLat, userLng, mechanic.getLatitude(), mechanic.getLongitude());
            distance = formatDistance(dist);
        }

        // Build directions URL
        String directionsUrl = null;
        if (mechanic.getLatitude() != null && mechanic.getLongitude() != null) {
            directionsUrl = "https://www.google.com/maps/dir/?api=1&destination="
                    + mechanic.getLatitude() + "," + mechanic.getLongitude()
                    + "&travelmode=driving";
        }

        return MechanicDetailDto.builder()
                .id(mechanic.getId())
                .shopName(mechanic.getShopName())
                .ownerName(mechanic.getOwnerName())
                .email(mechanic.getEmail())
                .phone(mechanic.getPhone())
                .alternatePhone(mechanic.getAlternatePhone())
                .specialty(mechanic.getSpecialty())
                .vehicleType(mechanic.getVehicleType())
                .city(mechanic.getCity())
                .state(mechanic.getState())
                .pincode(mechanic.getPincode())
                .address(mechanic.getAddress())
                .landmark(mechanic.getLandmark())
                .latitude(mechanic.getLatitude())
                .longitude(mechanic.getLongitude())
                .description(mechanic.getDescription())
                .shopImageUrl(mechanic.getShopImageUrl())
                .averageRating(mechanic.getAverageRating())
                .totalReviews(mechanic.getTotalReviews())
                .available(mechanic.getAvailable())
                .verified(mechanic.getVerified())
                .workingHoursStart(mechanic.getWorkingHoursStart())
                .workingHoursEnd(mechanic.getWorkingHoursEnd())
                .servicesOffered(mechanic.getServicesOffered())
                .experienceYears(mechanic.getExperienceYears())
                .homeServiceAvailable(mechanic.getHomeServiceAvailable())
                .active(mechanic.getActive())
                .openNow(openNow)
                .distance(distance)
                .directionsUrl(directionsUrl)
                .services(services.stream().map(this::toServiceItemDto).collect(Collectors.toList()))
                .availability(availability.stream().map(this::toAvailabilityDto).collect(Collectors.toList()))
                .recentReviews(recentReviews.stream().map(this::toReviewDto).collect(Collectors.toList()))
                .createdAt(mechanic.getCreatedAt() != null ? mechanic.getCreatedAt().toString() : null)
                .build();
    }

    @Transactional(readOnly = true)
    public Page<MechanicDto> searchMechanics(String specialty, String city, String state, String vehicleType, int page, int size) {
        log.info("Searching mechanics - specialty: {}, city: {}, state: {}, vehicleType: {}", specialty, city, state, vehicleType);
        Pageable pageable = PageRequest.of(page, size);
        return mechanicRepository.searchMechanics(specialty, city, state, vehicleType, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<MechanicDto> findBySpecialty(String specialty) {
        return mechanicRepository
                .findBySpecialtyContainingIgnoreCaseAndActiveTrue(specialty)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MechanicDto> findByCity(String city) {
        return mechanicRepository
                .findByCityContainingIgnoreCaseAndActiveTrue(city)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MechanicDto> getTopRatedMechanics(int limit) {
        return mechanicRepository
                .findTopRatedMechanics(PageRequest.of(0, limit))
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public MechanicDto createMechanic(MechanicDto dto) {
        log.info("Creating new mechanic: {}", dto.getShopName());

        if (mechanicRepository.existsByEmail(dto.getEmail())) {
            throw new BadRequestException("Email already registered: " + dto.getEmail());
        }

        Mechanic mechanic = toEntity(dto);
        Mechanic saved = mechanicRepository.save(mechanic);
        log.info("Mechanic created with id: {}", saved.getId());
        return toDto(saved);
    }

    @Transactional
    public MechanicDto updateMechanic(Long id, MechanicDto dto) {
        Mechanic mechanic = mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));

        mechanic.setShopName(dto.getShopName());
        mechanic.setOwnerName(dto.getOwnerName());
        mechanic.setPhone(dto.getPhone());
        mechanic.setAlternatePhone(dto.getAlternatePhone());
        mechanic.setSpecialty(dto.getSpecialty());
        mechanic.setCity(dto.getCity());
        mechanic.setState(dto.getState());
        mechanic.setPincode(dto.getPincode());
        mechanic.setAddress(dto.getAddress());
        mechanic.setLandmark(dto.getLandmark());
        mechanic.setLatitude(dto.getLatitude());
        mechanic.setLongitude(dto.getLongitude());
        mechanic.setDescription(dto.getDescription());
        mechanic.setShopImageUrl(dto.getShopImageUrl());
        mechanic.setAvailable(dto.getAvailable());
        mechanic.setWorkingHoursStart(dto.getWorkingHoursStart());
        mechanic.setWorkingHoursEnd(dto.getWorkingHoursEnd());
        mechanic.setServicesOffered(dto.getServicesOffered());
        if (dto.getVehicleType() != null) mechanic.setVehicleType(dto.getVehicleType());
        if (dto.getExperienceYears() != null) mechanic.setExperienceYears(dto.getExperienceYears());
        if (dto.getHomeServiceAvailable() != null) mechanic.setHomeServiceAvailable(dto.getHomeServiceAvailable());

        Mechanic saved = mechanicRepository.save(mechanic);
        log.info("Mechanic updated with id: {}", saved.getId());
        return toDto(saved);
    }

    @Transactional
    public void deleteMechanic(Long id) {
        Mechanic mechanic = mechanicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found with id: " + id));
        mechanic.setActive(false);
        mechanicRepository.save(mechanic);
        log.info("Mechanic soft-deleted with id: {}", id);
    }

    // =========================================================================
    // DTO conversion helpers
    // =========================================================================

    public MechanicDto toDto(Mechanic mechanic) {
        return MechanicDto.builder()
                .id(mechanic.getId())
                .shopName(mechanic.getShopName())
                .ownerName(mechanic.getOwnerName())
                .email(mechanic.getEmail())
                .phone(mechanic.getPhone())
                .alternatePhone(mechanic.getAlternatePhone())
                .specialty(mechanic.getSpecialty())
                .vehicleType(mechanic.getVehicleType())
                .city(mechanic.getCity())
                .state(mechanic.getState())
                .pincode(mechanic.getPincode())
                .address(mechanic.getAddress())
                .landmark(mechanic.getLandmark())
                .latitude(mechanic.getLatitude())
                .longitude(mechanic.getLongitude())
                .description(mechanic.getDescription())
                .shopImageUrl(mechanic.getShopImageUrl())
                .averageRating(mechanic.getAverageRating())
                .totalReviews(mechanic.getTotalReviews())
                .available(mechanic.getAvailable())
                .verified(mechanic.getVerified())
                .workingHoursStart(mechanic.getWorkingHoursStart())
                .workingHoursEnd(mechanic.getWorkingHoursEnd())
                .servicesOffered(mechanic.getServicesOffered())
                .experienceYears(mechanic.getExperienceYears())
                .homeServiceAvailable(mechanic.getHomeServiceAvailable())
                .active(mechanic.getActive())
                .createdAt(mechanic.getCreatedAt() != null ? mechanic.getCreatedAt().toString() : null)
                .build();
    }

    private Mechanic toEntity(MechanicDto dto) {
        return Mechanic.builder()
                .shopName(dto.getShopName())
                .ownerName(dto.getOwnerName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .alternatePhone(dto.getAlternatePhone())
                .specialty(dto.getSpecialty())
                .vehicleType(dto.getVehicleType() != null ? dto.getVehicleType() : "BOTH")
                .city(dto.getCity())
                .state(dto.getState())
                .pincode(dto.getPincode())
                .address(dto.getAddress())
                .landmark(dto.getLandmark())
                .latitude(dto.getLatitude() != null ? dto.getLatitude() : 0.0)
                .longitude(dto.getLongitude() != null ? dto.getLongitude() : 0.0)
                .description(dto.getDescription())
                .shopImageUrl(dto.getShopImageUrl())
                .available(dto.getAvailable() != null ? dto.getAvailable() : true)
                .verified(false)
                .workingHoursStart(dto.getWorkingHoursStart())
                .workingHoursEnd(dto.getWorkingHoursEnd())
                .servicesOffered(dto.getServicesOffered())
                .experienceYears(dto.getExperienceYears() != null ? dto.getExperienceYears() : 0)
                .homeServiceAvailable(dto.getHomeServiceAvailable() != null ? dto.getHomeServiceAvailable() : false)
                .build();
    }

    private MechanicServiceItemDto toServiceItemDto(MechanicServiceItem item) {
        return MechanicServiceItemDto.builder()
                .id(item.getId())
                .serviceName(item.getServiceName())
                .description(item.getDescription())
                .price(item.getPrice())
                .durationMinutes(item.getDurationMinutes())
                .category(item.getCategory())
                .active(item.getActive())
                .build();
    }

    private MechanicAvailabilityDto toAvailabilityDto(MechanicAvailability avail) {
        return MechanicAvailabilityDto.builder()
                .id(avail.getId())
                .dayOfWeek(avail.getDayOfWeek())
                .startTime(avail.getStartTime() != null ? avail.getStartTime().toString() : null)
                .endTime(avail.getEndTime() != null ? avail.getEndTime().toString() : null)
                .isAvailable(avail.getIsAvailable())
                .build();
    }

    private ReviewDto toReviewDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .userId(review.getUser().getId())
                .userFullName(review.getUser().getFullName())
                .mechanicId(review.getMechanic().getId())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt() != null ? review.getCreatedAt().toString() : null)
                .build();
    }

    // =========================================================================
    // Utility methods
    // =========================================================================

    private boolean isOpenNow(List<MechanicAvailability> availability) {
        if (availability == null || availability.isEmpty()) return false;

        DayOfWeek today = java.time.LocalDate.now().getDayOfWeek();
        String todayStr = today.getDisplayName(TextStyle.FULL, Locale.ENGLISH).toUpperCase();
        LocalTime now = java.time.LocalTime.now();

        return availability.stream()
                .filter(a -> a.getIsAvailable() && a.getDayOfWeek().equalsIgnoreCase(todayStr))
                .anyMatch(a -> {
                    LocalTime start = a.getStartTime();
                    LocalTime end = a.getEndTime();
                    return start != null && end != null && !now.isBefore(start) && !now.isAfter(end);
                });
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371; // Earth radius in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private String formatDistance(double km) {
        if (km < 1) {
            return String.format("%.0f m", km * 1000);
        }
        return String.format("%.1f km", km);
    }
}
