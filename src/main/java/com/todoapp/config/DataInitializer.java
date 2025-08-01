package com.todoapp.config;

import com.todoapp.model.Category;
import com.todoapp.model.User;
import com.todoapp.repository.CategoryRepository;
import com.todoapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Collections;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, CategoryRepository categoryRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Vérifier si l'utilisateur admin existe déjà
            if (!userRepository.existsByUsername("admin")) {
                // Créer l'utilisateur admin
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setEmail("admin@example.com");
                adminUser.setPassword(passwordEncoder.encode("admin"));
                adminUser.setRoles(Collections.singletonList("ADMIN"));
                adminUser.setEnabled(true);
                
                // Sauvegarder l'utilisateur admin
                adminUser = userRepository.save(adminUser);
                
                // Créer des catégories par défaut pour l'utilisateur admin
                createDefaultCategories(categoryRepository, adminUser);
                
                System.out.println("Utilisateur admin et catégories par défaut créés avec succès.");
            } else {
                System.out.println("L'utilisateur admin existe déjà.");
                
                // Vérifier si des catégories existent déjà pour l'utilisateur admin
                User adminUser = userRepository.findByUsername("admin").orElseThrow();
                if (categoryRepository.findByUserOrderByNameAsc(adminUser).isEmpty()) {
                    createDefaultCategories(categoryRepository, adminUser);
                    System.out.println("Catégories par défaut créées pour l'utilisateur admin existant.");
                }
            }
        };
    }
    
    /**
     * Crée des catégories par défaut pour un utilisateur
     */
    private void createDefaultCategories(CategoryRepository categoryRepository, User user) {
        // Créer des catégories par défaut
        Category workCategory = new Category();
        workCategory.setName("Travail");
        workCategory.setDescription("Tâches professionnelles");
        workCategory.setColor("#4a6da7");
        workCategory.setUser(user);
        
        Category personalCategory = new Category();
        personalCategory.setName("Personnel");
        personalCategory.setDescription("Tâches personnelles");
        personalCategory.setColor("#5cb85c");
        personalCategory.setUser(user);
        
        Category urgentCategory = new Category();
        urgentCategory.setName("Urgent");
        urgentCategory.setDescription("Tâches urgentes");
        urgentCategory.setColor("#d9534f");
        urgentCategory.setUser(user);
        
        Category shoppingCategory = new Category();
        shoppingCategory.setName("Courses");
        shoppingCategory.setDescription("Liste de courses");
        shoppingCategory.setColor("#f0ad4e");
        shoppingCategory.setUser(user);
        
        // Sauvegarder les catégories
        categoryRepository.saveAll(Arrays.asList(workCategory, personalCategory, urgentCategory, shoppingCategory));
    }
}