
package com.expensewise.expensewise.repository;

import com.expensewise.expensewise.entity.Transaction;
import com.expensewise.expensewise.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByUserOrderByIdAsc(User user);

    Optional<Transaction> findByIdAndUser(Long id, User user);

    long countByUser(User user);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user")
    Double getTotalExpenses(@Param("user") User user);

    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t " +
           "WHERE t.user = :user " +
           "GROUP BY t.category " +
           "ORDER BY SUM(t.amount) DESC")
    List<Object[]> getCategoryWiseExpenses(
            @Param("user") User user);

    @Query("SELECT t FROM Transaction t " +
           "WHERE t.user = :user " +
           "AND t.date BETWEEN :startDate AND :endDate " +
           "ORDER BY t.amount DESC")
    List<Transaction> findByDateRange(
            @Param("user") User user,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("SELECT YEAR(t.date), MONTH(t.date), SUM(t.amount) " +
           "FROM Transaction t " +
           "WHERE t.user = :user " +
           "GROUP BY YEAR(t.date), MONTH(t.date) " +
           "ORDER BY YEAR(t.date) ASC, MONTH(t.date) ASC")
    List<Object[]> getMonthlyExpenses(
            @Param("user") User user);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t " +
           "WHERE t.user = :user " +
           "AND MONTH(t.date) = :month " +
           "AND YEAR(t.date) = :year")
    Double getMonthlyTotal(
            @Param("user") User user,
            @Param("month") Integer month,
            @Param("year") Integer year);

    List<Transaction>
    findByUserAndTitleContainingIgnoreCaseOrUserAndCategoryContainingIgnoreCase(
            User user1, String title,
            User user2, String category);
}
