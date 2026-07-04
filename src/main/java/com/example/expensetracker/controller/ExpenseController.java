package com.example.expensetracker.controller;

import com.example.expensetracker.dto.ExpenseCreateDto;
import com.example.expensetracker.dto.ExpenseDto;
import com.example.expensetracker.dto.ExpenseUpdateDto;
import com.example.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    @Autowired
    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseDto> create(@Valid @RequestBody ExpenseCreateDto dto) {
        return ResponseEntity.ok(expenseService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDto> get(@PathVariable Long id) {
        ExpenseDto e = expenseService.getById(id);
        if (e == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(e);
    }

    @GetMapping
    public ResponseEntity<Page<ExpenseDto>> list(Pageable pageable) {
        return ResponseEntity.ok(expenseService.list(pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDto> update(@PathVariable Long id, @Valid @RequestBody ExpenseUpdateDto dto) {
        ExpenseDto e = expenseService.update(id, dto);
        if (e == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        expenseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ExpenseDto>> listByUser(@PathVariable Long userId, Pageable pageable) {
        return ResponseEntity.ok(expenseService.listByUser(userId, pageable));
    }

    @GetMapping("/summary/monthly")
    public ResponseEntity<Map<String, String>> monthlySummary(@RequestParam Long userId, @RequestParam String month) {
        YearMonth ym = YearMonth.parse(month);
        return ResponseEntity.ok(expenseService.monthlySummary(userId, ym));
    }
}
