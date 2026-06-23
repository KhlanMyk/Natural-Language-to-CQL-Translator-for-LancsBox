package com.lancsbox.translator.model;


// Simple container for storing the translation result.
public class TranslationResult {

    private String cqlQuery;
    private String explanation;
    private boolean isValid;

    public TranslationResult(String cqlQuery, String explanation, boolean isValid) {
        this.cqlQuery = cqlQuery;
        this.explanation = explanation;
        this.isValid = isValid;
    }

    public String getCqlQuery() {
        return cqlQuery;
    }

    public String getExplanation() {
        return explanation;
    }

    public boolean isValid() {
        return isValid;
    }
}
