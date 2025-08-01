document.addEventListener('DOMContentLoaded', function() {
    // Modal pour éditer une tâche
    const editModal = document.getElementById('edit-modal');
    const closeBtn = document.querySelector('.close');
    const editForm = document.getElementById('edit-form');
    const editInput = document.getElementById('edit-input');
    const editCategory = document.getElementById('edit-category');
    const editPriority = document.getElementById('edit-priority');
    const editDueDate = document.getElementById('edit-due-date');
    const editNotes = document.getElementById('edit-notes');
    const cancelEditBtn = document.getElementById('cancel-edit');
    
    // Fonction pour fermer le modal
    function closeModal() {
        editModal.style.display = 'none';
        // Réinitialiser le formulaire
        editForm.reset();
    }
    
    // Fermer le modal quand on clique sur X
    if (closeBtn) {
        closeBtn.addEventListener('click', closeModal);
    }
    
    // Fermer le modal quand on clique sur Annuler
    if (cancelEditBtn) {
        cancelEditBtn.addEventListener('click', closeModal);
    }
    
    // Fermer le modal quand on clique en dehors
    window.addEventListener('click', function(event) {
        if (event.target === editModal) {
            closeModal();
        }
    });
    
    // Ajouter des écouteurs d'événements pour les boutons d'édition
    document.querySelectorAll('.todo-edit').forEach(button => {
        button.addEventListener('click', function() {
            const id = this.getAttribute('data-id');
            const text = this.getAttribute('data-text');
            const categoryId = this.getAttribute('data-category-id') || '';
            const priority = this.getAttribute('data-priority') || '';
            const dueDate = this.getAttribute('data-due-date') || '';
            const notes = this.getAttribute('data-notes') || '';
            
            editForm.action = `/todos/${id}/update`;
            editInput.value = text;
            
            // Définir les valeurs des nouveaux champs
            if (editCategory) editCategory.value = categoryId;
            if (editPriority) editPriority.value = priority;
            if (editDueDate) editDueDate.value = dueDate;
            if (editNotes) editNotes.value = notes;
            
            editModal.style.display = 'block';
            editInput.focus();
        });
    });
    
    // Animations pour les alertes
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        // Ajouter un gestionnaire d'événements pour le bouton de fermeture
        const closeAlertBtn = alert.querySelector('.close-btn');
        if (closeAlertBtn) {
            closeAlertBtn.addEventListener('click', function() {
                alert.style.opacity = '0';
                alert.style.transition = 'opacity 0.5s';
                setTimeout(() => {
                    alert.style.display = 'none';
                }, 500);
            });
        }
        
        // Fermer automatiquement après 5 secondes
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transition = 'opacity 0.5s';
            setTimeout(() => {
                alert.style.display = 'none';
            }, 500);
        }, 5000);
    });
    
    // Initialiser les tooltips pour les tâches avec des notes
    const todoItems = document.querySelectorAll('.todo-item[data-notes]');
    todoItems.forEach(item => {
        item.addEventListener('mouseenter', function() {
            const notes = this.getAttribute('data-notes');
            if (notes && notes.trim() !== '') {
                const tooltip = document.createElement('div');
                tooltip.className = 'tooltip';
                tooltip.textContent = notes;
                this.appendChild(tooltip);
            }
        });
        
        item.addEventListener('mouseleave', function() {
            const tooltip = this.querySelector('.tooltip');
            if (tooltip) {
                tooltip.remove();
            }
        });
    });
});