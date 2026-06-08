package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.FinancialGoalRequestDTO;
import com.FinControll.financecontrol.dto.FinancialGoalResponseDTO;
import com.FinControll.financecontrol.service.FinancialGoalService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/goals")
public class FinancialGoalController {

    private final FinancialGoalService financialGoalService;

    public FinancialGoalController(FinancialGoalService financialGoalService) {
        this.financialGoalService = financialGoalService;
    }

    @GetMapping("/monthly-saving")
    public FinancialGoalResponseDTO getGoal(Authentication authentication) {
        return financialGoalService.getGoal(authentication.getName());
    }

    @PutMapping("/monthly-saving")
    public FinancialGoalResponseDTO updateGoal(Authentication authentication,
                                               @Valid @RequestBody FinancialGoalRequestDTO request) {
        return financialGoalService.updateGoal(authentication.getName(), request);
    }
}