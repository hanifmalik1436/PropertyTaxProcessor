/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fi.propertytaxprocessor;

/**
 *
 * @author malekmahammadhanif
 */

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public class WebTaxFetcher {
    
    private static final String BASE_URL = "https://bexar.acttax.com/act_webdev/bexar/showdetail2.jsp?can=";
    private static final int TIMEOUT = 10000; // 10 seconds
    private static final int MAX_RETRIES = 3;
    
    public List<ProcessedTaxRecord> fetchTaxData(List<TaxRecord> records) {
        List<ProcessedTaxRecord> processedRecords = new ArrayList<>();
        ExecutorService executor = Executors.newFixedThreadPool(5); // Limit concurrent requests
        
        for (TaxRecord record : records) {
            executor.submit(() -> {
                try {
                    ProcessedTaxRecord processedRecord = fetchSingleRecord(record);
                    synchronized (processedRecords) {
                        processedRecords.add(processedRecord);
                    }
                } catch (Exception e) {
                    System.err.println("Error fetching data for account " + record.getAccountNumber() + ": " + e.getMessage());
                }
            });
        }
        
        // Shutdown executor and wait for completion
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        return processedRecords;
    }
    
    private ProcessedTaxRecord fetchSingleRecord(TaxRecord record) throws IOException {
        ProcessedTaxRecord processedRecord = new ProcessedTaxRecord(record);
        
        for (int retry = 0; retry < MAX_RETRIES; retry++) {
            try {
                String url = BASE_URL + record.getAccountNumber();
                System.out.println("Fetching: " + url);
                
                Document doc = Jsoup.connect(url)
                        .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                        .timeout(TIMEOUT)
                        .get();
                
                // Extract data from the page
                extractTaxData(doc, processedRecord);
                return processedRecord; // Success, return the record
                
            } catch (IOException e) {
                System.err.println("Attempt " + (retry + 1) + " failed for account " + record.getAccountNumber() + ": " + e.getMessage());
                if (retry == MAX_RETRIES - 1) {
                    // Last attempt failed, set default values
                    processedRecord.setBalanceDue("ERROR: Unable to fetch");
                    processedRecord.setPaymentDueDate("ERROR: Unable to fetch");
                }
                try {
                    Thread.sleep(1000 * (retry + 1)); // Exponential backoff
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        return processedRecord;
    }
    
    private void extractTaxData(Document doc, ProcessedTaxRecord record) {
        try {
            // Extract balance due
            Elements balanceElements = doc.select("td:containsOwn(Balance Due), td:containsOwn(Amount Due)");
            if (!balanceElements.isEmpty()) {
                String balanceText = balanceElements.first().text();
                // Extract numeric value from balance text
                String balance = extractNumericValue(balanceText);
                record.setBalanceDue(balance);
            }
            
            // Extract payment due date
            Elements dateElements = doc.select("td:containsOwn(Due Date), td:containsOwn(Payment Due)");
            if (!dateElements.isEmpty()) {
                String dateText = dateElements.first().text();
                record.setPaymentDueDate(dateText.trim());
            }
            
            // Extract last payment amount
            Elements paymentElements = doc.select("td:containsOwn(Last Payment), td:containsOwn(Payment Amount)");
            if (!paymentElements.isEmpty()) {
                String paymentText = paymentElements.first().text();
                String paymentAmount = extractNumericValue(paymentText);
                record.setLastPaymentAmount(paymentAmount);
            }
            
            // Extract last payment date
            Elements paymentDateElements = doc.select("td:containsOwn(Payment Date)");
            if (!paymentDateElements.isEmpty()) {
                record.setLastPaymentDate(paymentDateElements.first().text().trim());
            }
            
            // Extract assessed value
            Elements assessedElements = doc.select("td:containsOwn(Assessed Value), td:containsOwn(Total Value)");
            if (!assessedElements.isEmpty()) {
                String assessedText = assessedElements.first().text();
                String assessedValue = extractNumericValue(assessedText);
                record.setAssessedValue(assessedValue);
            }
            
            // Extract land value
            Elements landElements = doc.select("td:containsOwn(Land Value)");
            if (!landElements.isEmpty()) {
                String landText = landElements.first().text();
                String landValue = extractNumericValue(landText);
                record.setLandValue(landValue);
            }
            
            // Extract improvement value
            Elements improvementElements = doc.select("td:containsOwn(Improvement Value), td:containsOwn(Building Value)");
            if (!improvementElements.isEmpty()) {
                String improvementText = improvementElements.first().text();
                String improvementValue = extractNumericValue(improvementText);
                record.setImprovementValue(improvementValue);
            }
            
            // Extract exemption type
            Elements exemptionElements = doc.select("td:containsOwn(Exemption), td:containsOwn(Homestead)");
            if (!exemptionElements.isEmpty()) {
                record.setExemptionType(exemptionElements.first().text().trim());
            }
            
            // Extract tax year
            Elements yearElements = doc.select("td:containsOwn(Tax Year)");
            if (!yearElements.isEmpty()) {
                record.setTaxYear(yearElements.first().text().trim());
            }
            
            // Extract additional property details if available
            Elements addressElements = doc.select("td:containsOwn(Property Address), td:containsOwn(Location)");
            if (!addressElements.isEmpty()) {
                String address = addressElements.first().text().trim();
                // Parse address if needed
                parseAddress(address, record);
            }
            
        } catch (Exception e) {
            System.err.println("Error extracting data for account " + record.getAccountNumber() + ": " + e.getMessage());
            record.setBalanceDue("ERROR: Data extraction failed");
        }
    }
    
    private String extractNumericValue(String text) {
        if (text == null || text.isEmpty()) return "";
        
        // Extract dollar amounts or numeric values
        Pattern pattern = Pattern.compile("[$]?\\s*([0-9,]+(?:\\.[0-9]{2})?)");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String value = matcher.group(1).replace(",", "");
            return "$" + value;
        }
        
        // Extract just numbers if no dollar sign
        pattern = Pattern.compile("([0-9,]+(?:\\.[0-9]+)?)");
        matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).replace(",", "");
        }
        
        return text.trim();
    }
    
    private void parseAddress(String address, ProcessedTaxRecord record) {
        if (address == null || address.isEmpty()) return;
        
        // Basic address parsing - this can be enhanced based on actual page structure
        String[] parts = address.split(",");
        if (parts.length > 0) {
            record.setPropStreet(parts[0].trim());
        }
        if (parts.length > 1) {
            record.setPropCity(parts[1].trim());
        }
        if (parts.length > 2) {
            String stateZip = parts[2].trim();
            String[] stateZipParts = stateZip.split(" ");
            if (stateZipParts.length > 1) {
                record.setPropState(stateZipParts[0].trim());
                record.setPropZip(stateZipParts[1].trim());
            }
        }
    }
}
