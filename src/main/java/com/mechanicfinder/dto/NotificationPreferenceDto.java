package com.mechanicfinder.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationPreferenceDto {
    private Long id;
    private Long userId;
    private Boolean smsEnabled;
    private Boolean emailEnabled;
    private Boolean pushEnabled;
    private Boolean bookingUpdates;
    private Boolean bookingReminders;
    private Boolean mechanicNotifications;
    private Boolean promotions;
}
