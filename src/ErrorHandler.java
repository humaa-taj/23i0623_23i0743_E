import java.util.*;

/**
 * ErrorHandler class
 * Handles detection, reporting, and recovery from lexical errors
 * Part 3: Error Handling (10 Marks)
 */
public class ErrorHandler {
    
    // Error tracking
    private List<LexicalError> errors;
    private int errorCount;
    
    /**
     * Inner class to represent a lexical error
     */
    public static class LexicalError {
        private String errorType;
        private int line;
        private int column;
        private String lexeme;
        private String reason;
        
        public LexicalError(String errorType, int line, int column, String lexeme, String reason) {
            this.errorType = errorType;
            this.line = line;
            this.column = column;
            this.lexeme = lexeme;
            this.reason = reason;
        }
        
        @Override
        public String toString() {
            return String.format("[%s] Line %d, Col %d: '%s' - %s", 
                               errorType, line, column, lexeme, reason);
        }
        
        public String getErrorType() { return errorType; }
        public int getLine() { return line; }
        public int getColumn() { return column; }
        public String getLexeme() { return lexeme; }
        public String getReason() { return reason; }
    }
    
    public ErrorHandler() {
        this.errors = new ArrayList<>();
        this.errorCount = 0;
    }
    
    /**
     * Report an invalid character error
     */
    public void reportInvalidCharacter(int line, int column, char character) {
        String lexeme = String.valueOf(character);
        String reason = "Invalid character not recognized by the language";
        addError("INVALID_CHARACTER", line, column, lexeme, reason);
        System.err.println("Error at Line " + line + ", Col " + column + 
                          ": Invalid character '" + character + "'");
    }
    
    /**
     * Report a malformed literal error
     */
    public void reportMalformedLiteral(int line, int column, String lexeme, String specificReason) {
        addError("MALFORMED_LITERAL", line, column, lexeme, specificReason);
        System.err.println("Error at Line " + line + ", Col " + column + 
                          ": Malformed literal '" + lexeme + "' - " + specificReason);
    }
    
    /**
     * Report an invalid identifier error
     */
    public void reportInvalidIdentifier(int line, int column, String lexeme, String specificReason) {
        addError("INVALID_IDENTIFIER", line, column, lexeme, specificReason);
        System.err.println("Error at Line " + line + ", Col " + column + 
                          ": Invalid identifier '" + lexeme + "' - " + specificReason);
    }
    
    /**
     * Report an unclosed multi-line comment error (for bonus task)
     */
    public void reportUnclosedComment(int line, int column, String lexeme) {
        String reason = "Multi-line comment not closed before end of file";
        addError("UNCLOSED_COMMENT", line, column, lexeme, reason);
        System.err.println("Error at Line " + line + ", Col " + column + 
                          ": Unclosed multi-line comment");
    }
    
