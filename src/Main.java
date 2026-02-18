 import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java Main <input-file>");
            return;
        }

        // Ensure test directory exists
        File outputDir = new File("test");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        File outputFile = new File(outputDir, "result.txt");

        // Save original console output
        PrintStream console = System.out;

        // Create file output stream
        PrintStream fileOut = new PrintStream(new FileOutputStream(outputFile));

        // Create a combined output stream (console + file)
        PrintStream dualOut = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) throws IOException {
                console.write(b);
                fileOut.write(b);
            }
        }, true);

        System.setOut(dualOut);
Yylex lexer = new Yylex(new FileReader(args[0]));
        Token token;


        // Statistics
        Map<TokenType, Integer> counts = new EnumMap<>(TokenType.class);
        Map<String, Token> firstOccurrence = new LinkedHashMap<>();
        Map<String, Integer> frequency = new HashMap<>();
        int errorCount = 0;



        System.out.println("\n========== TOKEN LIST ==========");
        while ((token = lexer.yylex()) != null) {
            if (token.getType() == TokenType.ERROR) {
                errorCount++;          // count but do not print or add to symbol table
                continue;
            }
            System.out.println(token);
            counts.put(token.getType(), counts.getOrDefault(token.getType(), 0) + 1);
            String lexeme = token.getLexeme();
            frequency.put(lexeme, frequency.getOrDefault(lexeme, 0) + 1);
            if (!firstOccurrence.containsKey(lexeme)) {
                firstOccurrence.put(lexeme, token);
            }
        }
        System.out.println("==================================================\n");

        // Statistics
        int totalTokens = counts.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("========== STATISTICS ==========");
        System.out.println("Total Tokens: " + totalTokens);
        System.out.println("Lines Processed: " + lexer.getLine());
        System.out.println("Comments Removed: " + lexer.getCommentCount());
        System.out.println("Errors Found: " + errorCount);
        System.out.println("\nToken Counts by Type:");
        System.out.println("----------------------------------------");
        for (TokenType type : TokenType.values()) {
            if (type != TokenType.ERROR && type != TokenType.WHITESPACE && type != TokenType.SINGLE_LINE_COMMENT) {
                System.out.printf("%-25s: %d\n", type, counts.getOrDefault(type, 0));
            }
        }
        System.out.println("========================================\n");

        // Symbol table
        System.out.println("========== SYMBOL TABLE ==========");
        System.out.printf("%-20s %-15s %-10s %-10s %s\n",
                "Name", "Type", "First Line", "First Col", "Frequency");
        System.out.println("==================================================================================");
        for (Map.Entry<String, Token> entry : firstOccurrence.entrySet()) {
            Token t = entry.getValue();
            System.out.printf("%-20s %-15s Line: %-5d Col: %-5d Frequency: %d\n",
                    t.getLexeme(),
                    t.getType(),
                    t.getLine(),
                    t.getColumn(),
                    frequency.get(t.getLexeme()));
        }
        System.out.println("==================================================================================");
        System.out.println("Total Symbols: " + firstOccurrence.size());
    }
}