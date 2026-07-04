package com.example.expensetracker.service.impl;

import com.example.expensetracker.dto.ExpenseCreateDto;
import com.example.expensetracker.dto.ExpenseDto;
import com.example.expensetracker.dto.ExpenseUpdateDto;
import com.example.expensetracker.model.Budget;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.model.User;
import com.example.expensetracker.repository.BudgetRepository;
import com.example.expensetracker.repository.CategoryRepository;
import com.example.expensetracker.repository.ExpenseRepository;
import com.example.expensetracker.repository.UserRepository;
import com.example.expensetracker.service.ExpenseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;

    @Autowired
    public ExpenseServiceImpl(ExpenseRepository expenseRepository, UserRepository userRepository, CategoryRepository categoryRepository, BudgetRepository budgetRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
    }

    @Override
    public ExpenseDto create(ExpenseCreateDto dto) {
        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Category category = categoryRepository.findById(dto.getCategoryId()).orElseThrow(() -> new IllegalArgumentException("Category not found"));
        Budget budget = null;
        if (dto.getBudgetId() != null) {
            budget = budgetRepository.findById(dto.getBudgetId()).orElse(null);
        }

        Expense e = Expense.builder()
                .amount(dto.getAmount())
                .currency(dto.getCurrency())
                .description(dto.getDescription())
                .incurredAt(dto.getIncurredAt().atZone(ZoneId.systemDefault()).toInstant())
                .createdAt(java.time.Instant.now())
                .user(user)
                .category(category)
                .budget(budget)
                .build();

        Expense saved = expenseRepository.save(e);
        return toDto(saved);
    }

    @Override
    public ExpenseDto getById(Long id) {
        return expenseRepository.findById(id).map(this::toDto).orElse(null);
    }

    @Override
    public Page<ExpenseDto> list(Pageable pageable) {
        Page<Expense> page = expenseRepository.findAll(pageable);
        return new PageImpl<>(page.getContent().stream().map(this::toDto).collect(Collectors.toList()), pageable, page.getTotalElements());
    }

    @Override
    public ExpenseDto update(Long id, ExpenseUpdateDto dto) {
        return expenseRepository.findById(id).map(e -> {
            if (dto.getAmount() != null) e.setAmount(dto.getAmount());
            if (dto.getDescription() != null) e.setDescription(dto.getDescription());
            if (dto.getIncurredAt() != null) e.setIncurredAt(dto.getIncurredAt().atZone(ZoneId.systemDefault()).toInstant());
            if (dto.getCategoryId() != null) e.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(e.getCategory()));
            if (dto.getBudgetId() != null) e.setBudget(budgetRepository.findById(dto.getBudgetId()).orElse(e.getBudget()));
            e.setUpdatedAt(java.time.Instant.now());
            return toDto(expenseRepository.save(e));
        }).orElse(null);
    }

    @Override
    public void delete(Long id) {
        expenseRepository.deleteById(id);
    }

    @Override
    public List<ExpenseDto> listByUser(Long userId, Pageable pageable) {
        List<Expense> list = expenseRepository.findByUserId(userId);
        return list.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public Map<String, String> monthlySummary(Long userId, YearMonth month) {
        // Simple placeholder summary: total amount as string
        java.time.Instant start = month.atDay(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant();
        java.time.Instant end = month.atEndOfMonth().atTime(23,59,59).atZone(java.time.ZoneId.systemDefault()).toInstant();
        List<Expense> list = expenseRepository.findByUserIdAndIncurredAtBetween(userId, start, end);
        java.math.BigDecimal total = list.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("month", month.toString(), "total", total.toPlainString());
    }

    private ExpenseDto toDto(Expense e) {
        return ExpenseDto.builder()
                .id(e.getId())
                .amount(e.getAmount())
                .currency(e.getCurrency())
                .description(e.getDescription())
                .incurredAt(e.getIncurredAt() != null ? java.time.LocalDateTime.ofInstant(e.getIncurredAt(), ZoneId.systemDefault()) : null)
                .userId(e.getUser() != null ? e.getUser().getId() : null)
                .categoryId(e.getCategory() != null ? e.getCategory().getId() : null)
                .budgetId(e.getBudget() != null ? e.getBudget().getId() : null)
                .build();
    }
}
