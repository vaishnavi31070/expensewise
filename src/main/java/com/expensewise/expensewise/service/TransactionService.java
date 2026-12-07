
package com.expensewise.expensewise.service;

import com.expensewise.expensewise.entity.Transaction;
import com.expensewise.expensewise.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.web.multipart.MultipartFile;


@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }


    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .sorted((t1, t2) ->
                    Long.compare(t1.getId(), t2.getId()))
                .toList();
    }

    
    public Double getTotalExpenses() {
        return transactionRepository.findAll()
                .stream()
                .mapToDouble(transaction -> transaction.getAmount())
                .sum();
    }
    

    public List<Object[]> getCategoryWiseExpenses() {
    	return transactionRepository.getCategoryWiseExpenses();
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }
    

    public List<Transaction> getTransactionsByDateRange(
    	LocalDate startDate, LocalDate endDate) {
    	return transactionRepository.findByDateRange(startDate, endDate);
    }
    
    public long getTransactionCount() {
        return transactionRepository.count();
    }

    public double getAverageExpense() {
        long count = transactionRepository.count();

        if (count == 0) {
            return 0.0;
        }

        return getTotalExpenses() / count;
    }
    

    public List<Object[]> getMonthlyExpenses() {
    	return transactionRepository.getMonthlyExpenses();
    }

    public List<Transaction> searchTransactions(String keyword) {

        return transactionRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword);
    }
    
    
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
    
    private List<String> parseCSVLine(String line) {

        List<String> values = new java.util.ArrayList<>();
        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    value.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (current == ',' && !insideQuotes) {

                values.add(value.toString());
                value.setLength(0);

            } else {
                value.append(current);
            }
        }

        values.add(value.toString());

        return values;
    }
    public int importTransactionsFromCSV(MultipartFile file)
            throws IOException {

        int importedCount = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8))) {

            String line;

            // Skip CSV header
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> data = parseCSVLine(line);

                if (data.size() != 6) {
                    continue;
                }

                try {
                    Transaction transaction = new Transaction();

                    transaction.setTitle(data.get(1).trim());
                    transaction.setAmount(
                            Double.parseDouble(data.get(2).trim()));
                    transaction.setCategory(data.get(3).trim());
                    transaction.setDate(
                            LocalDate.parse(data.get(4).trim()));
                    transaction.setDescription(data.get(5));

                    if (transaction.getTitle().isEmpty()
                            || transaction.getCategory().isEmpty()
                            || transaction.getAmount() <= 0) {
                        continue;
                    }

                    saveTransaction(transaction);
                    importedCount++;

                } catch (RuntimeException e) {
                    // Skip rows containing invalid data
                }
            }
        }

        return importedCount;
    }
    
    private String escapeCSV(String value) {

        if (value == null) {
            return "\"\"";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
