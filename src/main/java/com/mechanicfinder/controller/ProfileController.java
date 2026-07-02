package com.mechanicfinder.controller;

import com.mechanicfinder.dto.*;
import com.mechanicfinder.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Profile", description = "User profile management endpoints")
public class ProfileController {

    private final UserService userService;

    @Value("${app.upload.dir:uploads}")
    private String baseUploadDir;

    @GetMapping
    @Operation(summary = "Get profile", description = "Returns the currently authenticated user's profile")
    public ResponseEntity<UserDto> getProfile(Principal principal) {
        UserDto user = userService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(user);
    }

    @PutMapping
    @Operation(summary = "Update profile", description = "Updates the currently authenticated user's profile")
    public ResponseEntity<UserDto> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            Principal principal) {
        UserDto user = userService.updateProfile(principal.getName(), request);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Change password", description = "Changes the user's password after verifying current password")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Principal principal) {
        userService.changePassword(principal.getName(), request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @PostMapping(value = "/picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload profile picture")
    public ResponseEntity<Map<String, String>> uploadProfilePicture(
            Principal principal,
            @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
        }

        try {
            String email = principal.getName();
            UserDto user = userService.getCurrentUser(email);

            // Save to uploads/profiles/
            String uploadDir = baseUploadDir + "/profiles";
            Path uploadPath = Paths.get(uploadDir);
            Files.createDirectories(uploadPath);

            String filename = "user_" + user.getId() + "_" + UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String url = "/api/uploads/profiles/" + filename;

            // Update user's profile picture URL
            UpdateProfileRequest updateReq = new UpdateProfileRequest();
            updateReq.setProfilePictureUrl(url);
            userService.updateProfile(email, updateReq);

            log.info("Profile picture uploaded for user {}: {}", email, url);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (IOException e) {
            log.error("Failed to upload profile picture", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload file"));
        }
    }
}
