package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.DashboardChartResponseDTO;
import com.FinControll.financecontrol.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Tag(name = "Dashboard", description = "Resumo financeiro do usuário")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard/resumo")
    public Map<String, Object> getResumo(Authentication authentication,
                                         @RequestParam int month,
                                         @RequestParam int year) {
        return dashboardService.getResumo(authentication.getName(), month, year);
    }

    @GetMapping("/dashboard/charts")
    public DashboardChartResponseDTO getCharts(Authentication authentication,
                                               @RequestParam int month,
                                               @RequestParam int year) {
        return dashboardService.getCharts(authentication.getName(), year, month);
    }
}