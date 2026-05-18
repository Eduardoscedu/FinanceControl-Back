package com.FinControll.financecontrol.service;

import com.FinControll.financecontrol.dto.CategorySummaryResponseDTO;
import com.FinControll.financecontrol.dto.MonthlySummaryResponseDTO;
import com.FinControll.financecontrol.dto.SavingSuggestionResponseDTO;
import com.FinControll.financecontrol.dto.SpendingAlertResponseDTO;
import com.FinControll.financecontrol.dto.TransactionRequestDTO;
import com.FinControll.financecontrol.dto.TransactionResponseDTO;
import com.FinControll.financecontrol.dto.TransactionBatchRequestDTO;
import com.FinControll.financecontrol.entity.Category;
import com.FinControll.financecontrol.entity.Transaction;
import com.FinControll.financecontrol.entity.User;
import com.FinControll.financecontrol.enums.TransactionType;
import com.FinControll.financecontrol.exception.BusinessException;
import com.FinControll.financecontrol.exception.ResourceNotFoundException;
import com.FinControll.financecontrol.repository.CategoryRepository;
import com.FinControll.financecontrol.repository.TransactionRepository;
import com.FinControll.financecontrol.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              UserRepository userRepository,
                              CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public TransactionResponseDTO create(String email, TransactionRequestDTO request) {
        User user = getUserByEmail(email);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (request.getType() != category.getType()) {
            throw new BusinessException("O tipo da transação deve ser igual ao tipo da categoria");
        }

        Transaction transaction = new Transaction();
        transaction.setDescription(request.getDescription());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setUser(user);
        transaction.setCategory(category);

        Transaction savedTransaction = transactionRepository.save(transaction);

        return toResponse(savedTransaction);
    }

    public List<TransactionResponseDTO> findAll(String email) {
        User user = getUserByEmail(email);

        return transactionRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponseDTO findById(String email, Long id) {
        User user = getUserByEmail(email);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada"));

        validateOwnership(user, transaction);

        return toResponse(transaction);
    }

    public TransactionResponseDTO update(String email, Long id, TransactionRequestDTO request) {
        User user = getUserByEmail(email);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada"));

        validateOwnership(user, transaction);

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (request.getType() != category.getType()) {
            throw new BusinessException("O tipo da transação deve ser igual ao tipo da categoria");
        }

        transaction.setDescription(request.getDescription());
        transaction.setAmount(request.getAmount());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setUser(user);
        transaction.setCategory(category);

        Transaction updatedTransaction = transactionRepository.save(transaction);

        return toResponse(updatedTransaction);
    }
    public void delete(String email, Long id) {
        User user = getUserByEmail(email);

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada"));

        validateOwnership(user, transaction);

        transaction.setActive(false);
        transactionRepository.save(transaction);
    }

    public List<TransactionResponseDTO> findMyTransactions(String email) {
        User user = getUserByEmail(email);

        return transactionRepository.findByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<TransactionResponseDTO> findMyTransactionsByMonth(String email, int month, int year) {
        User user = getUserByEmail(email);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        return transactionRepository.findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MonthlySummaryResponseDTO getMyMonthlySummary(String email, int month, int year) {
        User user = getUserByEmail(email);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> allTransactions = transactionRepository.findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate);

        List<Transaction> incomes = allTransactions.stream()
                .filter(t -> t.getCategory().getType() == TransactionType.INCOME)
                .toList();

        List<Transaction> expenses = allTransactions.stream()
                .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                .toList();

        BigDecimal totalIncome = incomes.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = expenses.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal balance = totalIncome.subtract(totalExpense);
        long transactionCount = incomes.size() + expenses.size();

        return new MonthlySummaryResponseDTO(
                user.getId(),
                month,
                year,
                totalIncome,
                totalExpense,
                balance,
                transactionCount
        );
    }

    public List<CategorySummaryResponseDTO> getMyCategorySummary(String email, int month, int year) {
        User user = getUserByEmail(email);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> transactions = transactionRepository.findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate)
                .stream()
                .filter(t -> t.getCategory().getType() == TransactionType.EXPENSE)
                .toList();

        Map<Long, CategorySummaryResponseDTO> summaryMap = new LinkedHashMap<>();

        for (Transaction transaction : transactions) {
            Long categoryId = transaction.getCategory().getId();

            if (!summaryMap.containsKey(categoryId)) {
                summaryMap.put(categoryId, new CategorySummaryResponseDTO(
                        transaction.getCategory().getId(),
                        transaction.getCategory().getName(),
                        transaction.getCategory().getType(),
                        transaction.getAmount()
                ));
            } else {
                CategorySummaryResponseDTO current = summaryMap.get(categoryId);

                summaryMap.put(categoryId, new CategorySummaryResponseDTO(
                        current.getCategoryId(),
                        current.getCategoryName(),
                        current.getType(),
                        current.getTotal().add(transaction.getAmount())
                ));
            }
        }

        return summaryMap.values().stream().toList();
    }

    public List<SpendingAlertResponseDTO> getMySpendingAlerts(String email, int month, int year) {
        User user = getUserByEmail(email);

        LocalDate currentStartDate = LocalDate.of(year, month, 1);
        LocalDate currentEndDate = currentStartDate.withDayOfMonth(currentStartDate.lengthOfMonth());

        List<Transaction> currentMonthTransactions = transactionRepository
                .findByUserIdAndTransactionDateBetween(user.getId(), currentStartDate, currentEndDate)
                .stream()
                .filter(transaction -> transaction.getCategory().getType() == TransactionType.EXPENSE)
                .toList();

        Map<Long, BigDecimal> currentMonthTotalsByCategory = new LinkedHashMap<>();

        for (Transaction transaction : currentMonthTransactions) {
            Long categoryId = transaction.getCategory().getId();
            currentMonthTotalsByCategory.put(
                    categoryId,
                    currentMonthTotalsByCategory.getOrDefault(categoryId, BigDecimal.ZERO).add(transaction.getAmount())
            );
        }

        List<SpendingAlertResponseDTO> alerts = new ArrayList<>();

        for (Map.Entry<Long, BigDecimal> entry : currentMonthTotalsByCategory.entrySet()) {
            Long categoryId = entry.getKey();
            BigDecimal currentAmount = entry.getValue();

            BigDecimal totalPreviousThreeMonths = BigDecimal.ZERO;

            for (int i = 1; i <= 3; i++) {
                LocalDate previousMonthDate = currentStartDate.minusMonths(i);
                LocalDate previousStartDate = previousMonthDate.withDayOfMonth(1);
                LocalDate previousEndDate = previousMonthDate.withDayOfMonth(previousMonthDate.lengthOfMonth());

                BigDecimal previousMonthTotal = transactionRepository
                        .findByUserIdAndTransactionDateBetween(user.getId(), previousStartDate, previousEndDate)
                        .stream()
                        .filter(transaction -> transaction.getCategory().getType() == TransactionType.EXPENSE)
                        .filter(transaction -> transaction.getCategory().getId().equals(categoryId))
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                totalPreviousThreeMonths = totalPreviousThreeMonths.add(previousMonthTotal);
            }

            BigDecimal averageLastThreeMonths = totalPreviousThreeMonths
                    .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

            if (averageLastThreeMonths.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal difference = currentAmount.subtract(averageLastThreeMonths);

                BigDecimal percentageAboveAverage = difference
                        .divide(averageLastThreeMonths, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));

                if (percentageAboveAverage.compareTo(BigDecimal.valueOf(20)) > 0) {
                    String categoryName = currentMonthTransactions.stream()
                            .filter(transaction -> transaction.getCategory().getId().equals(categoryId))
                            .map(transaction -> transaction.getCategory().getName())
                            .findFirst()
                            .orElse("Categoria");

                    String message = "Seus gastos com " + categoryName +
                            " estão " + percentageAboveAverage.setScale(2, RoundingMode.HALF_UP) +
                            "% acima da média dos últimos 3 meses.";

                    alerts.add(new SpendingAlertResponseDTO(
                            categoryId,
                            categoryName,
                            currentAmount,
                            averageLastThreeMonths,
                            percentageAboveAverage.setScale(2, RoundingMode.HALF_UP),
                            message
                    ));
                }
            }
        }

        return alerts;
    }

    public List<SavingSuggestionResponseDTO> getMySavingSuggestions(String email, int month, int year) {
        User user = getUserByEmail(email);

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        List<Transaction> expenseTransactions = transactionRepository
                .findByUserIdAndTransactionDateBetween(user.getId(), startDate, endDate)
                .stream()
                .filter(transaction -> transaction.getCategory().getType() == TransactionType.EXPENSE)
                .toList();

        Map<Long, CategorySummaryResponseDTO> summaryMap = new LinkedHashMap<>();

        for (Transaction transaction : expenseTransactions) {
            Long categoryId = transaction.getCategory().getId();

            if (!summaryMap.containsKey(categoryId)) {
                summaryMap.put(categoryId, new CategorySummaryResponseDTO(
                        transaction.getCategory().getId(),
                        transaction.getCategory().getName(),
                        transaction.getCategory().getType(),
                        transaction.getAmount()
                ));
            } else {
                CategorySummaryResponseDTO current = summaryMap.get(categoryId);

                summaryMap.put(categoryId, new CategorySummaryResponseDTO(
                        current.getCategoryId(),
                        current.getCategoryName(),
                        current.getType(),
                        current.getTotal().add(transaction.getAmount())
                ));
            }
        }

        List<CategorySummaryResponseDTO> orderedCategories = summaryMap.values()
                .stream()
                .sorted(Comparator.comparing(CategorySummaryResponseDTO::getTotal).reversed())
                .limit(3)
                .toList();

        List<SavingSuggestionResponseDTO> suggestions = new ArrayList<>();

        for (int i = 0; i < orderedCategories.size(); i++) {
            CategorySummaryResponseDTO category = orderedCategories.get(i);

            String message;
            if (i == 0) {
                message = "Considere revisar seus gastos com " + category.getCategoryName()
                        + ", pois essa foi a categoria com maior impacto no mês.";
            } else {
                message = "Se reduzir parte dos gastos com " + category.getCategoryName()
                        + ", seu saldo mensal pode melhorar.";
            }

            suggestions.add(new SavingSuggestionResponseDTO(
                    category.getCategoryId(),
                    category.getCategoryName(),
                    category.getTotal(),
                    message
            ));
        }

        return suggestions;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado"));
    }

    private void validateOwnership(User user, Transaction transaction) {
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Você não tem permissão para acessar esta transação");
        }
    }


    private TransactionResponseDTO toResponse(Transaction transaction) {
        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getCategory().getType(),
                transaction.getUser().getId(),
                transaction.getUser().getName(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt()
        );
    }

    public List<TransactionResponseDTO> createBatch(String email, TransactionBatchRequestDTO request) {
        User user = getUserByEmail(email);

        Category category = categoryRepository.findByIdAndUserId(request.getCategoryId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (request.getType() != category.getType()) {
            throw new BusinessException("O tipo da transação deve ser igual ao tipo da categoria");
        }

        List<TransactionResponseDTO> createdTransactions = new ArrayList<>();

        for (String monthRef : request.getMonths()) {
            LocalDate date = LocalDate.parse(monthRef + "-01");

            Transaction transaction = new Transaction();
            transaction.setDescription(request.getDescription());
            transaction.setAmount(request.getAmount());
            transaction.setTransactionDate(date);
            transaction.setUser(user);
            transaction.setCategory(category);

            Transaction saved = transactionRepository.save(transaction);
            createdTransactions.add(toResponse(saved));
        }

        return createdTransactions;
    }
}