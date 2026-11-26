package com.carp2.maintenance;

public record MaintenanceRecord(
        long id,
        long vkId,
        long regulationId,
        String departureAt,      // "HH:mm"
        String returnAt,         // "HH:mm"
        double travelOutHours,
        double travelBackHours,
        double totalTravelHours,
        double workHours,
        long createdAt
) {}