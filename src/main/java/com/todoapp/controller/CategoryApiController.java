package com.todoapp.controller;

import com.todoapp.model.Category;
import com.todoapp.model.User;
import com.todoapp.service.CategoryService;
import com.todoapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryApiController {

    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryApiController(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    /**
     * Récupère toutes les catégories de l'utilisateur courant
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok(categoryService.getAllCategoriesByUser(currentUser));
    }

    /**
     * Récupère une catégorie par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        return ResponseEntity.ok(categoryService.getCategoryById(id, currentUser));
    }

    /**
     * Crée une nouvelle catégorie
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@Valid @RequestBody Category category) {
        User currentUser = userService.getCurrentUser();
        Category createdCategory = categoryService.createCategory(category, currentUser);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    /**
     * Met à jour une catégorie existante
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody Category categoryDetails) {
        User currentUser = userService.getCurrentUser();
        Category updatedCategory = categoryService.updateCategory(id, categoryDetails, currentUser);
        return ResponseEntity.ok(updatedCategory);
    }

    /**
     * Supprime une catégorie
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        User currentUser = userService.getCurrentUser();
        categoryService.deleteCategory(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}