package com.todoapp.service;

import com.todoapp.exception.TodoException;
import com.todoapp.model.Todo;
import com.todoapp.model.User;
import com.todoapp.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service pour la gestion des tâches (Todo)
 */

@Service
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> getAllTodosByUser(User user) {
        return todoRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Todo> getTodosByUserAndStatus(User user, boolean completed) {
        return todoRepository.findByUserAndCompletedOrderByCreatedAtDesc(user, completed);
    }

    public Todo createTodo(Todo todo, User user) {
        todo.setUser(user);
        return todoRepository.save(todo);
    }

    /**
     * Met à jour une tâche existante
     * 
     * @param id ID de la tâche à mettre à jour
     * @param todoDetails Détails de la tâche à mettre à jour
     * @param user Utilisateur actuel
     * @return La tâche mise à jour
     * @throws TodoException.TodoNotFoundException si la tâche n'existe pas
     * @throws TodoException.UnauthorizedTodoAccessException si l'utilisateur n'est pas autorisé
     */
    public Todo updateTodo(Long id, Todo todoDetails, User user) {
        // Validation des paramètres
        Objects.requireNonNull(id, "L'ID de la tâche ne peut pas être null");
        Objects.requireNonNull(todoDetails, "Les détails de la tâche ne peuvent pas être null");
        Objects.requireNonNull(user, "L'utilisateur ne peut pas être null");
        
        // Récupération de la tâche
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoException.TodoNotFoundException(id));

        // Vérifier que la tâche appartient à l'utilisateur actuel
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new TodoException.UnauthorizedTodoAccessException();
        }

        // Mise à jour et sauvegarde
        todo.setText(todoDetails.getText());
        return todoRepository.save(todo);
    }

    /**
     * Bascule le statut d'une tâche (complétée/non complétée)
     * 
     * @param id ID de la tâche
     * @param user Utilisateur actuel
     * @return La tâche mise à jour
     * @throws TodoException.TodoNotFoundException si la tâche n'existe pas
     * @throws TodoException.UnauthorizedTodoAccessException si l'utilisateur n'est pas autorisé
     */
    public Todo toggleTodoStatus(Long id, User user) {
        // Validation des paramètres
        Objects.requireNonNull(id, "L'ID de la tâche ne peut pas être null");
        Objects.requireNonNull(user, "L'utilisateur ne peut pas être null");
        
        // Récupération de la tâche
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoException.TodoNotFoundException(id));

        // Vérifier que la tâche appartient à l'utilisateur actuel
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new TodoException.UnauthorizedTodoAccessException();
        }

        // Basculer le statut et sauvegarder
        todo.setCompleted(!todo.isCompleted());
        return todoRepository.save(todo);
    }

    public void deleteTodo(Long id, User user) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tâche non trouvée avec l'id: " + id));

        // Vérifier que la tâche appartient à l'utilisateur actuel
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer cette tâche");
        }

        todoRepository.delete(todo);
    }

    public long countActiveTodos(User user) {
        return todoRepository.countByUserAndCompleted(user, false);
    }
    
    public long countCompletedTodos(User user) {
        return todoRepository.countByUserAndCompleted(user, true);
    }

    public void clearCompletedTodos(User user) {
        List<Todo> completedTodos = todoRepository.findByUserAndCompletedOrderByCreatedAtDesc(user, true);
        todoRepository.deleteAll(completedTodos);
    }
    
    /**
     * Récupère une tâche par son ID
     * 
     * @param id ID de la tâche
     * @param user Utilisateur actuel
     * @return La tâche trouvée
     * @throws TodoException.TodoNotFoundException si la tâche n'existe pas
     * @throws TodoException.UnauthorizedTodoAccessException si l'utilisateur n'est pas autorisé
     */
    public Todo getTodoById(Long id, User user) {
        // Validation des paramètres
        Objects.requireNonNull(id, "L'ID de la tâche ne peut pas être null");
        Objects.requireNonNull(user, "L'utilisateur ne peut pas être null");
        
        // Récupération de la tâche
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoException.TodoNotFoundException(id));

        // Vérifier que la tâche appartient à l'utilisateur actuel
        if (!todo.getUser().getId().equals(user.getId())) {
            throw new TodoException.UnauthorizedTodoAccessException();
        }

        return todo;
    }
}