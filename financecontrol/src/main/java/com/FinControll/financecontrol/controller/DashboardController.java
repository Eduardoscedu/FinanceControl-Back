package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.entity.UserFinancialGoal;
import com.FinControll.financecontrol.enums.TransactionType;
import com.FinControll.financecontrol.repository.TransactionRepository;
import com.FinControll.financecontrol.repository.UserFinancialGoalRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import com.FinControll.financecontrol.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "Dashboard", description = "Resumo financeiro do usuário")
public class DashboardController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final UserFinancialGoalRepository userFinancialGoalRepository;
    private final DashboardService dashboardService;

    public DashboardController(UserRepository userRepository,
                               TransactionRepository transactionRepository,
                               UserFinancialGoalRepository userFinancialGoalRepository,
                               DashboardService dashboardService) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.userFinancialGoalRepository = userFinancialGoalRepository;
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
                .findByUserIdAndTransactionDateBetweenAndType(
                        user.getId(),
                        startDate,
                        endDate,
                        TransactionType.INCOME.name()
                )
                .stream()
                .map(transaction -> transaction.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenses = transactionRepository
                .findByUserIdAndTransactionDateBetweenAndType(
                        user.getId(),
                        startDate,
                        endDate,
                        TransactionType.EXPENSE.name()
                )
                .stream()
                .map(transaction -> transaction.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = income.subtract(expenses);

        BigDecimal savingGoalPercentage = userFinancialGoalRepository.findByUserId(user.getId())
                .map(UserFinancialGoal::getMonthlySavingPercentage)
                .orElse(BigDecimal.TEN);

        BigDecimal savingGoalAmount = income
                .multiply(savingGoalPercentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal actualSavedAmount = balance;

        boolean goalAchieved = actualSavedAmount.compareTo(savingGoalAmount) >= 0;

        String financialMessage;

        if (income.compareTo(BigDecimal.ZERO) == 0) {
            financialMessage = "Você ainda não cadastrou entradas neste mês. Cadastre sua renda para calcular sua meta de economia.";
        } else if (expenses.compareTo(income) > 0) {
            financialMessage = "Você gastou mais do que recebeu neste mês. Organize seus gastos e evite novas despesas até equilibrar o saldo.";
        } else if (!goalAchieved) {
            BigDecimal missingAmount = savingGoalAmount.subtract(actualSavedAmount);

            financialMessage = "Você ainda não atingiu sua meta de economia. Faltam "
                    + formatCurrency(missingAmount)
                    + " para alcançar sua meta deste mês.";
        } else {
            financialMessage = "Parabéns, você atingiu sua meta de economia deste mês.";
        }

        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        response.put("income", income);
        response.put("expenses", expenses);
        response.put("netWorth", balance);

        response.put("savingGoalPercentage", savingGoalPercentage);
        response.put("savingGoalAmount", savingGoalAmount);
        response.put("actualSavedAmount", actualSavedAmount);
        response.put("goalAchieved", goalAchieved);
        response.put("financialMessage", financialMessage);

        response.put("month", month);
        response.put("year", year);

        return response;
    }

    @GetMapping("/dashboard/charts")
    public Object getCharts(Authentication authentication,
                            @RequestParam int month,
                            @RequestParam int year) {
        return dashboardService.getCharts(authentication.getName(), year, month);
    }

    private String formatCurrency(BigDecimal value) {
        return "R$ " + value.setScale(2, RoundingMode.HALF_UP)
                .toString()
                .replace(".", ",");
    }
}