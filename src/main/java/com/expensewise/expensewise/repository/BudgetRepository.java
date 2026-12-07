
package com.expensewise.expensewise.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.expensewise.expensewise.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByMonthAndYear(Integer month, Integer year);
}
