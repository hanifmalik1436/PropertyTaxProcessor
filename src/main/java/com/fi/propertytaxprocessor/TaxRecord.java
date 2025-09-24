/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.fi.propertytaxprocessor;

/**
 *
 * @author malekmahammadhanif
 */

public class TaxRecord {
    private String county;
    private String taxId;
    private String accountNumber;
    private String ownerName;
    private String ownerStreet;
    private String ownerCity;
    private String ownerState;
    private String ownerZip;
    private String propStreet;
    private String propCity;
    private String propState;
    private String propZip;
    private String description;
    private String exemptions;
    private String lawsuit;
    private Double currentDue;
    private Double totalDue;
    private Double valueAss;
    private Double valueLand;
    private Double valueImp;
    private int rowNumber;
    
    // Constructors
    public TaxRecord() {}
    
    // Getters and Setters
    public String getCounty() { return county; }
    public void setCounty(String county) { this.county = county; }
    
    public String getTaxId() { return taxId; }
    public void setTaxId(String taxId) { this.taxId = taxId; }
    
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    
    public String getOwnerStreet() { return ownerStreet; }
    public void setOwnerStreet(String ownerStreet) { this.ownerStreet = ownerStreet; }
    
    public String getOwnerCity() { return ownerCity; }
    public void setOwnerCity(String ownerCity) { this.ownerCity = ownerCity; }
    
    public String getOwnerState() { return ownerState; }
    public void setOwnerState(String ownerState) { this.ownerState = ownerState; }
    
    public String getOwnerZip() { return ownerZip; }
    public void setOwnerZip(String ownerZip) { this.ownerZip = ownerZip; }
    
    public String getPropStreet() { return propStreet; }
    public void setPropStreet(String propStreet) { this.propStreet = propStreet; }
    
    public String getPropCity() { return propCity; }
    public void setPropCity(String propCity) { this.propCity = propCity; }
    
    public String getPropState() { return propState; }
    public void setPropState(String propState) { this.propState = propState; }
    
    public String getPropZip() { return propZip; }
    public void setPropZip(String propZip) { this.propZip = propZip; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getExemptions() { return exemptions; }
    public void setExemptions(String exemptions) { this.exemptions = exemptions; }
    
    public String getLawsuit() { return lawsuit; }
    public void setLawsuit(String lawsuit) { this.lawsuit = lawsuit; }
    
    public Double getCurrentDue() { return currentDue; }
    public void setCurrentDue(Double currentDue) { this.currentDue = currentDue; }
    
    public Double getTotalDue() { return totalDue; }
    public void setTotalDue(Double totalDue) { this.totalDue = totalDue; }
    
    public Double getValueAss() { return valueAss; }
    public void setValueAss(Double valueAss) { this.valueAss = valueAss; }
    
    public Double getValueLand() { return valueLand; }
    public void setValueLand(Double valueLand) { this.valueLand = valueLand; }
    
    public Double getValueImp() { return valueImp; }
    public void setValueImp(Double valueImp) { this.valueImp = valueImp; }
    
    public int getRowNumber() { return rowNumber; }
    public void setRowNumber(int rowNumber) { this.rowNumber = rowNumber; }
    
    @Override
    public String toString() {
        return "TaxRecord{" +
                "county='" + county + '\'' +
                ", accountNumber='" + accountNumber + '\'' +
                ", ownerName='" + ownerName + '\'' +
                ", totalDue=" + totalDue +
                '}';
    }
}
