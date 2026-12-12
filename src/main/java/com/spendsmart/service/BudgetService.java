
package com.spendsmart.service;

import com.spendsmart.entity.Budget;
import com.spendsmart.entity.User;
import com.spendsmart.repository.BudgetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

   public Budget addBudget(Budget budget, User user) {

    // Category validation
    if (budget.getCategory() == null ||
            budget.getCategory().trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Budget category cannot be empty");
    }

    // Amount validation
    if (budget.getAmount() <= 0 ||
            !Double.isFinite(budget.getAmount())) {
        throw new IllegalArgumentException(
                "Budget amount must be greater than zero");
    }

    // Month validation
    if (budget.getMonth() == null ||
            budget.getMonth() < 1 ||
            budget.getMonth() > 12) {
        throw new IllegalArgumentException(
                "Please select a valid month");
    }

    // Year validation
    if (budget.getYear() == null ||
            budget.getYear() < 2000 ||
            budget.getYear() > 2100) {
        throw new IllegalArgumentException(
                "Please enter a valid year");
    }
// Duplicate budget validation
if (budgetRepository.existsByUserAndCategoryAndMonthAndYear(
        user,
        budget.getCategory().trim(),
        budget.getMonth(),
        budget.getYear())) {

    throw new IllegalArgumentException(
            "A budget already exists for this category and month");
}
    budget.setCategory(budget.getCategory().trim());
   
    budget.setUser(user);

    return budgetRepository.save(budget);
}
public Budget updateBudget(Long id, Budget updatedBudget, User user) {

    Budget existingBudget = budgetRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new IllegalArgumentException("Budget not found"));

    // Validate category
    if (updatedBudget.getCategory() == null ||
            updatedBudget.getCategory().trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Budget category cannot be empty");
    }

    // Validate amount
    if (updatedBudget.getAmount() <= 0 ||
            !Double.isFinite(updatedBudget.getAmount())) {
        throw new IllegalArgumentException(
                "Budget amount must be greater than zero");
    }

    // Validate month
    if (updatedBudget.getMonth() == null ||
            updatedBudget.getMonth() < 1 ||
            updatedBudget.getMonth() > 12) {
        throw new IllegalArgumentException(
                "Please select a valid month");
    }

    // Validate year
    if (updatedBudget.getYear() == null ||
            updatedBudget.getYear() < 2000 ||
            updatedBudget.getYear() > 2100) {
        throw new IllegalArgumentException(
                "Please enter a valid year");
    }

    boolean duplicate = budgetRepository.findByUser(user).stream()
            .anyMatch(b ->
                    !b.getId().equals(id) &&
                    b.getCategory().equalsIgnoreCase(
                            updatedBudget.getCategory().trim()) &&
                    b.getMonth().equals(updatedBudget.getMonth()) &&
                    b.getYear().equals(updatedBudget.getYear()));

    if (duplicate) {
        throw new IllegalArgumentException(
                "A budget already exists for this category and month");
    }

    existingBudget.setCategory(updatedBudget.getCategory().trim());
    existingBudget.setAmount(updatedBudget.getAmount());
    existingBudget.setMonth(updatedBudget.getMonth());
    existingBudget.setYear(updatedBudget.getYear());

    return budgetRepository.save(existingBudget);
}

public void deleteBudget(Long id, User user) {

    Budget budget = budgetRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new IllegalArgumentException("Budget not found"));

    budgetRepository.delete(budget);
}
public Budget getBudget(Long id, User user) {

    return budgetRepository.findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new IllegalArgumentException("Budget not found"));
}
    public List<Budget> getUserBudgets(User user) {
        return budgetRepository.findByUser(user);
    }
    public Page<Budget> getUserBudgets(User user, Pageable pageable) {
    return budgetRepository.findByUser(user, pageable);
}
public Page<Budget> searchBudgets(
        User user,
        String category,
        Pageable pageable) {

    return budgetRepository.findByUserAndCategoryContainingIgnoreCase(
            user, category, pageable);
}
}
