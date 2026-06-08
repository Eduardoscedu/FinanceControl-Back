package com.FinControll.financecontrol.service;

import com.FinControll.financecontrol.dto.FinancialGoalRequestDTO;
import com.FinControll.financecontrol.dto.FinancialGoalResponseDTO;
import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.entity.UserFinancialGoal;
import com.FinControll.financecontrol.exception.ResourceNotFoundException;
import com.FinControll.financecontrol.repository.UserFinancialGoalRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class FinancialGoalService {

    private final UserFinancialGoalRepository financialGoalRepository;
    private final UserRepository userRepository;

    public FinancialGoalService(UserFinancialGoalRepository financialGoalRepository,
                                UserRepository userRepository) {
        this.financialGoalRepository = financialGoalRepository;
        this.userRepository = userRepository;
    }

    public FinancialGoalResponseDTO getGoal(String email) {
        User user = getUserByEmail(email);

        BigDecimal defaultPercentage = BigDecimal.TEN;

        BigDecimal percentage = financialGoalRepository.findByUserId(user.getId())
                .map(UserFinancialGoal::getMonthlySavingPercentage)
                .orElse(defaultPercentage);

        return new FinancialGoalResponseDTO(percentage);
    }

    public FinancialGoalResponseDTO updateGoal(String email, FinancialGoalRequestDTO request) {
        User user = getUserByEmail(email);

        UserFinancialGoal goal = financialGoalRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    UserFinancialGoal newGoal = new UserFinancialGoal();
                    newGoal.setUser(user);
                    return newGoal;
                });

        goal.setMonthlySavingPercentage(request.getPercentage());

        UserFinancialGoal saved = financialGoalRepository.save(goal);

        return new FinancialGoalResponseDTO(saved.getMonthlySavingPercentage());
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }
}