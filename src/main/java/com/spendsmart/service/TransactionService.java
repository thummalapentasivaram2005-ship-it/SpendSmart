
package com.spendsmart.service;

import com.spendsmart.entity.Transaction;
import com.spendsmart.entity.User;
import com.spendsmart.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction addTransaction(Transaction transaction, User user) {

    validateTransaction(transaction);

    transaction.setUser(user);

    return transactionRepository.save(transaction);
}

    public List<Transaction> getUserTransactions(User user) {
        return transactionRepository.findByUser(user);
    }

    public Double getTotalIncome(User user) {
        return transactionRepository.getTotalByUserAndType(user, "INCOME");
    }

    public Double getTotalExpenses(User user) {
        return transactionRepository.getTotalByUserAndType(user, "EXPENSE");
    }

    public Double getBalance(User user) {
        return getTotalIncome(user) - getTotalExpenses(user);
    }
  public Transaction updateTransaction(
        Long id, Transaction updatedTransaction, User user) {

    validateTransaction(updatedTransaction);

    Transaction existingTransaction = transactionRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new IllegalArgumentException("Transaction not found"));

    existingTransaction.setTitle(updatedTransaction.getTitle().trim());
    existingTransaction.setAmount(updatedTransaction.getAmount());
    existingTransaction.setType(updatedTransaction.getType());
    existingTransaction.setCategory(updatedTransaction.getCategory().trim());
    existingTransaction.setDate(updatedTransaction.getDate());

    return transactionRepository.save(existingTransaction);
}

public void deleteTransaction(Long id, User user) {

    Transaction transaction = transactionRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new IllegalArgumentException("Transaction not found"));

    transactionRepository.delete(transaction);
}
public Double getCategoryExpenses(
        User user, String category, int month, int year) {

    return transactionRepository.getCategoryExpenses(
            user, category, month, year);
}
public List<Object[]> getMonthlyExpenses(User user, int year) {
    return transactionRepository.getMonthlyExpenses(user, year);
}
public List<Transaction> getTransactionsByMonth(User user, int month, int year) {
    return transactionRepository.getTransactionsByMonth(user, month, year);
}
public List<Transaction> searchTransactions(User user, String keyword) {
    return transactionRepository.searchTransactions(user, keyword);
}
public Double getMonthlyTotal(
        User user, String type, int month, int year) {

    return transactionRepository.getMonthlyTotal(
            user, type, month, year);
}

public List<Object[]> getMonthlyCategoryExpenses(
        User user, int month, int year) {

    return transactionRepository.getMonthlyCategoryExpenses(
            user, month, year);
}
private void validateTransaction(Transaction transaction) {

    if (transaction.getTitle() == null ||
            transaction.getTitle().trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Transaction title cannot be empty");
    }

    if (transaction.getAmount() <= 0 ||
            !Double.isFinite(transaction.getAmount())) {
        throw new IllegalArgumentException(
                "Amount must be greater than zero");
    }

    if (transaction.getCategory() == null ||
            transaction.getCategory().trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Category cannot be empty");
    }

    if (transaction.getDate() == null) {
        throw new IllegalArgumentException(
                "Transaction date is required");
    }

    if (transaction.getDate().isAfter(java.time.LocalDate.now())) {
        throw new IllegalArgumentException(
                "Future transaction dates are not allowed");
    }

    if (transaction.getType() == null ||
            !(transaction.getType().equalsIgnoreCase("INCOME") ||
              transaction.getType().equalsIgnoreCase("EXPENSE"))) {
        throw new IllegalArgumentException(
                "Transaction type must be INCOME or EXPENSE");
    }
}
}
