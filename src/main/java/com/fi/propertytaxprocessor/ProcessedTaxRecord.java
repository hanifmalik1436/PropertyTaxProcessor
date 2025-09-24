/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fi.propertytaxprocessor;

/**
 *
 * @author malekmahammadhanif
 */

public class ProcessedTaxRecord extends TaxRecord {
    // Additional fields from web scraping
    private String balanceDue;
    private String paymentDueDate;
    private String lastPaymentAmount;
    private String lastPaymentDate;
    private String assessedValue;
    private String landValue;
    private String improvementValue;
    private String exemptionType;
    private String taxYear;
    
    // Constructors
    public ProcessedTaxRecord() {
        super();
    }
    
    public ProcessedTaxRecord(TaxRecord record) {
        super();
        setCounty(record.getCounty());
        setTaxId(record.getTaxId());
        setAccountNumber(record.getAccountNumber());
        setOwnerName(record.getOwnerName());
        setOwnerStreet(record.getOwnerStreet());
        setOwnerCity(record.getOwnerCity());
        setOwnerState(record.getOwnerState());
        setOwnerZip(record.getOwnerZip());
        setPropStreet(record.getPropStreet());
        setPropCity(record.getPropCity());
        setPropState(record.getPropState());
        setPropZip(record.getPropZip());
        setDescription(record.getDescription());
        setExemptions(record.getExemptions());
        setLawsuit(record.getLawsuit());
        setCurrentDue(record.getCurrentDue());
        setTotalDue(record.getTotalDue());
        setValueAss(record.getValueAss());
        setValueLand(record.getValueLand());
        setValueImp(record.getValueImp());
        setRowNumber(record.getRowNumber());
    }
    
    // Getters and Setters for web data
    public String getBalanceDue() { return balanceDue; }
    public void setBalanceDue(String balanceDue) { this.balanceDue = balanceDue; }
    
    public String getPaymentDueDate() { return paymentDueDate; }
    public void setPaymentDueDate(String paymentDueDate) { this.paymentDueDate = paymentDueDate; }
    
    public String getLastPaymentAmount() { return lastPaymentAmount; }
    public void setLastPaymentAmount(String lastPaymentAmount) { this.lastPaymentAmount = lastPaymentAmount; }
    
    public String getLastPaymentDate() { return lastPaymentDate; }
    public void setLastPaymentDate(String lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }
    
    public String getAssessedValue() { return assessedValue; }
    public void setAssessedValue(String assessedValue) { this.assessedValue = assessedValue; }
    
    public String getLandValue() { return landValue; }
    public void setLandValue(String landValue) { this.landValue = landValue; }
    
    public String getImprovementValue() { return improvementValue; }
    public void setImprovementValue(String improvementValue) { this.improvementValue = improvementValue; }
    
    public String getExemptionType() { return exemptionType; }
    public void setExemptionType(String exemptionType) { this.exemptionType = exemptionType; }
    
    public String getTaxYear() { return taxYear; }
    public void setTaxYear(String taxYear) { this.taxYear = taxYear; }
}
