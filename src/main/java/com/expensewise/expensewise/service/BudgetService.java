
package com.expensewise.expensewise.service;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.expensewise.expensewise.entity.Budget;
import com.expensewise.expensewise.entity.User;
import com.expensewise.expensewise.repository.BudgetRepository;
import com.expensewise.expensewise.repository.TransactionRepository;
import com.expensewise.expensewise.repository.UserRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository,
            UserRepository userRepository) {

        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // Get the currently logged-in user
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user found.");
        }

        return userRepository.findByEmail(
                authentication.getName().trim().toLowerCase()
        ).orElseThrow(() ->
                new IllegalStateException("Logged-in user not found."));
    }

    // Save or update the current user's monthly budget
    public Budget saveBudget(Budget budget) {

        User currentUser = getCurrentUser();

        Optional<Budget> existingBudget =
                budgetRepository.findByUserAndMonthAndYear(
                        currentUser,
                        budget.getMonth(),
                        budget.getYear());

        if (existingBudget.isPresent()) {

            Budget currentBudget = existingBudget.get();
            currentBudget.setAmount(budget.getAmount());

            return budgetRepository.save(currentBudget);
        }

        budget.setUser(currentUser);

        return budgetRepository.save(budget);
    }

    // Retrieve the current user's budget
    public Optional<Budget> getBudget(Integer month, Integer year) {

        return budgetRepository.findByUserAndMonthAndYear(
                getCurrentUser(), month, year);
    }

    // Calculate monthly spending for the current user
    public Double getMonthlySpending(Integer month, Integer year) {

        Double total = transactionRepository.getMonthlyTotal(
                getCurrentUser(), month, year);

        return total == null ? 0.0 : total;
    }
}
