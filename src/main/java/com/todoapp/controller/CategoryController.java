package com.todoapp.controller;

import com.todoapp.exception.TodoException;
import com.todoapp.model.Category;
import com.todoapp.model.User;
import com.todoapp.service.CategoryService;
import com.todoapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final UserService userService;

    public CategoryController(CategoryService categoryService, UserService userService) {
        this.categoryService = categoryService;
        this.userService = userService;
    }

    /**
     * Affiche la liste des catégories
     */
    @GetMapping
    public String listCategories(Model model) {
        User currentUser = userService.getCurrentUser();
        List<Category> categories = categoryService.getAllCategoriesByUser(currentUser);
        
        model.addAttribute("categories", categories);
        model.addAttribute("newCategory", new Category());
        return "categories";
    }

    /**
     * Crée une nouvelle catégorie
     */
    @PostMapping
    public String createCategory(@Valid @ModelAttribute("newCategory") Category category,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "categories";
        }
        
        User currentUser = userService.getCurrentUser();
        
        try {
            categoryService.createCategory(category, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Catégorie créée avec succès");
        } catch (TodoException.DuplicateCategoryException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/categories";
    }

    /**
     * Affiche le formulaire d'édition d'une catégorie
     */
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        User currentUser = userService.getCurrentUser();
        
        try {
            Category category = categoryService.getCategoryById(id, currentUser);
            model.addAttribute("category", category);
            return "edit-category";
        } catch (TodoException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "redirect:/categories";
        }
    }

    /**
     * Met à jour une catégorie existante
     */
    @PostMapping("/{id}")
    public String updateCategory(@PathVariable Long id,
                               @Valid @ModelAttribute("category") Category category,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "edit-category";
        }
        
        User currentUser = userService.getCurrentUser();
        
        try {
            categoryService.updateCategory(id, category, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Catégorie mise à jour avec succès");
        } catch (TodoException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/categories";
    }

    /**
     * Supprime une catégorie
     */
    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User currentUser = userService.getCurrentUser();
        
        try {
            categoryService.deleteCategory(id, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "Catégorie supprimée avec succès");
        } catch (TodoException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/categories";
    }
}