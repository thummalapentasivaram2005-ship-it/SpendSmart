
package com.spendsmart.controller;

import com.spendsmart.entity.User;
import com.spendsmart.entity.Transaction;
import com.spendsmart.repository.UserRepository;
import com.spendsmart.service.TransactionService;

import jakarta.servlet.http.HttpServletResponse;

import org.openpdf.text.Document;
import org.openpdf.text.DocumentException;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Controller
public class PdfReportController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public PdfReportController(
            TransactionService transactionService,
            UserRepository userRepository) {
        this.transactionService = transactionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/reports/monthly/pdf")
    public void downloadMonthlyReport(
            @RequestParam int month,
            @RequestParam int year,
            Authentication authentication,
            HttpServletResponse response)
            throws IOException, DocumentException {

        if (month < 1 || month > 12 || year < 2000 || year > 2100) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid month or year");
            return;
        }

        User user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow();

        Double income = transactionService.getMonthlyTotal(
                user, "INCOME", month, year);

        Double expenses = transactionService.getMonthlyTotal(
                user, "EXPENSE", month, year);

        Double savings = income - expenses;

        List<Object[]> categoryExpenses =
                transactionService.getMonthlyCategoryExpenses(
                        user, month, year);

        List<Transaction> monthlyTransactions =
                transactionService.getTransactionsByMonth(
                        user, month, year)
                        .stream()
                        .filter(t -> "EXPENSE".equals(t.getType()))
                        .toList();

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=spendsmart_monthly_report.pdf");

        Document document = new Document();

        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = FontFactory.getFont(
                FontFactory.HELVETICA, 18, Font.BOLD);

        Font headingFont = FontFactory.getFont(
                FontFactory.HELVETICA, 14, Font.BOLD);

        document.add(new Paragraph("SpendSmart", titleFont));
        document.add(new Paragraph(
                "Monthly Financial Report - "
                + Month.of(month).getDisplayName(
                        TextStyle.FULL, Locale.ENGLISH)
                + " " + year));

        document.add(new Paragraph(" "));

        document.add(new Paragraph("Financial Summary", headingFont));

        document.add(new Paragraph("Total Income: Rs. " + income));
        document.add(new Paragraph("Total Expenses: Rs. " + expenses));
        document.add(new Paragraph("Monthly Savings: Rs. " + savings));

        document.add(new Paragraph(" "));

        document.add(new Paragraph(
                "Category-wise Expense Breakdown", headingFont));

        PdfPTable categoryTable = new PdfPTable(2);
        categoryTable.setWidthPercentage(100);

        addCell(categoryTable, "Category");
        addCell(categoryTable, "Amount");

        for (Object[] row : categoryExpenses) {
            addCell(categoryTable, String.valueOf(row[0]));
            addCell(categoryTable, "Rs. " + row[1]);
        }

        document.add(categoryTable);

        document.add(new Paragraph(" "));

        document.add(new Paragraph(
                "Individual Expense Details", headingFont));

        PdfPTable expenseTable = new PdfPTable(4);
        expenseTable.setWidthPercentage(100);

        addCell(expenseTable, "Title");
        addCell(expenseTable, "Category");
        addCell(expenseTable, "Date");
        addCell(expenseTable, "Amount");

        for (Transaction item : monthlyTransactions) {
            addCell(expenseTable, item.getTitle());
            addCell(expenseTable, item.getCategory());
            addCell(expenseTable, String.valueOf(item.getDate()));
            addCell(expenseTable, "Rs. " + item.getAmount());
        }

        document.add(expenseTable);

        document.close();
    }

    private void addCell(PdfPTable table, String value) {
        PdfPCell cell = new PdfPCell(new Phrase(value));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6);
        table.addCell(cell);
    }
}
