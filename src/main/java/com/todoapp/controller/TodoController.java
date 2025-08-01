package com.todoapp.controller;

import com.todoapp.model.Category;
import com.todoapp.model.Todo;
import com.todoapp.model.User;
import com.todoapp.service.CategoryService;
import com.todoapp.service.TodoService;
import com.todoapp.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

import java.util.List;

@Controller
@RequestMapping("/todos")
public class TodoController {

    private final TodoService todoService;
    private final UserService userService;
    private final CategoryService categoryService;

    public TodoController(TodoService todoService, UserService userService, CategoryService categoryService) {
        this.todoService = todoService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listTodos(@RequestParam(value = "filter", defaultValue = "all") String filter, Model model) {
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

        // Récupérer les catégories de l'utilisateur
        List<Category> categories = categoryService.getAllCategoriesByUser(currentUser);
        
        model.addAttribute("todos", todos);
        model.addAttribute("todo", new Todo());
        model.addAttribute("activeCount", todoService.countActiveTodos(currentUser));
        model.addAttribute("filter", filter);
        model.addAttribute("categories", categories);
        return "todos";
    }

    @PostMapping
    public String createTodo(@Valid @ModelAttribute("todo") Todo todo, BindingResult result) {
        if (result.hasErrors()) {
            return "todos";
        }

        User currentUser = getCurrentUser();
        todoService.createTodo(todo, currentUser);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/toggle")
    public String toggleTodoStatus(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        todoService.toggleTodoStatus(id, currentUser);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/update")
    public String updateTodo(
            @PathVariable Long id, 
            @RequestParam("text") String text,
            @RequestParam(value = "categoryId", required = false) Long categoryId,
            @RequestParam(value = "priority", required = false) Todo.Priority priority,
            @RequestParam(value = "dueDate", required = false) String dueDateStr,
            @RequestParam(value = "notes", required = false) String notes) {
        
        User currentUser = getCurrentUser();
        Todo todoDetails = new Todo();
        todoDetails.setText(text);
        
        // Définir la catégorie si elle est fournie
        if (categoryId != null) {
            Category category = categoryService.getCategoryById(categoryId, currentUser);
            todoDetails.setCategory(category);
        }
        
        // Définir la priorité si elle est fournie
        if (priority != null) {
            todoDetails.setPriority(priority);
        }
        
        // Définir la date d'échéance si elle est fournie
        if (dueDateStr != null && !dueDateStr.isEmpty()) {
            try {
                LocalDate dueDate = LocalDate.parse(dueDateStr);
                todoDetails.setDueDate(dueDate);
            } catch (Exception e) {
                // Ignorer les erreurs de parsing de date
            }
        }
        
        // Définir les notes si elles sont fournies
        if (notes != null) {
            todoDetails.setNotes(notes);
        }
        
        todoService.updateTodo(id, todoDetails, currentUser);
        return "redirect:/todos";
    }

    @PostMapping("/{id}/delete")
    public String deleteTodo(@PathVariable Long id) {
        User currentUser = getCurrentUser();
        todoService.deleteTodo(id, currentUser);
        return "redirect:/todos";
    }

    @PostMapping("/clear-completed")
    public String clearCompleted() {
        User currentUser = getCurrentUser();
        todoService.clearCompletedTodos(currentUser);
        return "redirect:/todos";
    }

    private User getCurrentUser() {
        return userService.getCurrentUser();
    }
}