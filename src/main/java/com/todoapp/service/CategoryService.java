package com.todoapp.service;

import com.todoapp.exception.TodoException;
import com.todoapp.model.Category;
import com.todoapp.model.User;
import com.todoapp.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Récupère toutes les catégories d'un utilisateur
     */
    public List<Category> getAllCategoriesByUser(User user) {
        return categoryRepository.findByUserOrderByNameAsc(user);
    }

    /**
     * Crée une nouvelle catégorie
     */
    public Category createCategory(Category category, User user) {
        // Vérifier si une catégorie avec le même nom existe déjà pour cet utilisateur
        if (categoryRepository.existsByNameAndUser(category.getName(), user)) {
            throw new TodoException.DuplicateCategoryException(category.getName());
        }
        
        category.setUser(user);
        return categoryRepository.save(category);
    }

    /**
     * Récupère une catégorie par son ID
     */
    public Category getCategoryById(Long id, User user) {
        Objects.requireNonNull(id, "L'ID de la catégorie ne peut pas être null");
        Objects.requireNonNull(user, "L'utilisateur ne peut pas être null");
        
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new TodoException.CategoryNotFoundException(id));

        // Vérifier que la catégorie appartient à l'utilisateur actuel
        if (!category.getUser().getId().equals(user.getId())) {
            throw new TodoException.UnauthorizedCategoryAccessException();
        }

        return category;
    }

    /**
     * Met à jour une catégorie existante
     */
    public Category updateCategory(Long id, Category categoryDetails, User user) {
        Objects.requireNonNull(id, "L'ID de la catégorie ne peut pas être null");
        Objects.requireNonNull(categoryDetails, "Les détails de la catégorie ne peuvent pas être null");
        Objects.requireNonNull(user, "L'utilisateur ne peut pas être null");
        
        Category category = getCategoryById(id, user);
        
        // Vérifier si le nouveau nom existe déjà pour une autre catégorie de cet utilisateur
        if (!category.getName().equals(categoryDetails.getName()) && 
                categoryRepository.existsByNameAndUser(categoryDetails.getName(), user)) {
            throw new TodoException.DuplicateCategoryException(categoryDetails.getName());
        }
        
        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());
        category.setColor(categoryDetails.getColor());
        
        return categoryRepository.save(category);
    }

    /**
     * Supprime une catégorie
     */
    public void deleteCategory(Long id, User user) {
        Category category = getCategoryById(id, user);
        categoryRepository.delete(category);
    }
}