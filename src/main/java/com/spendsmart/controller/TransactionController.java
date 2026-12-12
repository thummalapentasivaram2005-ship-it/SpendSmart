
package com.spendsmart.controller;

import com.spendsmart.entity.Transaction;
import com.spendsmart.entity.User;
import com.spendsmart.repository.UserRepository;
import com.spendsmart.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public TransactionController(
            TransactionService transactionService,
            UserRepository userRepository) {
        this.transactionService = transactionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/transactions")
    public String showTransactions(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            Authentication authentication,
            Model model) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        List<Transaction> allTransactions;

        if (keyword != null && !keyword.trim().isEmpty()) {
            allTransactions = transactionService.searchTransactions(
                    user, keyword.trim());
        } else if (month != null && year != null) {
            allTransactions = transactionService.getTransactionsByMonth(
                    user, month, year);
        } else {
            allTransactions = transactionService.getUserTransactions(user);
        }

        int pageSize = 5;
        int totalTransactions = allTransactions.size();

        int totalPages = Math.max(1, (int) Math.ceil(
                (double) totalTransactions / pageSize));

        page = Math.max(0, Math.min(page, totalPages - 1));

        int start = page * pageSize;
        int end = Math.min(start + pageSize, totalTransactions);

        List<Transaction> displayedTransactions =
                allTransactions.subList(start, end);

        model.addAttribute("transactions", displayedTransactions);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("transaction", new Transaction());
        model.addAttribute("selectedMonth", month);
        model.addAttribute("selectedYear",
                year != null ? year : java.time.Year.now().getValue());
        model.addAttribute("selectedKeyword", keyword);

        return "transactions";
    }

   @PostMapping("/transactions")
public String addTransaction(
        @ModelAttribute Transaction transaction,
        Authentication authentication,
        RedirectAttributes redirectAttributes) {

    User user = userRepository
            .findByUsername(authentication.getName())
            .orElseThrow();

    try {
        transactionService.addTransaction(transaction, user);
        redirectAttributes.addFlashAttribute(
                "successMessage", "Transaction added successfully!");

    } catch (IllegalArgumentException e) {
        redirectAttributes.addFlashAttribute(
                "errorMessage", e.getMessage());
    }

    return "redirect:/transactions";
}

    @GetMapping("/transactions/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Authentication authentication,
            Model model) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        Transaction transaction = transactionService
                .getUserTransactions(user)
                .stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElseThrow();

        model.addAttribute("transaction", transaction);

        return "edit-transaction";
    }

   @PostMapping("/transactions/update/{id}")
public String updateTransaction(
        @PathVariable Long id,
        @ModelAttribute Transaction transaction,
        Authentication authentication,
        RedirectAttributes redirectAttributes) {

    User user = userRepository
            .findByUsername(authentication.getName())
            .orElseThrow();

    try {
        transactionService.updateTransaction(id, transaction, user);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Transaction updated successfully!");

        return "redirect:/transactions";

    } catch (IllegalArgumentException e) {

        redirectAttributes.addFlashAttribute(
                "errorMessage", e.getMessage());

        return "redirect:/transactions/edit/" + id;
    }
}

    @PostMapping("/transactions/delete/{id}")
    public String deleteTransaction(
            @PathVariable Long id,
            Authentication authentication) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        transactionService.deleteTransaction(id, user);

        return "redirect:/transactions";
    }

    @GetMapping("/transactions/export")
    public void exportTransactions(
            Authentication authentication,
            HttpServletResponse response) throws IOException {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        List<Transaction> transactions =
                transactionService.getUserTransactions(user);

        response.setContentType("text/csv");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=spendsmart_transactions.csv");

        var writer = response.getWriter();
        writer.println("Title,Amount,Type,Category,Date");

        for (Transaction t : transactions) {
            writer.println(
                    "\"" + t.getTitle().replace("\"", "\"\"") + "\"," +
                    t.getAmount() + "," +
                    t.getType() + "," +
                    "\"" + t.getCategory().replace("\"", "\"\"") + "\"," +
                    t.getDate()
            );
        }

        writer.flush();
    }
}
