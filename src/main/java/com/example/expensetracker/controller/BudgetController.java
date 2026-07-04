package com.example.expensetracker.controller;

import com.example.expensetracker.dto.BudgetCreateDto;
import com.example.expensetracker.dto.BudgetDto;
import com.example.expensetracker.model.Budget;
import com.example.expensetracker.repository.BudgetRepository;
import com.example.expensetracker.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    @Autowired
    public BudgetController(BudgetRepository budgetRepository, UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<BudgetDto> create(@Valid @RequestBody BudgetCreateDto dto) {
        var user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Budget b = Budget.builder()
                .name(dto.getName())
                .amount(dto.getAmount())
                .currency(dto.getCurrency())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .user(user)
                .build();
        Budget saved = budgetRepository.save(b);
        return ResponseEntity.ok(new BudgetDto(saved.getId(), saved.getName(), saved.getAmount(), saved.getCurrency(), saved.getStartDate(), saved.getEndDate(), user.getId()));
    }

    @GetMapping
    public ResponseEntity<List<BudgetDto>> list(@RequestParam(required = false) Long userId) {
        List<Budget> list = userId == null ? budgetRepository.findAll() : budgetRepository.findByUserId(userId);
        List<BudgetDto> dtos = list.stream().map(b -> new BudgetDto(b.getId(), b.getName(), b.getAmount(), b.getCurrency(), b.getStartDate(), b.getEndDate(), b.getUser() != null ? b.getUser().getId() : null)).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BudgetDto> get(@PathVariable Long id) {
        return budgetRepository.findById(id).map(b -> ResponseEntity.ok(new BudgetDto(b.getId(), b.getName(), b.getAmount(), b.getCurrency(), b.getStartDate(), b.getEndDate(), b.getUser() != null ? b.getUser().getId() : null))).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetDto> update(@PathVariable Long id, @Valid @RequestBody BudgetCreateDto dto) {
        return budgetRepository.findById(id).map(b -> {
            b.setName(dto.getName());
            b.setAmount(dto.getAmount());
            b.setCurrency(dto.getCurrency());
            b.setStartDate(dto.getStartDate());
            b.setEndDate(dto.getEndDate());
            var saved = budgetRepository.save(b);
            return ResponseEntity.ok(new BudgetDto(saved.getId(), saved.getName(), saved.getAmount(), saved.getCurrency(), saved.getStartDate(), saved.getEndDate(), saved.getUser() != null ? saved.getUser().getId() : null));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        budgetRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/spent")
    public ResponseEntity<String> spent(@PathVariable Long id) {
        // Simple implementation omitted; can be computed via ExpenseRepository
        return ResponseEntity.ok("0.00");
    }
}
