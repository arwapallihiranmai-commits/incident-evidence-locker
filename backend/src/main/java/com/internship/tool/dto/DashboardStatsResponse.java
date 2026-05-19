package com.internship.tool.dto;

import java.util.List;

public record DashboardStatsResponse(
    long total,
    long openCount,
    long inReviewCount,
    long resolvedCount,
    long archivedCount,
    List<StatusCount> statusCounts,
    List<IncidentResponse> recentIncidents
) {}
