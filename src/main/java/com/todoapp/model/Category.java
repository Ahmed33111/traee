package com.todoapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de la catégorie est obligatoire")
    @Size(min = 1, max = 50, message = "Le nom de la catégorie doit contenir entre 1 et 50 caractères")
    private String name;
    
    @Size(max = 255, message = "La description ne peut pas dépasser 255 caractères")
    private String description;
    
    private String color = "#4a76a8"; // Couleur par défaut
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Todo> todos = new ArrayList<>();
    
    // Constructeur pratique
    public Category(String name, String color) {
        this.name = name;
        this.color = color;
    }
    
    // Méthode utilitaire pour ajouter une tâche à cette catégorie
    public void addTodo(Todo todo) {
        todos.add(todo);
        todo.setCategory(this);
    }
    
    // Méthode utilitaire pour supprimer une tâche de cette catégorie
    public void removeTodo(Todo todo) {
        todos.remove(todo);
        todo.setCategory(null);
    }
}