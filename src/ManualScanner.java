import java.io.*;
import java.util.*;

/**
 * ManualScanner - DFA-based Lexical Analyzer WITH ErrorHandler
 * Implements token recognition for 7 token types using a transition table
 * 
 * Tokens: INTEGER, FLOAT, IDENTIFIER, BOOLEAN, PUNCTUATOR, SINGLE_LINE_COMMENT, WHITESPACE
 */
public class ManualScanner {
    
    // Input source code
    private String input;
    private int position;
    private int line;
    private int column;
    
    // Token storage
    private List<Token> tokens;
    private SymbolTable symbolTable;
    private ErrorHandler errorHandler;
    
    // Statistics
    private Map<TokenType, Integer> tokenCounts;
    private int commentCount;
    private int totalLines;
    
    // DFA States (Z0-Z20 from your transition table)
    private static final int Z0 = 0;   // Start state
    private static final int Z1 = 1;   // Integer
    private static final int Z2 = 2;   // Identifier start (single uppercase)
    private static final int Z3 = 3;   // Sign (+/-)
    private static final int Z4 = 4;   // First # of comment
    private static final int Z5 = 5;   // Whitespace
    private static final int Z6 = 6;   // Boolean 't'
    private static final int Z7 = 7;   // Boolean 'f'
    private static final int Z8 = 8;   // Punctuator
    private static final int Z9 = 9;   // Float exponent e/E
    private static final int Z10 = 10; // Float decimal point
    private static final int Z11 = 11; // Identifier continuation
    private static final int Z12 = 12; // Single-line comment
    private static final int Z13 = 13; // Boolean 'tr'
    private static final int Z14 = 14; // Boolean 'fa'
    private static final int Z15 = 15; // Float after decimal
    private static final int Z16 = 16; // Boolean 'tru' or 'fals'
    private static final int Z17 = 17; // Boolean 'fal'
    private static final int Z18 = 18; // Boolean complete
    private static final int Z19 = 19; // Float with exponent
    private static final int Z20 = 20; // Float exponent sign
    private static final int ERROR = -1;
    
    // Accepting states
    private static final Set<Integer> ACCEPTING_STATES = new HashSet<>(Arrays.asList(
        Z1, Z2, Z5, Z8, Z11, Z12, Z15, Z18, Z19
    ));
    
    public ManualScanner() {
        this.tokens = new ArrayList<>();
        this.symbolTable = new SymbolTable();
        this.errorHandler = new ErrorHandler();
        this.tokenCounts = new HashMap<>();
        this.commentCount = 0;
        this.totalLines = 1;
        
        // Initialize token counts
        for (TokenType type : TokenType.values()) {
            tokenCounts.put(type, 0);
        }
    }
    
    /**
     * Scan the input source code and generate tokens
     */
    public void scan(String sourceCode) {
        this.input = sourceCode;
        this.position = 0;
        this.line = 1;
        this.column = 1;
        
        while (position < input.length()) {
            Token token = getNextToken();
            if (token != null) {
                // Skip whitespace and comments from token list but track them
                if (token.getType() == TokenType.WHITESPACE) {
                    // Don't add to tokens list
                } else if (token.getType() == TokenType.SINGLE_LINE_COMMENT) {
                    commentCount++;
                    // Don't add to tokens list
                } else {
                    tokens.add(token);
                    tokenCounts.put(token.getType(), tokenCounts.get(token.getType()) + 1);
                    
                    // Add tokens to symbol table
                     symbolTable.addToken(
                     token.getLexeme(),
                     token.getType().toString(),
                     token.getLine(),
                     token.getColumn()
    );
                }
            }
        }
        
        totalLines = line;
    }
    
