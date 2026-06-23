package com.lancsbox.translator.ui;

import com.lancsbox.translator.model.TranslationResult;
import com.lancsbox.translator.service.TranslationService;
import com.lancsbox.translator.service.ValidationService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;


public class SearchWindow extends JFrame {

    // Services 
    private final TranslationService translationService;
    private final ValidationService  validationService;

    // UI Components
    private JTextField inputField;       // input field for the question
    private JButton    translateButton;  // "Translate" button
    private JTextArea  cqlOutput;        // field for CQL result
    private JTextArea  explanationOutput;// field for explanation
    private JLabel     statusLabel;      // status (OK / error / loading)

    public SearchWindow() {
        this.translationService = new TranslationService();
        this.validationService  = new ValidationService();
        buildWindow();
    }

    private void buildWindow() {
        setTitle("LancsBox CQL Translator");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        // Main panel with padding
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel inputLabel = new JLabel("Enter your question in English:");
        inputField = new JTextField();
        inputField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        translateButton = new JButton("Translate");
        translateButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        translateButton.addActionListener(this::onTranslateClicked);

        // If pressed enter trigger translation
        inputField.addActionListener(this::onTranslateClicked);

        // CQL result section
        JLabel cqlLabel = new JLabel("Generated CQL:");
        cqlOutput = new JTextArea(3, 50);
        cqlOutput.setEditable(false);
        cqlOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        cqlOutput.setBackground(new Color(240, 240, 240));
        cqlOutput.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        cqlOutput.setLineWrap(true);

        // Copy button
        JButton copyButton = new JButton("Copy CQL");
        copyButton.addActionListener(e -> copyToClipboard(cqlOutput.getText()));

        // Explanation section
        JLabel explanationLabel = new JLabel("Explanation:");
        explanationOutput = new JTextArea(4, 50);
        explanationOutput.setEditable(false);
        explanationOutput.setLineWrap(true);
        explanationOutput.setWrapStyleWord(true);
        explanationOutput.setBackground(new Color(240, 240, 240));
        explanationOutput.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        // Status line
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));

        // Assemble everything
        mainPanel.add(inputLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(inputField);
        mainPanel.add(Box.createVerticalStrut(8));
        mainPanel.add(translateButton);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(cqlLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(new JScrollPane(cqlOutput));
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(copyButton);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(explanationLabel);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(new JScrollPane(explanationOutput));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(statusLabel);

        add(mainPanel);
    }

    // Called when the Translate button (or Enter) is pressed
    private void onTranslateClicked(ActionEvent e) {
        String userInput = inputField.getText().trim();

        if (userInput.isEmpty()) {
            showStatus("Enter your question!", Color.RED);
            return;
        }

        // Disable the button while the request is in progress
        translateButton.setEnabled(false);
        cqlOutput.setText("...");
        explanationOutput.setText("...");
        showStatus("Sending request to Ollama...", Color.BLUE);

        // Make the request to Ollama in a separate thread, so the UI doesn't freeze
        SwingWorker<TranslationResult, Void> worker = new SwingWorker<>() {

            @Override
            protected TranslationResult doInBackground() throws Exception {
                return translationService.translate(userInput);
            }

            @Override
            protected void done() {
                translateButton.setEnabled(true);

                try {
                    TranslationResult result = get();
                    showResult(result);
                } catch (Exception ex) {
                    // Network error or Ollama is not running
                    cqlOutput.setText("");
                    explanationOutput.setText("");
                    showStatus("Error: " + ex.getCause().getMessage(), Color.RED);
                }
            }
        };

        worker.execute();
    }

    // Display the result in the fields
    private void showResult(TranslationResult result) {
        cqlOutput.setText(result.getCqlQuery());
        explanationOutput.setText(result.getExplanation());

        if (!result.isValid()) {
            // CQL did not pass validation
            String error = validationService.getErrorMessage(result.getCqlQuery());
            showStatus("Warning: " + error, Color.ORANGE.darker());
        } else {
            showStatus("CQL is valid.", new Color(0, 128, 0));
        }
    }

    // Copies text to the clipboard
    private void copyToClipboard(String text) {
        if (text == null || text.isEmpty()) return;

        java.awt.datatransfer.StringSelection selection =
                new java.awt.datatransfer.StringSelection(text);
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);

        showStatus("Copied to clipboard!", new Color(0, 100, 0));
    }

    // Changes the text and color of the status line
    private void showStatus(String message, Color color) {
        statusLabel.setText(message);
        statusLabel.setForeground(color);
    }
}
