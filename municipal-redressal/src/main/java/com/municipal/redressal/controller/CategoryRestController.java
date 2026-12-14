package com.municipal.redressal.controller;

import com.municipal.redressal.entity.Category;
import com.municipal.redressal.service.MasterDataService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryRestController {

    private final MasterDataService masterService;

    public CategoryRestController(MasterDataService masterService) {
        this.masterService = masterService;
    }

    @GetMapping
    public List<Category> getAll() {
        return masterService.getAllCategories();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Category> getById(@PathVariable Long id) {
        return ResponseEntity.ok(masterService.getCategoryById(id));
    }

    @PostMapping
    public ResponseEntity<Category> create(@Valid @RequestBody Category category) {
        category.setId(null);
        return ResponseEntity.ok(masterService.saveCategory(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Category> update(@PathVariable Long id, @Valid @RequestBody Category category) {
        Category existing = masterService.getCategoryById(id);
        existing.setCategoryName(category.getCategoryName());
        existing.setDefaultSlaHours(category.getDefaultSlaHours());
        return ResponseEntity.ok(masterService.saveCategory(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        masterService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}