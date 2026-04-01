package com.FinControll.financecontrol.repository;

import com.FinControll.financecontrol.entity.Transaction;
import com.FinControll.financecontrol.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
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

    @Query("select coalesce(sum(t.amount), 0) from Transaction t where t.user.id = :userId and t.type = :type")
    BigDecimal sumByUserIdAndType(Long userId, TransactionType type);
}