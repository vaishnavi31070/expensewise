
package com.expensewise.expensewise.repository;

import com.expensewise.expensewise.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


import java.util.List;

import org.springframework.data.repository.query.Param;



public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {


	@Query("SELECT t.category AS category, SUM(t.amount) AS total " +
			"FROM Transaction t " +
			"GROUP BY t.category " +
			"ORDER BY SUM(t.amount) DESC")
	List<Object[]> getCategoryWiseExpenses();


	@Query("SELECT t FROM Transaction t " +
			"WHERE t.date BETWEEN :startDate AND :endDate " +
			"ORDER BY t.amount DESC")
	List<Transaction> findByDateRange(
			@Param("startDate") java.time.LocalDate startDate,
			@Param("endDate") java.time.LocalDate endDate);
	

	@Query("SELECT YEAR(t.date), MONTH(t.date), SUM(t.amount) " +
			"FROM Transaction t " +
			"GROUP BY YEAR(t.date), MONTH(t.date) " +
			"ORDER BY YEAR(t.date) ASC, MONTH(t.date) ASC")
	List<Object[]> getMonthlyExpenses();


	@Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
			"WHERE MONTH(t.date) = :month AND YEAR(t.date) = :year")
	Double getMonthlyTotal(
			@Param("month") Integer month,
			@Param("year") Integer year);

	List<Transaction> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
	        String title, String category);
}
