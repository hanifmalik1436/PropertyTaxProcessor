/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.fi.propertytaxprocessor;

/**
 *
 * @author malekmahammadhanif
 */

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class PropertyTaxProcessor extends JFrame {
    
    private JComboBox<String> countyComboBox;
    private JTextField filePathField;
    private JButton browseButton;
    private JButton fetchButton;
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JPanel mainPanel;
    
    private File selectedFile;
    private ExcelProcessor excelProcessor;
    
    public PropertyTaxProcessor() {
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Property Tax Data Processor v1.0");
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        // County dropdown
        countyComboBox = new JComboBox<>(new String[]{"Bexar", "Dallas"});
        countyComboBox.setPreferredSize(new Dimension(150, 25));
        
        // File path field
        filePathField = new JTextField(30);
        filePathField.setEditable(false);
        
        // Browse button
        browseButton = new JButton("Browse");
        browseButton.setPreferredSize(new Dimension(80, 25));
        
        // Fetch button (initially disabled)
        fetchButton = new JButton("Fetch Tax Data");
        fetchButton.setEnabled(false);
        fetchButton.setPreferredSize(new Dimension(150, 25));
        
        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setVisible(false);
        progressBar.setStringPainted(true);
        
        // Status label
        statusLabel = new JLabel("Ready to select file...");
        statusLabel.setBorder(new EmptyBorder(5, 0, 5, 0));
    }
    
    private void setupLayout() {
        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Create title panel
        JPanel titlePanel = createTitlePanel();
        
        // Create file selection panel
        JPanel filePanel = createFileSelectionPanel();
        
        // Create action panel
        JPanel actionPanel = createActionPanel();
        
        // Create status panel
        JPanel statusPanel = createStatusPanel();
        
        // Add panels to main panel
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(filePanel, BorderLayout.CENTER);
        mainPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // Add status panel at bottom
        JPanel fullPanel = new JPanel(new BorderLayout());
        fullPanel.add(mainPanel, BorderLayout.CENTER);
        fullPanel.add(statusPanel, BorderLayout.SOUTH);
        
        add(fullPanel);
        pack();
        setSize(600, 300);
    }
    
    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JLabel titleLabel = new JLabel("Property Tax Data Processor");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(50, 50, 50));
        titlePanel.add(titleLabel);
        return titlePanel;
    }
    
    private JPanel createFileSelectionPanel() {
        JPanel filePanel = new JPanel(new BorderLayout(10, 5));
        
        // County selection
        JPanel countyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        countyPanel.add(new JLabel("County:"));
        countyPanel.add(countyComboBox);
        
        // File selection
        JPanel fileSelectionPanel = new JPanel(new BorderLayout(10, 0));
        fileSelectionPanel.add(new JLabel("Select Excel File:"), BorderLayout.NORTH);
        JPanel filePathPanel = new JPanel(new BorderLayout(5, 0));
        filePathPanel.add(filePathField, BorderLayout.CENTER);
        filePathPanel.add(browseButton, BorderLayout.EAST);
        fileSelectionPanel.add(filePathPanel, BorderLayout.CENTER);
        
        filePanel.add(countyPanel, BorderLayout.NORTH);
        filePanel.add(fileSelectionPanel, BorderLayout.SOUTH);
        
        return filePanel;
    }
    
    private JPanel createActionPanel() {
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        actionPanel.add(fetchButton);
        actionPanel.add(progressBar);
        return actionPanel;
    }
    
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        return statusPanel;
    }
    
    private void setupEventHandlers() {
        browseButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                browseForFile();
            }
        });
        
        fetchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fetchTaxData();
            }
        });
    }
    
    private void browseForFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Excel File");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Excel Files", "xlsx", "xls");
        fileChooser.setFileFilter(filter);
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            filePathField.setText(selectedFile.getAbsolutePath());
            fetchButton.setEnabled(true);
            statusLabel.setText("File selected: " + selectedFile.getName());
        }
    }
    
    private void fetchTaxData() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, "Please select a file first!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        new Thread(() -> {
            try {
                SwingUtilities.invokeLater(() -> {
                    fetchButton.setEnabled(false);
                    progressBar.setVisible(true);
                    progressBar.setValue(0);
                    statusLabel.setText("Processing file and fetching tax data...");
                });
                
                excelProcessor = new ExcelProcessor(selectedFile, countyComboBox.getSelectedItem().toString());
                List<TaxRecord> records = excelProcessor.processExcelFile();
                
                SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(25);
                    statusLabel.setText("Fetching web data for " + records.size() + " records...");
                });
                
                WebTaxFetcher taxFetcher = new WebTaxFetcher();
                List<ProcessedTaxRecord> processedRecords = taxFetcher.fetchTaxData(records);
                
                SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(75);
                    statusLabel.setText("Saving results to CSV...");
                });
                
                CsvProcessor csvProcessor = new CsvProcessor();
                File outputFile = csvProcessor.saveToCsv(processedRecords, selectedFile.getName());
                
                SwingUtilities.invokeLater(() -> {
                    progressBar.setValue(100);
                    statusLabel.setText("Processing complete! Output saved to: " + outputFile.getAbsolutePath());
                    fetchButton.setEnabled(true);
                    progressBar.setVisible(false);
                    JOptionPane.showMessageDialog(this, 
                        "Processing completed successfully!\nOutput file: " + outputFile.getName(), 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                });
                
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("Error occurred: " + ex.getMessage());
                    fetchButton.setEnabled(true);
                    progressBar.setVisible(false);
                    JOptionPane.showMessageDialog(this, 
                        "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
                ex.printStackTrace();
            }
        }).start();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new PropertyTaxProcessor().setVisible(true);
        });
    }
}
