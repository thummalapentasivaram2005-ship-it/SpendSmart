
package com.spendsmart.repository;

import com.spendsmart.entity.Transaction;
import com.spendsmart.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUser(User user);

    Optional<Transaction> findByIdAndUser(Long id, User user);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = :type")
    Double getTotalByUserAndType(
            @Param("user") User user,
            @Param("type") String type);
            @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM Transaction t
    WHERE t.user = :user
      AND t.category = :category
      AND t.type = 'EXPENSE'
      AND MONTH(t.date) = :month
      AND YEAR(t.date) = :year
""")
Double getCategoryExpenses(
        @Param("user") User user,
        @Param("category") String category,
        @Param("month") int month,
        @Param("year") int year);
        @Query("""
    SELECT MONTH(t.date), SUM(t.amount)
    FROM Transaction t
    WHERE t.user = :user
      AND t.type = 'EXPENSE'
      AND YEAR(t.date) = :year
    GROUP BY MONTH(t.date)
    ORDER BY MONTH(t.date)
""")
List<Object[]> getMonthlyExpenses(
        @Param("user") User user,
        @Param("year") int year);
        @Query("""
    SELECT t
    FROM Transaction t
    WHERE t.user = :user
      AND MONTH(t.date) = :month
      AND YEAR(t.date) = :year
    ORDER BY t.date DESC
""")
List<Transaction> getTransactionsByMonth(
        @Param("user") User user,
        @Param("month") int month,
        @Param("year") int year);
        @Query("""
    SELECT t
    FROM Transaction t
    WHERE t.user = :user
      AND (
          LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
          OR LOWER(t.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
      )
    ORDER BY t.date DESC
""")
List<Transaction> searchTransactions(
        @Param("user") User user,
        @Param("keyword") String keyword);
        @Query("""
    SELECT COALESCE(SUM(t.amount), 0)
    FROM Transaction t
    WHERE t.user = :user
      AND t.type = :type
      AND MONTH(t.date) = :month
      AND YEAR(t.date) = :year
""")
Double getMonthlyTotal(
        @Param("user") User user,
        @Param("type") String type,
        @Param("month") int month,
        @Param("year") int year);

@Query("""
    SELECT t.category, SUM(t.amount)
    FROM Transaction t
    WHERE t.user = :user
      AND t.type = 'EXPENSE'
      AND MONTH(t.date) = :month
      AND YEAR(t.date) = :year
    GROUP BY t.category
    ORDER BY SUM(t.amount) DESC
""")
List<Object[]> getMonthlyCategoryExpenses(
        @Param("user") User user,
        @Param("month") int month,
        @Param("year") int year);
}
