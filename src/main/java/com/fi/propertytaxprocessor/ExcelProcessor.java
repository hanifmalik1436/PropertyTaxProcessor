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
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExcelProcessor {
    
    private FileInputStream fileInputStream;
    private Workbook workbook;
    private String county;
    
    public ExcelProcessor(File file, String county) throws IOException {
        this.fileInputStream = new FileInputStream(file);
        this.workbook = new XSSFWorkbook(fileInputStream);
        this.county = county;
    }
    
    public List<TaxRecord> processExcelFile() throws IOException {
        List<TaxRecord> records = new ArrayList<>();
        Sheet sheet = workbook.getSheetAt(0);
        
        // Skip header row (row 1)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                try {
                    TaxRecord record = parseRow(row, i + 1);
                    if (record != null && record.getAccountNumber() != null) {
                        records.add(record);
                    }
                } catch (Exception e) {
                    System.err.println("Error processing row " + (i + 1) + ": " + e.getMessage());
                }
            }
        }
        
        workbook.close();
        fileInputStream.close();
        return records;
    }
    
    private TaxRecord parseRow(Row row, int rowNumber) {
        TaxRecord record = new TaxRecord();
        
        // TAXID column (column 2)
        Cell taxIdCell = row.getCell(1); // 0-based index
        if (taxIdCell != null) {
            String taxId = getCellValueAsString(taxIdCell).trim();
            if (taxId.startsWith("ACCT")) {
                String accountNumber = taxId.substring(4).trim();
                // Remove any non-numeric characters except for potential separators
                accountNumber = accountNumber.replaceAll("[^0-9]", "");
                record.setAccountNumber(accountNumber);
                record.setTaxId(taxId);
            }
        }
        
        // OwnerName (column 5)
        Cell ownerNameCell = row.getCell(4);
        if (ownerNameCell != null) {
            String ownerName = getCellValueAsString(ownerNameCell).trim();
            record.setOwnerName(cleanOwnerName(ownerName));
        }
        
        // OwnerStreet (column 6)
        Cell ownerStreetCell = row.getCell(5);
        if (ownerStreetCell != null) {
            String ownerStreet = getCellValueAsString(ownerStreetCell).trim();
            record.setOwnerStreet(ownerStreet);
        }
        
        // OwnerCity (column 7)
        Cell ownerCityCell = row.getCell(6);
        if (ownerCityCell != null) {
            String ownerCity = getCellValueAsString(ownerCityCell).trim();
            record.setOwnerCity(ownerCity);
        }
        
        // OwnerState (column 8)
        Cell ownerStateCell = row.getCell(7);
        if (ownerStateCell != null) {
            String ownerState = getCellValueAsString(ownerStateCell).trim();
            record.setOwnerState(ownerState);
        }
        
        // OwnerZIP (column 9)
        Cell ownerZipCell = row.getCell(8);
        if (ownerZipCell != null) {
            String ownerZip = getCellValueAsString(ownerZipCell).trim();
            record.setOwnerZip(cleanZipCode(ownerZip));
        }
        
        // PropStreet (column 10)
        Cell propStreetCell = row.getCell(9);
        if (propStreetCell != null) {
            String propStreet = getCellValueAsString(propStreetCell).trim();
            record.setPropStreet(propStreet);
        }
        
        // PropCity (column 11)
        Cell propCityCell = row.getCell(10);
        if (propCityCell != null) {
            String propCity = getCellValueAsString(propCityCell).trim();
            record.setPropCity(propCity);
        }
        
        // PropState (column 12)
        Cell propStateCell = row.getCell(11);
        if (propStateCell != null) {
            String propState = getCellValueAsString(propStateCell).trim();
            record.setPropState(propState);
        }
        
        // PropZIP (column 13)
        Cell propZipCell = row.getCell(12);
        if (propZipCell != null) {
            String propZip = getCellValueAsString(propZipCell).trim();
            record.setPropZip(cleanZipCode(propZip));
        }
        
        // Description (column 14)
        Cell descriptionCell = row.getCell(13);
        if (descriptionCell != null) {
            String description = getCellValueAsString(descriptionCell).trim();
            record.setDescription(description);
        }
        
        // Exemptions (column 15)
        Cell exemptionsCell = row.getCell(14);
        if (exemptionsCell != null) {
            String exemptions = getCellValueAsString(exemptionsCell).trim();
            record.setExemptions(exemptions);
        }
        
        // Lawsuit (column 16)
        Cell lawsuitCell = row.getCell(15);
        if (lawsuitCell != null) {
            String lawsuit = getCellValueAsString(lawsuitCell).trim();
            record.setLawsuit(lawsuit);
        }
        
        // CurrentDue (column 27)
        Cell currentDueCell = row.getCell(26);
        if (currentDueCell != null) {
            Double currentDue = getCellValueAsDouble(currentDueCell);
            record.setCurrentDue(currentDue != null ? currentDue : 0.0);
        }
        
        // TOTAL DUE (column 28)
        Cell totalDueCell = row.getCell(27);
        if (totalDueCell != null) {
            Double totalDue = getCellValueAsDouble(totalDueCell);
            record.setTotalDue(totalDue != null ? totalDue : 0.0);
        }
        
        // ValueAss (column 21)
        Cell valueAssCell = row.getCell(20);
        if (valueAssCell != null) {
            Double valueAss = getCellValueAsDouble(valueAssCell);
            record.setValueAss(valueAss != null ? valueAss : 0.0);
        }
        
        // ValueLand (column 22)
        Cell valueLandCell = row.getCell(21);
        if (valueLandCell != null) {
            Double valueLand = getCellValueAsDouble(valueLandCell);
            record.setValueLand(valueLand != null ? valueLand : 0.0);
        }
        
        // ValueImp (column 23)
        Cell valueImpCell = row.getCell(22);
        if (valueImpCell != null) {
            Double valueImp = getCellValueAsDouble(valueImpCell);
            record.setValueImp(valueImp != null ? valueImp : 0.0);
        }
        
        record.setCounty(county);
        record.setRowNumber(rowNumber);
        
        return record.getAccountNumber() != null && !record.getAccountNumber().isEmpty() ? record : null;
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) return null;
        try {
            switch (cell.getCellType()) {
                case NUMERIC:
                    return cell.getNumericCellValue();
                case STRING:
                    return Double.parseDouble(cell.getStringCellValue().trim());
                default:
                    return null;
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private String cleanOwnerName(String ownerName) {
        if (ownerName == null || ownerName.isEmpty()) return "";
        
        // Remove _x000D_ and other control characters
        ownerName = ownerName.replaceAll("_x000D_", "").replaceAll("[\\r\\n]", " ").trim();
        
        // Remove extra spaces
        ownerName = ownerName.replaceAll("\\s+", " ").trim();
        
        // Clean up common patterns
        ownerName = ownerName.replaceAll("%\\s+", " % ").trim();
        
        return ownerName;
    }
    
    private String cleanZipCode(String zipCode) {
        if (zipCode == null || zipCode.isEmpty()) return "";
        
        // Extract numeric part of zip code
        Pattern zipPattern = Pattern.compile("\\d{5}(?:-\\d{4})?");
        Matcher matcher = zipPattern.matcher(zipCode);
        if (matcher.find()) {
            return matcher.group();
        }
        
        return zipCode.replaceAll("[^0-9-]", "");
    }
}
