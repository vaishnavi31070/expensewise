
package com.expensewise.expensewise.controller;

import com.expensewise.expensewise.entity.Transaction;
import com.expensewise.expensewise.service.TransactionService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.List;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.nio.charset.StandardCharsets;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Display the add transaction form
    @GetMapping("/add")
    public String showAddTransactionForm(Model model) {
        model.addAttribute("transaction", new Transaction());
        return "add-transaction";
    }

    // Display all transactions

    @GetMapping
    public String getAllTransactions(Model model) {
    	List<Transaction> transactions =
    			transactionService.getAllTransactions();

    	model.addAttribute("transactions", transactions);

    	Double totalExpenses = transactionService.getTotalExpenses();
    	model.addAttribute("totalExpenses", totalExpenses);

    	List<Object[]> categoryExpenses =
    			transactionService.getCategoryWiseExpenses();

    	model.addAttribute("categoryExpenses", categoryExpenses);

    	return "transactions";
    }


 // Save a new transaction
    @PostMapping
    public String saveTransaction(
            @Valid @ModelAttribute Transaction transaction,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "add-transaction";
        }

        transactionService.saveTransaction(transaction);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Transaction saved successfully!");

        return "redirect:/transactions";
    }

    // Display the edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return transactionService.getTransactionById(id)
                .map(transaction -> {
                    model.addAttribute("transaction", transaction);
                    return "edit-transaction";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Transaction not found!");
                    return "redirect:/transactions";
                });
    }

    // Update an existing transaction
    @PostMapping("/update/{id}")
    public String updateTransaction(
        @PathVariable Long id,
        @Valid @ModelAttribute Transaction transaction,
        BindingResult bindingResult,
        RedirectAttributes redirectAttributes) {

    	if (bindingResult.hasErrors()) {
    		transaction.setId(id);
    		return "edit-transaction";
    	}

    	try {
    		transaction.setId(id);
    		transactionService.saveTransaction(transaction);

    		redirectAttributes.addFlashAttribute(
                "successMessage",
                "Transaction updated successfully!");

    	} catch (IllegalArgumentException e) {

    		redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Transaction not found!");

    	}

    	return "redirect:/transactions";
    }


    // Delete a transaction
    @PostMapping("/delete/{id}")
    public String deleteTransaction(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        if (transactionService.getTransactionById(id).isPresent()) {
            transactionService.deleteTransaction(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Transaction deleted successfully!");
        } else {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Transaction not found!");
        }

        return "redirect:/transactions";
    }
    


    @GetMapping("/filter")
    public String filterTransactionsByDate(
    		@RequestParam
    		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    		LocalDate startDate,

    		@RequestParam
    		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    		LocalDate endDate,

    		Model model) {
    	
    	if (startDate.isAfter(endDate)) {
    	    model.addAttribute("transactions", java.util.Collections.emptyList());
    	    model.addAttribute("totalExpenses", 0.0);
    	    model.addAttribute("categoryExpenses",
    	            java.util.Collections.emptyList());
    	    model.addAttribute("errorMessage",
    	            "Start date cannot be later than end date.");
    	    return "transactions";
    	}
    	
    	List<Transaction> transactions =
    			transactionService.getTransactionsByDateRange(
    					startDate, endDate);

    	model.addAttribute("transactions", transactions);
    	model.addAttribute("totalExpenses",
    			transactions.stream()
                    	.mapToDouble(transaction -> transaction.getAmount())
                    	.sum());

    	model.addAttribute("categoryExpenses",
            java.util.Collections.emptyList());

    	model.addAttribute("startDate", startDate);
    	model.addAttribute("endDate", endDate);
    	model.addAttribute("filtered", true);

    	return "transactions";
    }


    @GetMapping("/search")
    public String searchTransactions(
            @RequestParam(required = false, defaultValue = "") String keyword,
            Model model) {

        List<Transaction> transactions;

        if (keyword.trim().isEmpty()) {
            transactions = transactionService.getAllTransactions();
        } else {
            transactions = transactionService.searchTransactions(keyword.trim());
        }

        model.addAttribute("transactions", transactions);

        model.addAttribute(
                "totalExpenses",
                transactions.stream()
                        .mapToDouble(transaction -> transaction.getAmount())
                        .sum()
        );

        model.addAttribute("categoryExpenses",
                java.util.Collections.emptyList());

        model.addAttribute("keyword", keyword);
        model.addAttribute("searched", true);

        return "transactions";
    }
    
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {

    	model.addAttribute(
    			"totalExpenses",
    			transactionService.getTotalExpenses()
    			);

    	model.addAttribute(
    			"transactionCount",
    			transactionService.getTransactionCount()
    			);

    	model.addAttribute(
    			"averageExpense",
    			transactionService.getAverageExpense()
    			);
    	
    	model.addAttribute("monthlyExpenses",
    	        transactionService.getMonthlyExpenses());
    	
    	model.addAttribute("categoryExpenses",
    	        transactionService.getCategoryWiseExpenses());
    	return "dashboard";
    }
    
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportTransactions() {

        String csvData = transactionService.exportTransactionsToCSV();

        byte[] csvBytes = csvData.getBytes(StandardCharsets.UTF_8);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType("text/csv")
        );

        headers.setContentDispositionFormData(
                "attachment", "ExpenseWise_Transactions.csv"
        );

        headers.setContentLength(csvBytes.length);

        return new ResponseEntity<>(
                csvBytes,
                headers,
                HttpStatus.OK
        );
    }

    @PostMapping("/import")
    public String importTransactions(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Please select a CSV file!");
            return "redirect:/transactions";
        }

        try {
            int importedCount =
                    transactionService.importTransactionsFromCSV(file);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    importedCount + " transactions imported successfully!");

        } catch (IOException | RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to import CSV file. Please check its format and data.");
        }

        return "redirect:/transactions";
    }

}
