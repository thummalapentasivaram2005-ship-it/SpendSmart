package com.spendsmart.controller;

import com.spendsmart.entity.User;
import com.spendsmart.repository.UserRepository;
import com.spendsmart.service.TransactionService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.spendsmart.entity.Transaction;
import java.time.LocalDate;

import java.time.Year;
import java.util.List;

@Controller
public class MonthlyReportController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public MonthlyReportController(
            TransactionService transactionService,
            UserRepository userRepository) {
        this.transactionService = transactionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/reports/monthly")
    public String monthlyReport(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Authentication authentication,
            Model model) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        if (month == null) {
            month = java.time.LocalDate.now().getMonthValue();
        }

        if (year == null) {
            year = Year.now().getValue();
        }

        Double income = transactionService.getMonthlyTotal(
                user, "INCOME", month, year);

        Double expenses = transactionService.getMonthlyTotal(
                user, "EXPENSE", month, year);
// Calculate savings percentage
double savings = income - expenses;

double savingsPercentage = 0.0;

if (income > 0) {
    savingsPercentage = (savings / income) * 100;
}

// Get previous month's expenses
LocalDate previousDate = LocalDate.of(year, month, 1)
        .minusMonths(1);

Double previousExpenses = transactionService.getMonthlyTotal(
        user,
        "EXPENSE",
        previousDate.getMonthValue(),
        previousDate.getYear()
);

// Calculate expense change
double expenseChange = 0.0;

if (previousExpenses > 0) {
    expenseChange = ((expenses - previousExpenses)
            / previousExpenses) * 100;
}

// Generate spending suggestion
String spendingSuggestion;

if (expenses == 0) {
    spendingSuggestion = "You have no expenses this month. Great job!";
} else if (income > 0 && savingsPercentage >= 30) {
    spendingSuggestion = "Great! You are saving a healthy portion of your income.";
} else if (income > 0 && savingsPercentage >= 0) {
    spendingSuggestion = "Try to increase your savings by reducing unnecessary expenses.";
} else {
    spendingSuggestion = "Your expenses exceed your income. Review your spending carefully.";
}
        List<Object[]> categoryExpenses =
                transactionService.getMonthlyCategoryExpenses(
                        user, month, year);
                        List<String> categoryLabels = new java.util.ArrayList<>();
List<Double> categoryAmounts = new java.util.ArrayList<>();

for (Object[] row : categoryExpenses) {
    categoryLabels.add((String) row[0]);
    categoryAmounts.add(((Number) row[1]).doubleValue());
}

        String highestCategory = "No expenses";
        Double highestAmount = 0.0;

        if (!categoryExpenses.isEmpty()) {
            highestCategory = (String) categoryExpenses.get(0)[0];
            highestAmount = ((Number) categoryExpenses.get(0)[1]).doubleValue();
        }

      model.addAttribute("income", income);
model.addAttribute("expenses", expenses);
model.addAttribute("savings", savings);

model.addAttribute("savingsPercentage", savingsPercentage);
model.addAttribute("previousExpenses", previousExpenses);
model.addAttribute("currentMonthLabel",
        java.time.Month.of(month).name());

model.addAttribute("previousMonthLabel",
        previousDate.getMonth().name());
model.addAttribute("expenseChange", expenseChange);
model.addAttribute("spendingSuggestion", spendingSuggestion);
        model.addAttribute("categoryExpenses", categoryExpenses);
        model.addAttribute("categoryLabels", categoryLabels);
model.addAttribute("categoryAmounts", categoryAmounts);
        List<Transaction> monthlyTransactions =
        transactionService.getTransactionsByMonth(user, month, year)
                .stream()
                .filter(t -> "EXPENSE".equals(t.getType()))
                .toList();

model.addAttribute("monthlyTransactions", monthlyTransactions);
        model.addAttribute("highestCategory", highestCategory);
        model.addAttribute("highestAmount", highestAmount);
        model.addAttribute("selectedMonth", month);
        model.addAttribute("selectedYear", year);

        return "monthly-report";
    }
}