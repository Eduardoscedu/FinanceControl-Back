package com.FinControll.financecontrol.repository;

import com.FinControll.financecontrol.entity.Transaction;
import com.FinControll.financecontrol.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndTransactionDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<Transaction> findByUserIdAndTransactionDateBetweenAndType(
            Long userId,
            LocalDate startDate,
            LocalDate endDate,
            TransactionType type
    );

    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );
}