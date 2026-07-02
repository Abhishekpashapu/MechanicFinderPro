package com.mechanicfinder.service;

import com.mechanicfinder.dto.FavoriteMechanicDto;
import com.mechanicfinder.entity.FavoriteMechanic;
import com.mechanicfinder.entity.Mechanic;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.exception.BadRequestException;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.FavoriteMechanicRepository;
import com.mechanicfinder.repository.MechanicRepository;
import com.mechanicfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FavoriteMechanicService {

    private final FavoriteMechanicRepository favoriteRepository;
    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;

    public List<FavoriteMechanicDto> getUserFavorites(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return favoriteRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public Map<String, Object> getFavoriteStatus(String email, Long mechanicId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        boolean isFavorite = favoriteRepository.existsByUserAndMechanic(user, mechanic);
        return Map.of("isFavorite", isFavorite);
    }

    @Transactional
    public FavoriteMechanicDto addFavorite(String email, Long mechanicId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        if (favoriteRepository.existsByUserAndMechanic(user, mechanic)) {
            throw new BadRequestException("Mechanic is already in your favorites");
        }

        FavoriteMechanic fav = FavoriteMechanic.builder()
                .user(user)
                .mechanic(mechanic)
                .build();

        FavoriteMechanic saved = favoriteRepository.save(fav);
        log.info("Mechanic {} added to favorites for user {}", mechanicId, email);
        return toDto(saved);
    }

    @Transactional
    public void removeFavorite(String email, Long mechanicId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Mechanic mechanic = mechanicRepository.findById(mechanicId)
                .orElseThrow(() -> new ResourceNotFoundException("Mechanic not found"));

        if (!favoriteRepository.existsByUserAndMechanic(user, mechanic)) {
            throw new BadRequestException("Mechanic is not in your favorites");
        }

        favoriteRepository.deleteByUserAndMechanic(user, mechanic);
        log.info("Mechanic {} removed from favorites for user {}", mechanicId, email);
    }

    private FavoriteMechanicDto toDto(FavoriteMechanic fav) {
        Mechanic m = fav.getMechanic();
        return FavoriteMechanicDto.builder()
                .id(fav.getId())
                .userId(fav.getUser().getId())
                .mechanicId(m.getId())
                .mechanicShopName(m.getShopName())
                .mechanicSpecialty(m.getSpecialty())
                .mechanicCity(m.getCity())
                .mechanicRating(m.getAverageRating())
                .mechanicTotalReviews(m.getTotalReviews())
                .mechanicPhone(m.getPhone())
                .mechanicImageUrl(m.getShopImageUrl())
                .mechanicVerified(m.getVerified())
                .createdAt(fav.getCreatedAt() != null ? fav.getCreatedAt().toString() : null)
                .build();
    }
}