    /**
     * Get the next token using DFA-based matching
     */
    private Token getNextToken() {
        if (position >= input.length()) {
            return null;
        }
        
        int startPos = position;
        int startLine = line;
        int startCol = column;
        int state = Z0;
        int lastAcceptState = ERROR;
        int lastAcceptPos = position;
        
        StringBuilder lexeme = new StringBuilder();
        
        // Run the DFA
        while (position < input.length()) {
            char c = input.charAt(position);
            int nextState = getNextState(state, c);
            
            if (nextState == ERROR) {
                break;
            }
            
            state = nextState;
            lexeme.append(c);

            // Identifier length enforcement (max 31 characters)
            if ((state == Z2 || state == Z11) && lexeme.length() > 31) {
                errorHandler.reportInvalidIdentifier(
                startLine,
                startCol,
                lexeme.toString(),
                "Identifier exceeds maximum length of 31 characters"
            );
                return null;  // Stop processing this token
            }

            // Float decimal limit enforcement (max 6 digits after decimal)
            if (state == Z15) {
                int decimalIndex = lexeme.indexOf(".");
                if (decimalIndex != -1) {
                int decimalLength = lexeme.length() - decimalIndex - 1;
                if (decimalLength > 6) {
                errorHandler.reportMalformedLiteral(
                    startLine,
                    startCol,
                    lexeme.toString(),
                    "Float cannot have more than 6 digits after decimal point"
                );
                return null;
            }
    }
}


            position++;
            column++;
            
            // Track line numbers for newlines
            if (c == '\n') {
                line++;
                column = 1;
            }
            
            // Check if current state is accepting
            if (ACCEPTING_STATES.contains(state)) {
                lastAcceptState = state;
                lastAcceptPos = position;
            }
        }
        
        // If we found an accepting state, return that token
        if (lastAcceptState != ERROR) {
            // Backtrack to last accepting position
            int backtrack = position - lastAcceptPos;
            position = lastAcceptPos;
            column -= backtrack;
            
            String tokenLexeme = lexeme.substring(0, lexeme.length() - backtrack);
            TokenType type = getTokenType(lastAcceptState, tokenLexeme);
            
            return new Token(type, tokenLexeme, startLine, startCol);
        }
        
        // Error: no valid token found - use ErrorHandler
        char errorChar = input.charAt(position);
        errorHandler.detectAndReport(state, startLine, startCol, errorChar, lexeme.toString());
        
        // Error recovery: skip invalid character and continue
        position++;
        column++;
        return null;
    }
    
    private int getNextState(int state, char c) {
        switch (state) {
            case Z0: // Start state
                if (Character.isDigit(c)) return Z1;
                if (Character.isUpperCase(c)) return Z2;
                if (c == '+' || c == '-') return Z3;
                if (c == '#') return Z4;
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') return Z5;
                if (c == 't') return Z6;
                if (c == 'f') return Z7;
                if (isPunctuator(c)) return Z8;
                return ERROR;
                
            case Z1: // Integer
                if (Character.isDigit(c)) return Z1;
                if (c == '.') return Z10;
                return ERROR;
                
            case Z2: // Identifier start (single uppercase)
                if (Character.isDigit(c) || Character.isLowerCase(c) || c == '_') return Z11;
                return ERROR;
                
            case Z3: // Sign
                if (Character.isDigit(c)) return Z1;
                return ERROR;
                
            case Z4: // First # of comment
                if (c == '#') return Z12;
                return ERROR;
                
            case Z5: // Whitespace
                if (c == ' ' || c == '\t' || c == '\r' || c == '\n') return Z5;
                return ERROR;
                
            case Z6: // Boolean 't'
                if (c == 'r') return Z13;
                return ERROR;
                
            case Z7: // Boolean 'f'
                if (c == 'a') return Z14;
                return ERROR;
                
            case Z8: // Punctuator (accepting immediately)
                return ERROR;
                
            case Z9: // Float exponent e/E
                if (Character.isDigit(c)) return Z19;
                if (c == '+' || c == '-') return Z20;
                return ERROR;
                
            case Z10: // Float decimal point
                if (Character.isDigit(c)) return Z15;
                return ERROR;
                
            case Z11: // Identifier continuation
                if (Character.isDigit(c) || Character.isLowerCase(c) || c == '_') return Z11;
                return ERROR;
                
            case Z12: // Single-line comment
                if (c != '\n') return Z12;
                return ERROR;
                
            case Z13: // Boolean 'tr'
                if (c == 'u') return Z16;
                return ERROR;
                
            case Z14: // Boolean 'fa'
                if (c == 'l') return Z17;
                return ERROR;
                
            case Z15: // Float after decimal
                if (Character.isDigit(c)) return Z15;
                if (c == 'e' || c == 'E') return Z9;
                return ERROR;
                
            case Z16: // Boolean 'tru' or 'fals'
                if (c == 'e') return Z18;
                return ERROR;
                
            case Z17: // Boolean 'fal'
                if (c == 's') return Z16;
                return ERROR;
                
            case Z18: // Boolean complete
                return ERROR;
                
            case Z19: // Float with exponent
                if (Character.isDigit(c)) return Z19;
                return ERROR;
                
            case Z20: // Float exponent sign
                if (Character.isDigit(c)) return Z19;
                return ERROR;
                
            default:
                return ERROR;
        }
    }
    
