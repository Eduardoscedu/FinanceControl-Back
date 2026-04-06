package com.FinControll.financecontrol.repository;

import com.FinControll.financecontrol.entity.Category;
import com.FinControll.financecontrol.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUserId(Long userId);

    List<Category> findByUserIdAndType(Long userId, TransactionType type);

    Optional<Category> findByIdAndUserId(Long id, Long userId);

    boolean existsByNameIgnoreCaseAndTypeAndUserId(String name, TransactionType type, Long userId);
}