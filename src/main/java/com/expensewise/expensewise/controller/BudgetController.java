
package com.expensewise.expensewise.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.expensewise.expensewise.entity.Budget;
import com.expensewise.expensewise.service.BudgetService;

@Controller
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @GetMapping("/budget")
    public String showBudgetPage(
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) Integer year,
            Model model) {

        LocalDate today = LocalDate.now();

        if (month == null) {
            month = today.getMonthValue();
        }

        if (year == null) {
            year = today.getYear();
        }

        if (month < 1 || month > 12 || year < 2000 || year > 2100) {
            month = today.getMonthValue();
            year = today.getYear();
        }

        Budget budget = budgetService.getBudget(month, year).orElse(null);
        double spent = budgetService.getMonthlySpending(month, year);
        double budgetAmount = budget == null ? 0.0 : budget.getAmount();
        double remaining = budgetAmount - spent;

        model.addAttribute("month", month);
        model.addAttribute("year", year);
        model.addAttribute("budgetAmount", budgetAmount);
        model.addAttribute("spent", spent);
        model.addAttribute("remaining", remaining);
        model.addAttribute("budgetSet", budget != null);
        model.addAttribute("overBudget", budget != null && spent > budgetAmount);

        return "budget";
    }

    @PostMapping("/budget")
    public String saveBudget(
            @RequestParam Integer month,
            @RequestParam Integer year,
            @RequestParam Double amount,
            RedirectAttributes redirectAttributes) {

        if (month < 1 || month > 12 || year < 2000 || year > 2100
                || amount <= 0 || !Double.isFinite(amount)) {
            redirectAttributes.addFlashAttribute(
                    "message",
                    "Please enter a valid month, year, and positive budget amount.");
            return "redirect:/budget";
        }

        Budget budget = new Budget();
        budget.setMonth(month);
        budget.setYear(year);
        budget.setAmount(amount);

        budgetService.saveBudget(budget);

        redirectAttributes.addFlashAttribute(
                "message", "Monthly budget saved successfully!");

        return "redirect:/budget?month=" + month + "&year=" + year;
    }
}
