package com.myapps.hub.budget.repository;

import com.myapps.hub.budget.entity.RecurringTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Long> {

    List<RecurringTransaction> findByUserIdOrderByNextRunDateAsc(Long userId);
}
