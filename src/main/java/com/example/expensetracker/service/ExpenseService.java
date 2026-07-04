package com.example.expensetracker.service;

import com.example.expensetracker.dto.ExpenseCreateDto;
import com.example.expensetracker.dto.ExpenseDto;
import com.example.expensetracker.dto.ExpenseUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface ExpenseService {
    ExpenseDto create(ExpenseCreateDto dto);
    ExpenseDto getById(Long id);
    Page<ExpenseDto> list(Pageable pageable);
    ExpenseDto update(Long id, ExpenseUpdateDto dto);
    void delete(Long id);
    List<ExpenseDto> listByUser(Long userId, Pageable pageable);
    Map<String, String> monthlySummary(Long userId, YearMonth month);
}
