package com.todoapp.exception;

/**
 * Exception personnalisée pour les opérations liées aux tâches et catégories
 */
public class TodoException extends RuntimeException {

    public TodoException(String message) {
        super(message);
    }

    public TodoException(String message, Throwable cause) {
        super(message, cause);
    }

    public static class TodoNotFoundException extends TodoException {
        public TodoNotFoundException(Long id) {
            super("Tâche non trouvée avec l'id: " + id);
        }
    }

    public static class UnauthorizedTodoAccessException extends TodoException {
        public UnauthorizedTodoAccessException() {
            super("Vous n'êtes pas autorisé à accéder à cette tâche");
        }
    }
    
    public static class CategoryNotFoundException extends TodoException {
        public CategoryNotFoundException(Long id) {
            super("Catégorie non trouvée avec l'id: " + id);
        }
    }
    
    public static class UnauthorizedCategoryAccessException extends TodoException {
        public UnauthorizedCategoryAccessException() {
            super("Vous n'êtes pas autorisé à accéder à cette catégorie");
        }
    }
    
    public static class DuplicateCategoryException extends TodoException {
        public DuplicateCategoryException(String name) {
            super("Une catégorie avec le nom '" + name + "' existe déjà");
        }
    }
}