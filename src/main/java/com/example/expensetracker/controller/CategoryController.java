package com.example.expensetracker.controller;

import com.example.expensetracker.dto.CategoryCreateDto;
import com.example.expensetracker.dto.CategoryDto;
import com.example.expensetracker.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @PostMapping
    public ResponseEntity<CategoryDto> create(@Valid @RequestBody CategoryCreateDto dto) {
        var cat = categoryRepository.save(
                com.example.expensetracker.model.Category.builder().name(dto.getName()).description(dto.getDescription()).build()
        );
        return ResponseEntity.ok(new CategoryDto(cat.getId(), cat.getName(), cat.getDescription()));
    }

    @GetMapping
    public ResponseEntity<List<CategoryDto>> list() {
        var list = categoryRepository.findAll().stream().map(c -> new CategoryDto(c.getId(), c.getName(), c.getDescription())).collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> get(@PathVariable Long id) {
        return categoryRepository.findById(id).map(c -> ResponseEntity.ok(new CategoryDto(c.getId(), c.getName(), c.getDescription()))).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> update(@PathVariable Long id, @Valid @RequestBody CategoryCreateDto dto) {
        return categoryRepository.findById(id).map(c -> {
            c.setName(dto.getName());
            c.setDescription(dto.getDescription());
            var saved = categoryRepository.save(c);
            return ResponseEntity.ok(new CategoryDto(saved.getId(), saved.getName(), saved.getDescription()));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
