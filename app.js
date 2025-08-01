// DOM Elements
const todoForm = document.getElementById('todo-form');
const todoInput = document.getElementById('todo-input');
const todoList = document.getElementById('todo-list');
const filterButtons = document.querySelectorAll('.filter-btn');
const itemsLeftSpan = document.getElementById('items-left');
const clearCompletedBtn = document.getElementById('clear-completed');

// State
let todos = JSON.parse(localStorage.getItem('todos')) || [];
let currentFilter = 'all';

// Initialize app
function init() {
    renderTodos();
    updateItemsLeft();
}

// Save todos to localStorage
function saveTodos() {
    localStorage.setItem('todos', JSON.stringify(todos));
}

// Render todos based on current filter
function renderTodos() {
    todoList.innerHTML = '';
    
    const filteredTodos = filterTodos(todos, currentFilter);
    
    filteredTodos.forEach(todo => {
        const todoItem = createTodoElement(todo);
        todoList.appendChild(todoItem);
    });
}

// Filter todos based on status
function filterTodos(todos, filter) {
    switch(filter) {
        case 'active':
            return todos.filter(todo => !todo.completed);
        case 'completed':
            return todos.filter(todo => todo.completed);
        default:
            return todos;
    }
}

// Create todo DOM element
function createTodoElement(todo) {
    const todoItem = document.createElement('li');
    todoItem.classList.add('todo-item');
    todoItem.dataset.id = todo.id;
    
    if (todo.completed) {
        todoItem.classList.add('completed');
    }
    
    todoItem.innerHTML = `
        <input type="checkbox" class="todo-checkbox" ${todo.completed ? 'checked' : ''}>
        <span class="todo-text">${todo.text}</span>
        <div class="todo-actions">
            <button class="todo-edit"><i class="fas fa-edit"></i></button>
            <button class="todo-delete"><i class="fas fa-trash"></i></button>
        </div>
    `;
    
    // Event listeners for todo item
    const checkbox = todoItem.querySelector('.todo-checkbox');
    checkbox.addEventListener('change', () => toggleTodo(todo.id));
    
    const editBtn = todoItem.querySelector('.todo-edit');
    editBtn.addEventListener('click', () => editTodo(todo.id));
    
    const deleteBtn = todoItem.querySelector('.todo-delete');
    deleteBtn.addEventListener('click', () => deleteTodo(todo.id));
    
    return todoItem;
}

// Add new todo
function addTodo(text) {
    const newTodo = {
        id: Date.now().toString(),
        text: text,
        completed: false
    };
    
    todos.unshift(newTodo); // Add to beginning of array
    saveTodos();
    renderTodos();
    updateItemsLeft();
}

// Toggle todo completed status
function toggleTodo(id) {
    todos = todos.map(todo => {
        if (todo.id === id) {
            return { ...todo, completed: !todo.completed };
        }
        return todo;
    });
    
    saveTodos();
    renderTodos();
    updateItemsLeft();
}

// Edit todo
function editTodo(id) {
    const todoToEdit = todos.find(todo => todo.id === id);
    if (!todoToEdit) return;
    
    const newText = prompt('Edit task:', todoToEdit.text);
    
    if (newText !== null && newText.trim() !== '') {
        todos = todos.map(todo => {
            if (todo.id === id) {
                return { ...todo, text: newText.trim() };
            }
            return todo;
        });
        
        saveTodos();
        renderTodos();
    }
}

// Delete todo
function deleteTodo(id) {
    todos = todos.filter(todo => todo.id !== id);
    saveTodos();
    renderTodos();
    updateItemsLeft();
}

// Clear completed todos
function clearCompleted() {
    todos = todos.filter(todo => !todo.completed);
    saveTodos();
    renderTodos();
    updateItemsLeft();
}

// Update items left count
function updateItemsLeft() {
    const activeCount = todos.filter(todo => !todo.completed).length;
    itemsLeftSpan.textContent = `${activeCount} item${activeCount !== 1 ? 's' : ''} left`;
}

// Set active filter
function setFilter(filter) {
    currentFilter = filter;
    
    // Update active filter button
    filterButtons.forEach(btn => {
        if (btn.dataset.filter === filter) {
            btn.classList.add('active');
        } else {
            btn.classList.remove('active');
        }
    });
    
    renderTodos();
}

// Event Listeners
todoForm.addEventListener('submit', e => {
    e.preventDefault();
    const text = todoInput.value.trim();
    
    if (text !== '') {
        addTodo(text);
        todoInput.value = '';
        todoInput.focus();
    }
});

filterButtons.forEach(btn => {
    btn.addEventListener('click', () => {
        setFilter(btn.dataset.filter);
    });
});

clearCompletedBtn.addEventListener('click', clearCompleted);

// Initialize app
init();