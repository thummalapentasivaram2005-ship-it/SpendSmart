
    package com.spendsmart.controller;


    import com.spendsmart.entity.Budget;
    import com.spendsmart.entity.User;
    import com.spendsmart.repository.UserRepository;
    import com.spendsmart.service.TransactionService;   
    import com.spendsmart.service.BudgetService;
    import java.util.List;
    import org.springframework.data.domain.Page;
    import org.springframework.data.domain.PageRequest;
    import org.springframework.web.bind.annotation.RequestParam;

    import org.springframework.security.core.Authentication;
    import org.springframework.stereotype.Controller;
    import org.springframework.ui.Model;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.PostMapping;
    import org.springframework.web.bind.annotation.ModelAttribute;
    import org.springframework.web.servlet.mvc.support.RedirectAttributes;

    @Controller
    public class BudgetController {

        private final BudgetService budgetService;
        private final UserRepository userRepository;
        private final TransactionService transactionService;

        public BudgetController(
            BudgetService budgetService,
            UserRepository userRepository,
            TransactionService transactionService) {

        this.budgetService = budgetService;
        this.userRepository = userRepository;
        this.transactionService = transactionService;
    }
    @GetMapping("/budgets")
    public String showBudgets(
            Authentication authentication,
            Model model,
@RequestParam(defaultValue = "0") int page,
@RequestParam(defaultValue = "") String category) {
        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();
    category = category == null ? "" : category.trim();

Page<Budget> budgetPage;

if (!category.isEmpty()) {
    budgetPage = budgetService.searchBudgets(
            user,
            category,
            PageRequest.of(Math.max(page, 0), 5)
    );
} else {
    budgetPage = budgetService.getUserBudgets(
            user,
            PageRequest.of(Math.max(page, 0), 5)
    );
}

model.addAttribute("searchCategory", category);
    List<Budget> budgets = budgetPage.getContent();

    model.addAttribute("currentPage", page < 0 ? 0 : page);
    model.addAttribute("totalPages", budgetPage.getTotalPages());
    model.addAttribute("totalItems", budgetPage.getTotalElements());
        for (Budget budget : budgets) {

        Double spent = transactionService.getCategoryExpenses(
                user,
                budget.getCategory(),
                budget.getMonth(),
                budget.getYear());

        budget.setSpent(spent);

        budget.setRemaining(budget.getAmount() - spent);
    // Generate budget recommendation
    double percentage = 0.0;

    if (budget.getAmount() > 0) {
        percentage = (spent / budget.getAmount()) * 100;
    }

    String recommendation;

    if (percentage >= 100) {
        recommendation = "Budget Exceeded! Reduce spending in this category.";
    } else if (percentage >= 80) {
        recommendation = "Warning! You are near your budget limit.";
    } else if (percentage >= 50) {
        recommendation = "Keep monitoring your expenses.";
    } else {
        recommendation = "Good! Your spending is under control.";
    }

    budget.setRecommendation(recommendation);
    }
    // Prepare data for Budget Comparison Chart
    List<String> chartLabels = budgets.stream()
            .map(b -> b.getCategory() + " (" + b.getMonth() + "/" + b.getYear() + ")")
            .toList();

    List<Double> budgetAmounts = budgets.stream()
            .map(Budget::getAmount)
            .toList();

    List<Double> spentAmounts = budgets.stream()
            .map(b -> b.getSpent() == null ? 0.0 : b.getSpent())
            .toList();

    model.addAttribute("chartLabels", chartLabels);
    model.addAttribute("budgetAmounts", budgetAmounts);
    model.addAttribute("spentAmounts", spentAmounts);

        model.addAttribute("budgets", budgets);
        model.addAttribute("budget", new Budget());

        return "budgets";
    }
    @PostMapping("/budgets")
    public String addBudget(
            @ModelAttribute Budget budget,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        try {
            budgetService.addBudget(budget, user);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Budget added successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/budgets";
    }
    @GetMapping("/budgets/edit/{id}")
    public String editBudget(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        try {
            Budget budget = budgetService.getBudget(id, user);
            model.addAttribute("budget", budget);
            return "edit-budget";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
            return "redirect:/budgets";
        }
    }
    @PostMapping("/budgets/edit/{id}")
    public String updateBudget(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            @ModelAttribute Budget budget,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        try {
            budgetService.updateBudget(id, budget, user);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Budget updated successfully!");

            return "redirect:/budgets";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/budgets/edit/" + id;
        }
    }
    @PostMapping("/budgets/delete/{id}")
    public String deleteBudget(
            @org.springframework.web.bind.annotation.PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        try {
            budgetService.deleteBudget(id, user);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Budget deleted successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/budgets";
    }
    }