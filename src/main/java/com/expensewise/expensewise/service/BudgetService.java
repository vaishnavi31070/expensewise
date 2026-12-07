
package com.expensewise.expensewise.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.expensewise.expensewise.entity.Budget;
import com.expensewise.expensewise.repository.BudgetRepository;
import com.expensewise.expensewise.repository.TransactionRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetService(
            BudgetRepository budgetRepository,
            TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    public Budget saveBudget(Budget budget) {
        Optional<Budget> existingBudget =
                budgetRepository.findByMonthAndYear(
                        budget.getMonth(), budget.getYear());

        if (existingBudget.isPresent()) {
            Budget currentBudget = existingBudget.get();
            currentBudget.setAmount(budget.getAmount());
            return budgetRepository.save(currentBudget);
        }

        return budgetRepository.save(budget);
    }

    public Optional<Budget> getBudget(Integer month, Integer year) {
        return budgetRepository.findByMonthAndYear(month, year);
    }

    public Double getMonthlySpending(Integer month, Integer year) {
        Double total = transactionRepository.getMonthlyTotal(month, year);
        return total == null ? 0.0 : total;
    }
}
