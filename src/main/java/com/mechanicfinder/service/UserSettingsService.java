package com.mechanicfinder.service;

import com.mechanicfinder.dto.UserSettingsDto;
import com.mechanicfinder.entity.User;
import com.mechanicfinder.entity.UserSettings;
import com.mechanicfinder.exception.ResourceNotFoundException;
import com.mechanicfinder.repository.UserRepository;
import com.mechanicfinder.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSettingsService {

    private final UserSettingsRepository settingsRepository;
    private final UserRepository userRepository;

    public UserSettingsDto getSettings(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserSettings settings = getOrCreateSettings(user);
        return toDto(settings);
    }

    @Transactional
    public UserSettingsDto updateSettings(String email, UserSettingsDto dto) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserSettings settings = getOrCreateSettings(user);

        if (dto.getTheme() != null) {
            String theme = dto.getTheme().toUpperCase();
            if (!theme.equals("DARK") && !theme.equals("LIGHT")) {
                theme = "DARK";
            }
            settings.setTheme(theme);
        }
        if (dto.getLanguage() != null) settings.setLanguage(dto.getLanguage());
        if (dto.getEmailNotifications() != null) settings.setEmailNotifications(dto.getEmailNotifications());
        if (dto.getSmsNotifications() != null) settings.setSmsNotifications(dto.getSmsNotifications());
        if (dto.getPushNotifications() != null) settings.setPushNotifications(dto.getPushNotifications());
        if (dto.getBookingReminders() != null) settings.setBookingReminders(dto.getBookingReminders());

        settingsRepository.save(settings);
        log.info("Settings updated for user {}", email);
        return toDto(settings);
    }

    private UserSettings getOrCreateSettings(User user) {
        return settingsRepository.findByUser(user)
                .orElseGet(() -> settingsRepository.save(
                        UserSettings.builder().user(user).build()));
    }

    private UserSettingsDto toDto(UserSettings s) {
        return UserSettingsDto.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .theme(s.getTheme())
                .language(s.getLanguage())
                .emailNotifications(s.getEmailNotifications())
                .smsNotifications(s.getSmsNotifications())
                .pushNotifications(s.getPushNotifications())
                .bookingReminders(s.getBookingReminders())
                .build();
    }
}