    /**
     * Check if character is a punctuator
     */
    private boolean isPunctuator(char c) {
        return c == '(' || c == ')' || c == '{' || c == '}' || 
               c == '[' || c == ']' || c == ',' || c == ';' || c == ':';
    }
    
    /**
     * Determine token type based on accepting state
     */
    private TokenType getTokenType(int state, String lexeme) {
        switch (state) {
            case Z1:
                return TokenType.INTEGER;
            case Z2:
            case Z11:
                return TokenType.IDENTIFIER;
            case Z5:
                return TokenType.WHITESPACE;
            case Z8:
                return TokenType.PUNCTUATOR;
            case Z12:
                return TokenType.SINGLE_LINE_COMMENT;
            case Z15:
            case Z19:
                return TokenType.FLOAT;
            case Z18:
                return TokenType.BOOLEAN;
            default:
                return TokenType.ERROR;
        }
    }
    
    /**
     * Display all tokens
     */
    public void displayTokens() {
        System.out.println("\n========== TOKEN LIST ==========");
        for (Token token : tokens) {
            System.out.println(token);
        }
        System.out.println("=".repeat(50));
    }
    
    /**
     * Display statistics
     */
    public void displayStatistics() {
        System.out.println("\n========== STATISTICS ==========");
        System.out.println("Total Tokens: " + tokens.size());
        System.out.println("Lines Processed: " + totalLines);
        System.out.println("Comments Removed: " + commentCount);
        System.out.println("Errors Found: " + errorHandler.getErrorCount());
        System.out.println("\nToken Counts by Type:");
        System.out.println("-".repeat(40));
        
        for (Map.Entry<TokenType, Integer> entry : tokenCounts.entrySet()) {
            if (entry.getValue() > 0 && entry.getKey() != TokenType.WHITESPACE 
                && entry.getKey() != TokenType.SINGLE_LINE_COMMENT) {
                System.out.printf("%-25s: %d%n", entry.getKey(), entry.getValue());
            }
        }
        System.out.println("=".repeat(40));
    }
    
    /**
     * Display symbol table
     */
    public void displaySymbolTable() {
        symbolTable.display();
    }
    
    /**
     * Display error report using ErrorHandler
     */
    public void displayErrorReport() {
        errorHandler.displayErrorReport();
    }
    
    /**
     * Get all tokens
     */
    public List<Token> getTokens() {
        return tokens;
    }
    
    /**
     * Get error handler
     */
    public ErrorHandler getErrorHandler() {
        return errorHandler;
    }
    
    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java ManualScanner <input_file>");
            return;
        }
        
        try {
            // Read input file
            StringBuilder content = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(args[0]));
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            reader.close();
            
            // Create scanner and scan
            ManualScanner scanner = new ManualScanner();
            scanner.scan(content.toString());
            
            // Display results
            scanner.displayTokens();
            scanner.displayStatistics();
            scanner.displayErrorReport();      // NEW: Display errors using ErrorHandler
            scanner.displaySymbolTable();

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }
}