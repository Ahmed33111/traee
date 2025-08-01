package com.todoapp.repository;

import com.todoapp.model.Category;
import com.todoapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    List<Category> findByUserOrderByNameAsc(User user);
    
    boolean existsByNameAndUser(String name, User user);
}