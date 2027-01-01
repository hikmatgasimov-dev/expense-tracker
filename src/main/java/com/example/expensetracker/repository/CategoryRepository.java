package com.example.expensetracker.repository;

import com.example.expensetracker.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Long> {
    List<Category> findByOwnerEmailOrderByNameAsc (String ownerEmail);
    // Ownership in one query: an id that belongs to someone else gives an empty result.

    Optional<Category> findByIdAndOwnerEmail(Long Id, String ownerEmail);

    boolean existsByOwnerEmailAndNameIgnoreCase(String ownerEmail, String name);

    boolean existsByOwnerEmailAndNameIgnoreCaseAndIdNot(String ownerEmail, String name, Long id);
}
