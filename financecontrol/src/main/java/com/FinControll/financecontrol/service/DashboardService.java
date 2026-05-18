package com.FinControll.financecontrol.service;

import com.FinControll.financecontrol.dto.CategoryChartItemDTO;
import com.FinControll.financecontrol.dto.DashboardChartResponseDTO;
import com.FinControll.financecontrol.dto.MonthlyChartItemDTO;
import com.FinControll.financecontrol.dto.TypeSourceChartItemDTO;
import com.FinControll.financecontrol.entity.Transaction;
import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.enums.TransactionType;
import com.FinControll.financecontrol.exception.ResourceNotFoundException;
import com.FinControll.financecontrol.repository.TransactionRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    public DashboardService(UserRepository userRepository,
                            TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }


    public Map<String, Object> getResumo(String email, int month, int year) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> allTransactions = transactionRepository.findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate);

        BigDecimal income = allTransactions.stream()
                .filter(t -> t.getCategory().getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expenses = allTransactions.stream()
                .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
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

    public DashboardChartResponseDTO getCharts(String email, int year, int month) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        List<MonthlyChartItemDTO> monthlyData = buildMonthlyData(user.getId(), year);
        List<CategoryChartItemDTO> categoryData = buildCategoryData(user.getId(), year, month);
        List<TypeSourceChartItemDTO> incomeSourceData = buildIncomeSourceData(user.getId(), year, month);

        return new DashboardChartResponseDTO(monthlyData, categoryData, incomeSourceData);
    }

    private List<MonthlyChartItemDTO> buildMonthlyData(Long userId, int year) {
        List<MonthlyChartItemDTO> result = new ArrayList<>();
        String[] labels = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};

        for (int month = 1; month <= 12; month++) {
            LocalDate start = LocalDate.of(year, month, 1);
            LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

            List<Transaction> allTransactions = transactionRepository.findByUserIdAndTransactionDateBetween(userId, start, end);

            BigDecimal incomeTotal = allTransactions.stream()
                    .filter(t -> t.getCategory().getType() == TransactionType.INCOME)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal expenseTotal = allTransactions.stream()
                    .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(new MonthlyChartItemDTO(labels[month - 1], incomeTotal, expenseTotal));
        }

        return result;
    }

    private List<CategoryChartItemDTO> buildCategoryData(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Transaction> expenses = transactionRepository.findByUserIdAndTransactionDateBetween(userId, start, end)
                .stream()
                .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                .toList();

        Map<String, BigDecimal> grouped = new LinkedHashMap<>();

        for (Transaction transaction : expenses) {
            String categoryName = transaction.getCategory().getName();
            grouped.put(
                    categoryName,
                    grouped.getOrDefault(categoryName, BigDecimal.ZERO).add(transaction.getAmount())
            );
        }

        return grouped.entrySet().stream()
                .map(entry -> new CategoryChartItemDTO(entry.getKey(), entry.getValue()))
                .toList();
    }

    private List<TypeSourceChartItemDTO> buildIncomeSourceData(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        List<Transaction> incomes = transactionRepository.findByUserIdAndTransactionDateBetween(userId, start, end)
                .stream()
                .filter(t -> t.getCategory().getType() == TransactionType.INCOME)
                .toList();

        Map<String, BigDecimal> grouped = new LinkedHashMap<>();

        for (Transaction transaction : incomes) {
            String categoryName = transaction.getCategory().getName();
            grouped.put(
                    categoryName,
                    grouped.getOrDefault(categoryName, BigDecimal.ZERO).add(transaction.getAmount())
            );
        }

        return grouped.entrySet().stream()
                .map(entry -> new TypeSourceChartItemDTO(entry.getKey(), entry.getValue()))
                .toList();
    }
}