    /**
     * Detect and report specific error types based on DFA state and input
     */
    public void detectAndReport(int state, int line, int column, char currentChar, String partialLexeme) {
        // Check for invalid identifier - starts with lowercase
        if (state == 0 && Character.isLowerCase(currentChar)) {
            reportInvalidIdentifier(line, column, String.valueOf(currentChar), 
                                  "Identifiers must start with uppercase letter (A-Z)");
            return;
        }
        
        // Check for invalid identifier - starts with digit
        if (state == 0 && Character.isDigit(currentChar) && 
            partialLexeme.length() > 0 && Character.isLetter(partialLexeme.charAt(0))) {
            reportInvalidIdentifier(line, column, partialLexeme + currentChar, 
                                  "Identifiers cannot start with a digit");
            return;
        }
        
        // Check for multiple decimal points
        if (partialLexeme.contains(".") && currentChar == '.') {
            reportMalformedLiteral(line, column, partialLexeme + currentChar, 
                                 "Multiple decimal points in number");
            return;
        }
        
        // Check for incomplete float (decimal with no digits after)
        if (state == 10 && !Character.isDigit(currentChar)) {
            reportMalformedLiteral(line, column, partialLexeme, 
                                 "Expected digit after decimal point");
            return;
        }
        
        // Check for float starting with decimal point
        if (state == 0 && currentChar == '.' && 
            (partialLexeme.isEmpty() || !Character.isDigit(partialLexeme.charAt(partialLexeme.length()-1)))) {
            reportMalformedLiteral(line, column, String.valueOf(currentChar), 
                                 "Float must start with a digit, not decimal point");
            return;
        }
        
        // Check for unterminated string (would need quotes in language)
        if (partialLexeme.startsWith("\"") && !partialLexeme.endsWith("\"") && currentChar == '\n') {
            reportMalformedLiteral(line, column, partialLexeme, 
                                 "Unterminated string literal");
            return;
        }
        
        // Check for invalid identifier - exceeds max length (31 chars)
        if ((state == 2 || state == 11) && partialLexeme.length() > 31) {
            reportInvalidIdentifier(line, column, partialLexeme, 
                                  "Identifier exceeds maximum length of 31 characters");
            return;
        }
        
        // Check for invalid comment (single # instead of ##)
        if (state == 4 && currentChar != '#') {
            reportInvalidCharacter(line, column, '#');
            return;
        }
        
        // Check for special invalid characters
        if (currentChar == '@' || currentChar == '$' || currentChar == '&' || 
            currentChar == '~' || currentChar == '`' || currentChar == '\\') {
            reportInvalidCharacter(line, column, currentChar);
            return;
        }
        
        // Generic invalid character
        if (!Character.isLetterOrDigit(currentChar) && !Character.isWhitespace(currentChar) &&
            currentChar != '(' && currentChar != ')' && currentChar != '{' && currentChar != '}' &&
            currentChar != '[' && currentChar != ']' && currentChar != ',' && currentChar != ';' &&
            currentChar != ':' && currentChar != '+' && currentChar != '-' && currentChar != '.' &&
            currentChar != '#' && currentChar != '_') {
            reportInvalidCharacter(line, column, currentChar);
            return;
        }
    }
    
    /**
     * Add an error to the error list
     */
    private void addError(String errorType, int line, int column, String lexeme, String reason) {
        errors.add(new LexicalError(errorType, line, column, lexeme, reason));
        errorCount++;
    }
    
    /**
     * Recover from error - skip to next valid token
     * Returns the number of characters to skip
     */
    public int recover(String input, int currentPosition) {
        int skipCount = 1; // Default: skip one character
        
        // Skip until we find whitespace or a known delimiter
        while (currentPosition + skipCount < input.length()) {
            char c = input.charAt(currentPosition + skipCount);
            
            // Stop at whitespace
            if (Character.isWhitespace(c)) {
                break;
            }
            
            // Stop at punctuators
            if (c == '(' || c == ')' || c == '{' || c == '}' || 
                c == '[' || c == ']' || c == ',' || c == ';' || c == ':') {
                break;
            }
            
            // Stop at operators
            if (c == '+' || c == '-' || c == '=') {
                break;
            }
            
            skipCount++;
        }
        
        return skipCount;
    }
    
    /**
     * Check if there are any errors
     */
    public boolean hasErrors() {
        return errorCount > 0;
    }
    
    /**
     * Get total error count
     */
    public int getErrorCount() {
        return errorCount;
    }
    
    /**
     * Get all errors
     */
    public List<LexicalError> getErrors() {
        return new ArrayList<>(errors);
    }
    
    /**
     * Display error report
     */
    public void displayErrorReport() {
        if (errorCount == 0) {
            System.out.println("\n✓ No lexical errors found!");
            return;
        }
        
        System.out.println("\n========== ERROR REPORT ==========");
        System.out.println("Total Errors Found: " + errorCount);
        System.out.println("=".repeat(50));
        
        // Group errors by type
        Map<String, Integer> errorTypeCounts = new HashMap<>();
        for (LexicalError error : errors) {
            errorTypeCounts.put(error.getErrorType(), 
                              errorTypeCounts.getOrDefault(error.getErrorType(), 0) + 1);
        }
        
        System.out.println("\nErrors by Type:");
        for (Map.Entry<String, Integer> entry : errorTypeCounts.entrySet()) {
            System.out.printf("  %-25s: %d%n", entry.getKey(), entry.getValue());
        }
        
        System.out.println("\nDetailed Error List:");
        System.out.println("-".repeat(50));
        for (LexicalError error : errors) {
            System.out.println(error);
        }
        System.out.println("=".repeat(50));
    }
    
    /**
     * Clear all errors (useful for scanning multiple files)
     */
    public void reset() {
        errors.clear();
        errorCount = 0;
    }
}