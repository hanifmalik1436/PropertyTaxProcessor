/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fi.propertytaxprocessor;

/**
 *
 * @author malekmahammadhanif
 */

import java.io.File;
import java.util.List;
import java.io.FileWriter;
import java.io.IOException;

public class CsvProcessor {
    
    private static final String[] HEADERS = {
        "JDX", "TAXID", "PropID", "LastRun", "OwnerName", "OwnerStreet", "OwnerCity", 
        "OwnerState", "OwnerZIP", "PropStreet", "PropCity", "PropState", "PropZIP", 
        "Description", "Exemptions", "Lawsuit", "BK", "Tax", "Fees", "PriorDue", 
        "LastPayment", "LastPaymentDate", "LastPayer", "PendingPayment", 
        "PendingPaymentDate", "ValueAss", "ValueLand", "ValueImp", "CurrentDue", 
        "TOTAL DUE", "LTV", "law suit active", "FEES2", "TT W FEES 4 PMT", "RATE", 
        "APR", "pmt", "best payment option", "Back of card repayment obligation", 
        "Obligation IF you use entire term", "lesser obligation", "IF PAID BY", 
        "ESTIMATED MAX PURCHASE PRICE", "CASH TO CUSTOMER", "WIGGLE ROOM", 
        "FORECLOSURE", "tax loan amount", "lender name", "MAILER/DELTE", 
        "pmt 24 mts", "MobileHome", "UNIQUE", "BalanceDue", "PaymentDueDate", 
        "LastPaymentAmount", "LastPaymentDateWeb", "AssessedValue", "LandValueWeb", 
        "ImprovementValue", "ExemptionType", "TaxYear"
    };
    
    public File saveToCsv(List<ProcessedTaxRecord> records, String originalFileName) throws IOException {
        // Create output directory
        File outputDir = new File("output");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        
        // Generate output filename
        String baseName = originalFileName.replaceFirst("[.][^.]+$", "");
        String outputFileName = baseName + "_processed.csv";
        File outputFile = new File(outputDir, outputFileName);
        
        try (FileWriter writer = new FileWriter(outputFile)) {
            // Write headers
            writer.append(String.join(",", HEADERS));
            writer.append("\n");
            
            // Write data rows
            for (ProcessedTaxRecord record : records) {
                writeRecord(writer, record);
                writer.append("\n");
            }
        }
        
        return outputFile;
    }
    
    private void writeRecord(FileWriter writer, ProcessedTaxRecord record) throws IOException {
        // Helper method to safely append CSV values
        appendCsvValue(writer, record.getCounty()); // JDX
        appendCsvValue(writer, record.getAccountNumber()); // TAXID (without ACCT prefix)
        appendCsvValue(writer, ""); // PropID
        appendCsvValue(writer, ""); // LastRun
        appendCsvValue(writer, record.getOwnerName());
        appendCsvValue(writer, record.getOwnerStreet());
        appendCsvValue(writer, record.getOwnerCity());
        appendCsvValue(writer, record.getOwnerState());
        appendCsvValue(writer, record.getOwnerZip());
        appendCsvValue(writer, record.getPropStreet());
        appendCsvValue(writer, record.getPropCity());
        appendCsvValue(writer, record.getPropState());
        appendCsvValue(writer, record.getPropZip());
        appendCsvValue(writer, record.getDescription());
        appendCsvValue(writer, record.getExemptions());
        appendCsvValue(writer, record.getLawsuit());
        appendCsvValue(writer, ""); // BK
        appendCsvValue(writer, ""); // Tax
        appendCsvValue(writer, ""); // Fees
        appendCsvValue(writer, ""); // PriorDue
        appendCsvValue(writer, ""); // LastPayment
        appendCsvValue(writer, ""); // LastPaymentDate
        appendCsvValue(writer, ""); // LastPayer
        appendCsvValue(writer, ""); // PendingPayment
        appendCsvValue(writer, ""); // PendingPaymentDate
        appendCsvValue(writer, formatDouble(record.getValueAss()));
        appendCsvValue(writer, formatDouble(record.getValueLand()));
        appendCsvValue(writer, formatDouble(record.getValueImp()));
        appendCsvValue(writer, formatDouble(record.getCurrentDue()));
        appendCsvValue(writer, formatDouble(record.getTotalDue()));
        appendCsvValue(writer, ""); // LTV
        appendCsvValue(writer, ""); // law suit active
        appendCsvValue(writer, ""); // FEES2
        appendCsvValue(writer, ""); // TT W FEES 4 PMT
        appendCsvValue(writer, ""); // RATE
        appendCsvValue(writer, ""); // APR
        appendCsvValue(writer, ""); // pmt
        appendCsvValue(writer, ""); // best payment option
        appendCsvValue(writer, ""); // Back of card repayment obligation
        appendCsvValue(writer, ""); // Obligation IF you use entire term
        appendCsvValue(writer, ""); // lesser obligation
        appendCsvValue(writer, ""); // IF PAID BY
        appendCsvValue(writer, ""); // ESTIMATED MAX PURCHASE PRICE
        appendCsvValue(writer, ""); // CASH TO CUSTOMER
        appendCsvValue(writer, ""); // WIGGLE ROOM
        appendCsvValue(writer, ""); // FORECLOSURE
        appendCsvValue(writer, ""); // tax loan amount
        appendCsvValue(writer, ""); // lender name
        appendCsvValue(writer, ""); // MAILER/DELTE
        appendCsvValue(writer, ""); // pmt 24 mts
        appendCsvValue(writer, ""); // MobileHome
        appendCsvValue(writer, ""); // UNIQUE
        
        // Web scraped data
        appendCsvValue(writer, record.getBalanceDue());
        appendCsvValue(writer, record.getPaymentDueDate());
        appendCsvValue(writer, record.getLastPaymentAmount());
        appendCsvValue(writer, record.getLastPaymentDate());
        appendCsvValue(writer, record.getAssessedValue());
        appendCsvValue(writer, record.getLandValue());
        appendCsvValue(writer, record.getImprovementValue());
        appendCsvValue(writer, record.getExemptionType());
        appendCsvValue(writer, record.getTaxYear());
    }
    
    private void appendCsvValue(FileWriter writer, String value) throws IOException {
        if (value == null) value = "";
        // Escape quotes and wrap in quotes if contains comma or quote
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            value = "\"" + value.replace("\"", "\"\"") + "\"";
        }
        writer.append(value).append(",");
    }
    
    private void appendCsvValue(FileWriter writer, Double value) throws IOException {
        appendCsvValue(writer, value != null ? value.toString() : "");
    }
    
    private String formatDouble(Double value) {
        if (value == null) return "";
        return String.format("%.2f", value);
    }
}
