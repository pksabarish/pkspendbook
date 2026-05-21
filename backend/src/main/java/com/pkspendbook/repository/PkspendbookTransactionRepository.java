package com.pkspendbook.repository;

import com.pkspendbook.entity.PkspendbookTransaction;
import com.pkspendbook.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PkspendbookTransactionRepository extends JpaRepository<PkspendbookTransaction, Long> {

    @Query("""
            SELECT t FROM PkspendbookTransaction t
            JOIN FETCH t.category
            WHERE t.user.id = :userId
            ORDER BY t.transactionDate DESC, t.id DESC
            """)
    List<PkspendbookTransaction> findByUserIdOrderByTransactionDateDescIdDesc(@Param("userId") Long userId);

    Optional<PkspendbookTransaction> findByTwilioMessageSid(String twilioMessageSid);

    boolean existsByTwilioMessageSid(String twilioMessageSid);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0) FROM PkspendbookTransaction t
            WHERE t.user.id = :userId AND t.type = :type
            AND t.transactionDate BETWEEN :from AND :to
            """)
    BigDecimal sumAmountByUserAndTypeBetween(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("""
            SELECT t.transactionDate, COALESCE(SUM(t.amount), 0) FROM PkspendbookTransaction t
            WHERE t.user.id = :userId AND t.type = :type
            AND t.transactionDate BETWEEN :from AND :to
            GROUP BY t.transactionDate ORDER BY t.transactionDate
            """)
    List<Object[]> sumByDay(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("""
            SELECT c.name, COALESCE(SUM(t.amount), 0) FROM PkspendbookTransaction t
            JOIN t.category c
            WHERE t.user.id = :userId AND t.type = :type
            AND t.transactionDate BETWEEN :from AND :to
            GROUP BY c.name ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> sumByCategory(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}
