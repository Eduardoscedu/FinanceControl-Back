package com.FinControll.financecontrol.controller;

import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.enums.TransactionType;
import com.FinControll.financecontrol.repository.TransactionRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@Tag(name = "Dashboard", description = "Resumo financeiro do usuário")
public class DashboardController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public DashboardController(UserRepository userRepository,
                               TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/dashboard/resumo")
    public Map<String, Object> getResumo(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        BigDecimal income = transactionRepository.sumByUserIdAndType(user.getId(), TransactionType.INCOME);
        BigDecimal expenses = transactionRepository.sumByUserIdAndType(user.getId(), TransactionType.EXPENSE);
        BigDecimal balance = income.subtract(expenses);

        Map<String, Object> response = new HashMap<>();
        response.put("balance", balance);
        response.put("income", income);
        response.put("expenses", expenses);
        response.put("netWorth", balance);

        return response;
    }
}