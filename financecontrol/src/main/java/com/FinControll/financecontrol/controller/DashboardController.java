package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.dto.DashboardChartResponseDTO;
import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.enums.TransactionType;
import com.FinControll.financecontrol.repository.TransactionRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import com.FinControll.financecontrol.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "Dashboard", description = "Resumo financeiro do usuário")
public class DashboardController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final DashboardService dashboardService;

    public DashboardController(UserRepository userRepository,
                               TransactionRepository transactionRepository,
                               DashboardService dashboardService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard/resumo")
    public Map<String, Object> getResumo(Authentication authentication,
                                         @RequestParam int month,
                                         @RequestParam int year) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        BigDecimal income = transactionRepository
                .findByUserIdAndTransactionDateBetweenAndType(user.getId(), startDate, endDate, TransactionType.INCOME)
                .stream()
                .map(transaction -> transaction.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenses = transactionRepository
                .findByUserIdAndTransactionDateBetweenAndType(user.getId(), startDate, endDate, TransactionType.EXPENSE)
                .stream()
                .map(transaction -> transaction.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = income.subtract(expenses);

        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        response.put("income", income);
        response.put("expenses", expenses);
        response.put("netWorth", balance);
        response.put("month", month);
        response.put("year", year);

        return response;
    }

    @GetMapping("/dashboard/charts")
    public DashboardChartResponseDTO getCharts(Authentication authentication,
                                               @RequestParam int month,
                                               @RequestParam int year) {
        return dashboardService.getCharts(authentication.getName(), year, month);
    }
}