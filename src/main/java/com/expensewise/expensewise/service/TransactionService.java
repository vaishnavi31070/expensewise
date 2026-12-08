
package com.expensewise.expensewise.service;

import com.expensewise.expensewise.entity.Transaction;
import com.expensewise.expensewise.entity.User;
import com.expensewise.expensewise.repository.TransactionRepository;
import com.expensewise.expensewise.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.web.multipart.MultipartFile;
import java.util.Locale;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {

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

    // Save a new transaction or update an existing owned transaction
    public Transaction saveTransaction(Transaction transaction) {

        User currentUser = getCurrentUser();

        if (transaction.getId() == null) {

            transaction.setUser(currentUser);
            return transactionRepository.save(transaction);
        }

        Transaction existingTransaction =
                transactionRepository.findByIdAndUser(
                        transaction.getId(), currentUser)
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found."));

        existingTransaction.setTitle(transaction.getTitle());
        existingTransaction.setAmount(transaction.getAmount());
        existingTransaction.setCategory(transaction.getCategory());
        existingTransaction.setDate(transaction.getDate());
        existingTransaction.setDescription(transaction.getDescription());

        return transactionRepository.save(existingTransaction);
    }

    // Get all transactions belonging to the logged-in user
    public List<Transaction> getAllTransactions() {

        return transactionRepository.findAllByUserOrderByIdAsc(
                getCurrentUser());
    }

    // Calculate total expenses for the logged-in user
    public Double getTotalExpenses() {

        Double total = transactionRepository.getTotalExpenses(
                getCurrentUser());

        return total == null ? 0.0 : total;
    }

    // Get category-wise expenses
    public List<Object[]> getCategoryWiseExpenses() {

        return transactionRepository.getCategoryWiseExpenses(
                getCurrentUser());
    }

    // Get a transaction only if it belongs to the logged-in user
    public Optional<Transaction> getTransactionById(Long id) {

        return transactionRepository.findByIdAndUser(
                id, getCurrentUser());
    }

    // Delete only the logged-in user's transaction
    public void deleteTransaction(Long id) {

        Transaction transaction =
                transactionRepository.findByIdAndUser(
                        id, getCurrentUser())
                .orElseThrow(() ->
                        new IllegalArgumentException("Transaction not found."));

        transactionRepository.delete(transaction);
    }

    // Filter transactions by date range
    public List<Transaction> getTransactionsByDateRange(
            LocalDate startDate, LocalDate endDate) {

        return transactionRepository.findByDateRange(
                getCurrentUser(), startDate, endDate);
    }

    // Get transaction count for the logged-in user
    public long getTransactionCount() {

        return transactionRepository.countByUser(getCurrentUser());
    }

    // Calculate average expense
    public double getAverageExpense() {

        long count = getTransactionCount();

        if (count == 0) {
            return 0.0;
        }

        return getTotalExpenses() / count;
    }

    // Get monthly expenses
    public List<Object[]> getMonthlyExpenses() {

        return transactionRepository.getMonthlyExpenses(
                getCurrentUser());
    }

    // Search the logged-in user's transactions
    public List<Transaction> searchTransactions(String keyword) {

        User currentUser = getCurrentUser();

        return transactionRepository
                .findByUserAndTitleContainingIgnoreCaseOrUserAndCategoryContainingIgnoreCase(
                        currentUser, keyword,
                        currentUser, keyword);
    }

    // Export only the logged-in user's transactions to CSV
    public String exportTransactionsToCSV() {

        List<Transaction> transactions = getAllTransactions();

        StringBuilder csv = new StringBuilder();

        csv.append("ID,Title,Amount,Category,Date,Description\n");

        for (Transaction transaction : transactions) {

            csv.append(transaction.getId()).append(",");
            csv.append(escapeCSV(transaction.getTitle())).append(",");
            csv.append(transaction.getAmount()).append(",");
            csv.append(escapeCSV(transaction.getCategory())).append(",");
            csv.append(transaction.getDate()).append(",");
            csv.append(escapeCSV(transaction.getDescription()));
            csv.append("\n");
        }

        return csv.toString();
    }

    

    // Import CSV transactions for the logged-in user
	public int importTransactionsFromCSV(MultipartFile file)
	        throws IOException {
	
	    // Validate uploaded CSV file
	    if (file == null || file.isEmpty()) {
	        throw new IllegalArgumentException(
	                "Please select a CSV file.");
	    }
	
	    if (file.getSize() > 2 * 1024 * 1024) {
	        throw new IllegalArgumentException(
	                "CSV file size must not exceed 2 MB.");
	    }
	
	    String fileName = file.getOriginalFilename();
	
	    if (fileName == null ||
	            !fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
	        throw new IllegalArgumentException(
	                "Only CSV files are allowed.");
	    }
	
	    int importedCount = 0;
	
	    CSVFormat format = CSVFormat.DEFAULT.builder()
	            .setHeader()
	            .setSkipHeaderRecord(true)
	            .setIgnoreEmptyLines(true)
	            .setTrim(true)
	            .get();
	
	    try (BufferedReader reader = new BufferedReader(
	                new InputStreamReader(
	                        file.getInputStream(),
	                        StandardCharsets.UTF_8));
	         CSVParser parser = format.parse(reader)) {
	
	        // Validate CSV headers
	        java.util.Map<String, Integer> headers =
	                parser.getHeaderMap();
	
	        if (headers == null || headers.size() != 6
	                || !headers.containsKey("ID")
	                || !headers.containsKey("Title")
	                || !headers.containsKey("Amount")
	                || !headers.containsKey("Category")
	                || !headers.containsKey("Date")
	                || !headers.containsKey("Description")) {
	
	            throw new IllegalArgumentException(
	                    "Invalid CSV format. Please use the ExpenseWise CSV template.");
	        }
	
	        for (CSVRecord record : parser) {
	
	            if (!record.isConsistent()) {
	                continue;
	            }
	
	            try {
	                Transaction transaction = new Transaction();
	
	                transaction.setTitle(record.get("Title").trim());
	
	                transaction.setAmount(
	                        Double.parseDouble(record.get("Amount").trim()));
	
	                transaction.setCategory(
	                        record.get("Category").trim());
	
	                transaction.setDate(
	                        LocalDate.parse(record.get("Date").trim()));
	
	                transaction.setDescription(
	                        record.get("Description"));
	
	                String title = transaction.getTitle();
	                String category = transaction.getCategory();
	                String description = transaction.getDescription();
	
	                if (title.isEmpty()
	                        || title.length() > 100
	                        || category.isEmpty()
	                        || category.length() > 100
	                        || (description != null
	                                && description.length() > 500)
	                        || !Double.isFinite(transaction.getAmount())
	                        || transaction.getAmount() <= 0) {
	
	                    continue;
	                }
	
	                // Save transaction under the logged-in user
	                saveTransaction(transaction);
	                importedCount++;
	
	            } catch (IllegalArgumentException | java.time.DateTimeException e) {
	                // Skip rows containing invalid transaction data
	            }
	        }
	    }
	
	    return importedCount;
	}
	


    // Escape special characters in CSV values
	private String escapeCSV(String value) {

	    if (value == null) {
	        return "\"\"";
	    }

	    String safeValue = value;

	    String trimmedValue = safeValue.stripLeading();

	    if (!trimmedValue.isEmpty()
	            && "=+-@".indexOf(trimmedValue.charAt(0)) >= 0) {

	        safeValue = "'" + safeValue;
	    }

	    return "\"" + safeValue.replace("\"", "\"\"") + "\"";
	}
}
