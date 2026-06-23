package com.lancsbox.translator.service;


// Check CQL validity 
 
public class ValidationService {

    
    // Returns true if the query looks like a valid CQL
     
    public boolean isValid(String cql) {
        if (cql == null || cql.trim().isEmpty()) {
            return false;
        }

        String query = cql.trim();

        // Check if brackets are balanced
        if (!bracketsAreBalanced(query)) {
            return false;
        }

        // The query should be one of the following:
        
        if (isTokenQuery(query)) return true; // Token query: starts with [
        if (isXmlQuery(query)) return true; // XML query: starts with <
        if (isPunctuationQuery(query)) return true; // Punctuation query: starts with /
        if (isSmartQuery(query)) return true; // Smart query: uppercase letters and underscores
        if (isWordQuery(query)) return true; // Word query: letters, digits, spaces, *, |, ', (, )

        return false;
    }

    
     // Returns an error message if there's a problem with the CQL query, or null if everything is fine.
     
    public String getErrorMessage(String cql) {
        if (cql == null || cql.trim().isEmpty()) {
            return "Query is empty";
        }

        if (!bracketsAreBalanced(cql.trim())) {
            return "Brackets are not balanced (check [ ] { } ( ))";
        }

        if (!isValid(cql)) {
            return "Does not look like a CQL query. Expected: [attr=\"val\"], NOUN, <s/>, etc.";
        }

        return null; 
    }

    // helper methods

    // Token query
    private boolean isTokenQuery(String query) {
        return query.startsWith("[");
    }

    // XML query
    private boolean isXmlQuery(String query) {
        return query.startsWith("<");
    }

    // Punctuation
    private boolean isPunctuationQuery(String query) {
        return query.startsWith("/");
    }

    // Smart query: NOUN, VERB, SPLIT_INFINITIVE, EMOTION
    private boolean isSmartQuery(String query) {
        return query.matches("[A-Z_]+");
    }

    // Regular word query: "cup of tea", "big*", "red | green"
    private boolean isWordQuery(String query) {
        // Allow letters, digits, spaces 
        return query.matches("[\\w\\s*|'()]+");
    }

    // Check all brackets
    private boolean bracketsAreBalanced(String query) {
        int square = 0; 
        int curly = 0; 
        int paren = 0; 

        boolean inString = false; // do not count brackets inside strings

        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);

            // Track entering/exiting a string
            if (c == '"' && (i == 0 || query.charAt(i - 1) != '\\')) {
                inString = !inString;
                continue;
            }

            if (inString) continue; // do not count brackets inside strings

            if (c == '[') square++;
            else if (c == ']') square--;
            else if (c == '{') curly++;
            else if (c == '}') curly--;
            else if (c == '(') paren++;
            else if (c == ')') paren--;

            // If it becomes negative, closing without opening
            if (square < 0 || curly < 0 || paren < 0) return false;
        }

        // All should return to 0
        return square == 0 && curly == 0 && paren == 0;
    }
}
