package com.FinControll.financecontrol.repository;

import com.FinControll.financecontrol.entity.UserFinancialGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserFinancialGoalRepository extends JpaRepository<UserFinancialGoal, Long> {

    Optional<UserFinancialGoal> findByUserId(Long userId);
}