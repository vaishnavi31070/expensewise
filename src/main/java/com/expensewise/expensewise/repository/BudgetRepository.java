
package com.expensewise.expensewise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.expensewise.expensewise.entity.Budget;
import com.expensewise.expensewise.entity.User;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByUserAndMonthAndYear(
            User user, Integer month, Integer year);
}
