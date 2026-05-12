package com.myapps.hub.budget.repository;

import com.myapps.hub.budget.entity.MonthlyBudget;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonthlyBudgetRepository extends JpaRepository<MonthlyBudget, Long> {

    List<MonthlyBudget> findByUserIdAndMonth(Long userId, String month);

    Optional<MonthlyBudget> findByUserIdAndCategoryAndMonth(Long userId, TransactionCategory category, String month);
}
