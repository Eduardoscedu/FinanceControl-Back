package com.FinControll.financecontrol.repository;

import com.FinControll.financecontrol.entity.Transaction;
import com.FinControll.financecontrol.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndTransactionDateBetween(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query(value = """
        SELECT t.*
        FROM transactions t
        INNER JOIN categories c ON c.id = t.category_id
        WHERE t.user_id = :userId
          AND t.transaction_date BETWEEN :startDate AND :endDate
          AND c.type = :type
          AND t.active = true
        """, nativeQuery = true)
    List<Transaction> findByUserIdAndTransactionDateBetweenAndType(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("type") String type
    );

    List<Transaction> findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(
            Long userId,
            LocalDate startDate,
            LocalDate endDate
    );
}