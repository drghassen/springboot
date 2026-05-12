package com.myapps.hub.budget.service;

import com.myapps.hub.budget.dto.BudgetSummaryDto;
import com.myapps.hub.budget.dto.BudgetComparisonDto;
import com.myapps.hub.budget.dto.MonthlyBudgetRequest;
import com.myapps.hub.budget.dto.MonthlyBudgetResponse;
import com.myapps.hub.budget.dto.RecurringTransactionRequest;
import com.myapps.hub.budget.dto.RecurringTransactionResponse;
import com.myapps.hub.budget.dto.TransactionRequest;
import com.myapps.hub.budget.dto.TransactionResponse;
import com.myapps.hub.budget.entity.MonthlyBudget;
import com.myapps.hub.budget.entity.RecurringTransaction;
import com.myapps.hub.budget.entity.Transaction;
import com.myapps.hub.budget.entity.Transaction.TransactionCategory;
import com.myapps.hub.budget.mapper.TransactionMapper;
import com.myapps.hub.budget.repository.MonthlyBudgetRepository;
import com.myapps.hub.budget.repository.RecurringTransactionRepository;
import com.myapps.hub.budget.repository.TransactionRepository;
import com.myapps.hub.shared.exception.ResourceNotFoundException;
import com.myapps.hub.user.entity.User;
import com.myapps.hub.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final TransactionRepository transactionRepository;
    private final MonthlyBudgetRepository monthlyBudgetRepository;
    private final RecurringTransactionRepository recurringTransactionRepository;
    private final UserService userService;
    private final TransactionMapper transactionMapper;

    @Transactional(readOnly = true)
    public Page<TransactionResponse> findAllForUser(
            Long userId,
            String query,
            TransactionCategory category,
            Instant dateFrom,
            Instant dateTo,
            Pageable pageable
    ) {
        userService.getUserOrThrow(userId);
        return transactionRepository.findAll(transactionFilters(userId, query, category, dateFrom, dateTo), pageable)
                .map(transactionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findByIdForUser(Long userId, Long id) {
        return transactionMapper.toDto(getTransactionOrThrow(userId, id));
    }

    @Transactional(readOnly = true)
    public BudgetSummaryDto getSummary(Long userId) {
        return getSummary(userId, null, null, null);
    }

    @Transactional(readOnly = true)
    public BudgetSummaryDto getSummary(Long userId, TransactionCategory category, Instant dateFrom, Instant dateTo) {
        userService.getUserOrThrow(userId);
        Map<TransactionCategory, BigDecimal> totalsByCategory = new EnumMap<>(TransactionCategory.class);
        for (TransactionCategory knownCategory : TransactionCategory.values()) {
            totalsByCategory.put(knownCategory, BigDecimal.ZERO);
        }

        List<Transaction> transactions = transactionRepository.findAll(transactionFilters(userId, null, category, dateFrom, dateTo));
        transactions.forEach(transaction ->
                totalsByCategory.compute(
                        transaction.getCategory(),
                        (transactionCategory, current) -> current.add(transaction.getAmount())
                )
        );

        BigDecimal totalIncome = totalsByCategory.get(TransactionCategory.INCOME);
        BigDecimal totalExpenses = totalsByCategory.entrySet().stream()
                .filter(entry -> entry.getKey() != TransactionCategory.INCOME)
                .map(Map.Entry::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new BudgetSummaryDto(
                userId,
                totalIncome,
                totalExpenses,
                totalIncome.subtract(totalExpenses),
                totalsByCategory
        );
    }

    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        return transactionRepository.findFirstByUserIdAndLabelIgnoreCaseAndAmountAndCategoryAndTransactionDate(
                        userId,
                        request.label(),
                        request.amount(),
                        request.category(),
                        request.transactionDate()
                )
                .map(transactionMapper::toDto)
                .orElseGet(() -> {
                    User user = userService.getUserOrThrow(userId);
                    Transaction transaction = transactionMapper.toEntity(request);
                    transaction.setUser(user);
                    return transactionMapper.toDto(transactionRepository.save(transaction));
                });
    }

    @Transactional
    public TransactionResponse update(Long userId, Long id, TransactionRequest request) {
        Transaction transaction = getTransactionOrThrow(userId, id);
        transactionMapper.updateEntity(request, transaction);
        return transactionMapper.toDto(transaction);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Transaction transaction = getTransactionOrThrow(userId, id);
        transactionRepository.delete(transaction);
    }

    @Transactional
    public MonthlyBudgetResponse upsertMonthlyBudget(Long userId, MonthlyBudgetRequest request) {
        User user = userService.getUserOrThrow(userId);
        MonthlyBudget budget = monthlyBudgetRepository.findByUserIdAndCategoryAndMonth(userId, request.category(), request.month())
                .orElseGet(MonthlyBudget::new);
        budget.setUser(user);
        budget.setCategory(request.category());
        budget.setMonth(request.month());
        budget.setPlannedAmount(request.plannedAmount());
        return toMonthlyBudgetResponse(monthlyBudgetRepository.save(budget));
    }

    @Transactional(readOnly = true)
    public List<MonthlyBudgetResponse> findMonthlyBudgets(Long userId, String month) {
        userService.getUserOrThrow(userId);
        return monthlyBudgetRepository.findByUserIdAndMonth(userId, month).stream()
                .map(this::toMonthlyBudgetResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BudgetComparisonDto> compareMonthlyBudget(Long userId, String month) {
        userService.getUserOrThrow(userId);
        YearMonth yearMonth = YearMonth.parse(month);
        Instant from = yearMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant to = yearMonth.plusMonths(1).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC).minusMillis(1);
        Map<TransactionCategory, BigDecimal> actualByCategory = new EnumMap<>(TransactionCategory.class);
        transactionRepository.findAll(transactionFilters(userId, null, null, from, to)).forEach(transaction -> {
            if (transaction.getCategory() != TransactionCategory.INCOME) {
                actualByCategory.merge(transaction.getCategory(), transaction.getAmount(), BigDecimal::add);
            }
        });
        return monthlyBudgetRepository.findByUserIdAndMonth(userId, month).stream()
                .map(budget -> {
                    BigDecimal actual = actualByCategory.getOrDefault(budget.getCategory(), BigDecimal.ZERO);
                    return new BudgetComparisonDto(
                            budget.getCategory(),
                            budget.getMonth(),
                            budget.getPlannedAmount(),
                            actual,
                            budget.getPlannedAmount().subtract(actual)
                    );
                })
                .sorted(Comparator.comparing(comparison -> comparison.category().name()))
                .toList();
    }

    @Transactional
    public RecurringTransactionResponse createRecurringTransaction(Long userId, RecurringTransactionRequest request) {
        User user = userService.getUserOrThrow(userId);
        RecurringTransaction recurringTransaction = new RecurringTransaction();
        recurringTransaction.setUser(user);
        recurringTransaction.setLabel(request.label());
        recurringTransaction.setAmount(request.amount());
        recurringTransaction.setCategory(request.category());
        recurringTransaction.setRecurrenceType(request.recurrenceType());
        recurringTransaction.setNextRunDate(request.nextRunDate());
        recurringTransaction.setActive(request.active() == null || request.active());
        return toRecurringTransactionResponse(recurringTransactionRepository.save(recurringTransaction));
    }

    @Transactional(readOnly = true)
    public List<RecurringTransactionResponse> findRecurringTransactions(Long userId) {
        userService.getUserOrThrow(userId);
        return recurringTransactionRepository.findByUserIdOrderByNextRunDateAsc(userId).stream()
                .map(this::toRecurringTransactionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public String exportTransactionsCsv(Long userId, TransactionCategory category, Instant dateFrom, Instant dateTo) {
        userService.getUserOrThrow(userId);
        StringBuilder csv = new StringBuilder("id,label,amount,category,transactionDate,createdAt\n");
        transactionRepository.findAll(transactionFilters(userId, null, category, dateFrom, dateTo)).forEach(transaction ->
                csv.append(transaction.getId()).append(',')
                        .append(escapeCsv(transaction.getLabel())).append(',')
                        .append(transaction.getAmount()).append(',')
                        .append(transaction.getCategory()).append(',')
                        .append(transaction.getTransactionDate()).append(',')
                        .append(transaction.getCreatedAt()).append('\n')
        );
        return csv.toString();
    }

    private Transaction getTransactionOrThrow(Long userId, Long id) {
        return transactionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
    }

    private MonthlyBudgetResponse toMonthlyBudgetResponse(MonthlyBudget budget) {
        return new MonthlyBudgetResponse(
                budget.getId(),
                budget.getUser().getId(),
                budget.getCategory(),
                budget.getMonth(),
                budget.getPlannedAmount()
        );
    }

    private RecurringTransactionResponse toRecurringTransactionResponse(RecurringTransaction recurringTransaction) {
        return new RecurringTransactionResponse(
                recurringTransaction.getId(),
                recurringTransaction.getUser().getId(),
                recurringTransaction.getLabel(),
                recurringTransaction.getAmount(),
                recurringTransaction.getCategory(),
                recurringTransaction.getRecurrenceType(),
                recurringTransaction.getNextRunDate(),
                recurringTransaction.isActive()
        );
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private Specification<Transaction> transactionFilters(
            Long userId,
            String query,
            TransactionCategory category,
            Instant dateFrom,
            Instant dateTo
    ) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            var predicate = criteriaBuilder.equal(root.get("user").get("id"), userId);
            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase(Locale.ROOT).trim() + "%";
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("label")), pattern)
                );
            }
            if (category != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("category"), category));
            }
            if (dateFrom != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.greaterThanOrEqualTo(root.get("transactionDate"), dateFrom));
            }
            if (dateTo != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.lessThanOrEqualTo(root.get("transactionDate"), dateTo));
            }
            return predicate;
        };
    }
}
