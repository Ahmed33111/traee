package com.todoapp.controller;

import com.todoapp.model.Todo;
import com.todoapp.model.User;
import com.todoapp.service.TodoService;
import com.todoapp.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur REST pour les opérations sur les tâches
 * Fournit une API pour les applications clientes
 */
@RestController
@RequestMapping("/api/todos")
public class TodoApiController {

    private final TodoService todoService;
    private final UserService userService;

    public TodoApiController(TodoService todoService, UserService userService) {
        this.todoService = todoService;
        this.userService = userService;
    }

    /**
     * Récupère toutes les tâches de l'utilisateur actuel
     */
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos(
            @RequestParam(value = "filter", defaultValue = "all") String filter) {
        User currentUser = getCurrentUser();
        List<Todo> todos;

        switch (filter) {
            case "active":
                todos = todoService.getTodosByUserAndStatus(currentUser, false);
                break;
            case "completed":
                todos = todoService.getTodosByUserAndStatus(currentUser, true);
                break;
            default:
                todos = todoService.getAllTodosByUser(currentUser);
                break;
        }

        return ResponseEntity.ok(todos);
    }

    /**
     * Récupère une tâche spécifique par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable Long id) {
        try {
            User currentUser = getCurrentUser();
            Todo todo = todoService.getTodoById(id, currentUser);
            return ResponseEntity.ok(todo);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Crée une nouvelle tâche
     */
    @PostMapping
    public ResponseEntity<Todo> createTodo(@RequestBody Todo todo) {
        User currentUser = getCurrentUser();
        Todo createdTodo = todoService.createTodo(todo, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTodo);
    }

    /**
     * Met à jour une tâche existante
     */
    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable Long id, @RequestBody Todo todoDetails) {
        try {
            User currentUser = getCurrentUser();
            Todo updatedTodo = todoService.updateTodo(id, todoDetails, currentUser);
            return ResponseEntity.ok(updatedTodo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Supprime une tâche
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        try {
            User currentUser = getCurrentUser();
            todoService.deleteTodo(id, currentUser);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Bascule le statut d'une tâche (complétée/non complétée)
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Todo> toggleTodoStatus(@PathVariable Long id) {
        try {
            User currentUser = getCurrentUser();
            Todo updatedTodo = todoService.toggleTodoStatus(id, currentUser);
            return ResponseEntity.ok(updatedTodo);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Supprime toutes les tâches complétées
     */
    @DeleteMapping("/clear-completed")
    public ResponseEntity<Void> clearCompletedTodos() {
        User currentUser = getCurrentUser();
        todoService.clearCompletedTodos(currentUser);
        return ResponseEntity.noContent().build();
    }

    /**
     * Récupère les statistiques des tâches
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTodoStats() {
        User currentUser = getCurrentUser();
        long activeCount = todoService.countActiveTodos(currentUser);
        long completedCount = todoService.countCompletedTodos(currentUser);
        long totalCount = activeCount + completedCount;

        Map<String, Object> stats = new HashMap<>();
        stats.put("active", activeCount);
        stats.put("completed", completedCount);
        stats.put("total", totalCount);
        stats.put("completionRate", totalCount > 0 ? (double) completedCount / totalCount : 0);

        return ResponseEntity.ok(stats);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
}