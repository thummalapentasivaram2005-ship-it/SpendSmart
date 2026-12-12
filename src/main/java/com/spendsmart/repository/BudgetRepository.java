
package com.spendsmart.repository;

import com.spendsmart.entity.Budget;
import com.spendsmart.entity.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
Optional<Budget> findByIdAndUser(Long id, User user);
    List<Budget> findByUser(User user);
    Page<Budget> findByUser(User user, Pageable pageable);
    Page<Budget> findByUserAndCategoryContainingIgnoreCase(
        User user,
        String category,
        Pageable pageable
);
boolean existsByUserAndCategoryAndMonthAndYear(
        User user,
        String category,
        Integer month,
        Integer year
);
}
