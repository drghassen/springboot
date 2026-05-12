package com.myapps.hub.budget.repository;

import com.myapps.hub.budget.entity.Transaction;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {

    Page<Transaction> findByUserId(Long userId, Pageable pageable);

    List<Transaction> findByUserId(Long userId);

    List<Transaction> findByUserIdAndTransactionDateBetween(Long userId, Instant dateFrom, Instant dateTo);

    Optional<Transaction> findByIdAndUserId(Long id, Long userId);

    Optional<Transaction> findFirstByUserIdAndLabelIgnoreCaseAndAmountAndCategoryAndTransactionDate(
            Long userId,
            String label,
            BigDecimal amount,
            TransactionCategory category,
            Instant transactionDate
    );
}
