package com.mechanicfinder.controller;

import com.mechanicfinder.dto.UserSettingsDto;
import com.mechanicfinder.service.UserSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/profile/settings")
@RequiredArgsConstructor
@Tag(name = "User Settings", description = "Manage user settings")
public class UserSettingsController {

    private final UserSettingsService settingsService;

    @GetMapping
    @Operation(summary = "Get user settings")
    public ResponseEntity<UserSettingsDto> getSettings(Principal principal) {
        return ResponseEntity.ok(settingsService.getSettings(principal.getName()));
    }

    @PutMapping
    @Operation(summary = "Update user settings")
    public ResponseEntity<UserSettingsDto> updateSettings(
            Principal principal,
            @Valid @RequestBody UserSettingsDto dto) {
        return ResponseEntity.ok(settingsService.updateSettings(principal.getName(), dto));
    }
}
