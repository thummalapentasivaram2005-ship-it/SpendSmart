
package com.spendsmart.controller;

import com.spendsmart.entity.User;
import java.util.List;  
import com.spendsmart.repository.UserRepository;
import com.spendsmart.service.TransactionService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.LocalDate;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final UserRepository userRepository;
    private final TransactionService transactionService;

    public HomeController(
            UserRepository userRepository,
            TransactionService transactionService) {
        this.userRepository = userRepository;
        this.transactionService = transactionService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

   @GetMapping("/dashboard")
public String dashboard(
        Authentication authentication,
        Model model,
        @RequestParam(required = false) Integer month,
        @RequestParam(required = false) Integer year) {

    User user = userRepository
            .findByUsername(authentication.getName())
            .orElseThrow();

    LocalDate today = LocalDate.now();

    int selectedMonth = month == null ? today.getMonthValue() : month;
    int selectedYear = year == null ? today.getYear() : year;

    if (selectedMonth < 1 || selectedMonth > 12) {
        selectedMonth = today.getMonthValue();
    }

    if (selectedYear < 2000 || selectedYear > 2100) {
        selectedYear = today.getYear();
    }
final int filterMonth = selectedMonth;
final int filterYear = selectedYear;
    List<com.spendsmart.entity.Transaction> transactions =
            transactionService.getUserTransactions(user);

    List<com.spendsmart.entity.Transaction> filteredTransactions =
            transactions.stream()
                    .filter(t -> t.getDate() != null)
                    .filter(t -> t.getDate().getMonthValue() == filterMonth
&& t.getDate().getYear() == filterYear)
                    .toList();

    double totalIncome = filteredTransactions.stream()
            .filter(t -> "INCOME".equals(t.getType()))
            .mapToDouble(t -> t.getAmount())
            .sum();

    double totalExpenses = filteredTransactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .mapToDouble(t -> t.getAmount())
            .sum();

    model.addAttribute("totalIncome", totalIncome);
    model.addAttribute("totalExpenses", totalExpenses);
    model.addAttribute("balance", totalIncome - totalExpenses);

    model.addAttribute("selectedMonth", selectedMonth);
    model.addAttribute("selectedYear", selectedYear);

    // Monthly expense chart for selected year
    double[] monthlyExpenses = new double[12];

    for (com.spendsmart.entity.Transaction t : transactions) {
        if (t.getDate() != null
                && t.getDate().getYear() == selectedYear
                && "EXPENSE".equals(t.getType())) {

            int transactionMonth = t.getDate().getMonthValue();
            monthlyExpenses[transactionMonth - 1] += t.getAmount();
        }
    }

    model.addAttribute("monthlyExpenses", monthlyExpenses);

    // Transaction Statistics
    long totalTransactions = filteredTransactions.size();

    long incomeTransactions = filteredTransactions.stream()
            .filter(t -> "INCOME".equals(t.getType()))
            .count();

    long expenseTransactions = filteredTransactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .count();

    double averageExpense = filteredTransactions.stream()
            .filter(t -> "EXPENSE".equals(t.getType()))
            .mapToDouble(t -> t.getAmount())
            .average()
            .orElse(0.0);

    model.addAttribute("totalTransactions", totalTransactions);
    model.addAttribute("incomeTransactions", incomeTransactions);
    model.addAttribute("expenseTransactions", expenseTransactions);
    model.addAttribute("averageExpense", averageExpense);

    // Latest 5 transactions for selected month
    List<com.spendsmart.entity.Transaction> recentTransactions =
            filteredTransactions.stream()
                    .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                    .limit(5)
                    .toList();

    model.addAttribute("recentTransactions", recentTransactions);

    return "dashboard";
}
}
