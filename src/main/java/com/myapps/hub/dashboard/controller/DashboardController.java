package com.myapps.hub.dashboard.controller;

import com.myapps.hub.dashboard.dto.DashboardDto;
import com.myapps.hub.dashboard.service.DashboardService;
import com.myapps.hub.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public ApiResponse<DashboardDto> getDashboard(@RequestHeader("X-User-Id") Long userId) {
        return ApiResponse.success(dashboardService.getDashboard(userId));
    }
}
