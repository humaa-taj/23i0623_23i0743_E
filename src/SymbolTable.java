import java.util.*;

public class SymbolTable {

    private static class SymbolEntry {
        String lexeme;
        String type;
        int firstLine;
        int firstColumn;
        int frequency;

        SymbolEntry(String lexeme, String type, int line, int column) {
            this.lexeme = lexeme;
            this.type = type;
            this.firstLine = line;
            this.firstColumn = column;
            this.frequency = 1;
        }

        void incrementFrequency() {
            this.frequency++;
        }

        @Override
        public String toString() {
            return String.format("%-20s %-15s Line: %-5d Col: %-5d Frequency: %d",
                    lexeme, type, firstLine, firstColumn, frequency);
        }
    }

    private Map<String, SymbolEntry> symbolTable;

    public SymbolTable() {
        this.symbolTable = new LinkedHashMap<>();
    }

    /**
     * Add any token to symbol table
     */
    public void addToken(String lexeme, String type, int line, int column) {
        String key = lexeme + "_" + type; // prevent mixing INTEGER 3 and FLOAT 3.0

        if (symbolTable.containsKey(key)) {
            symbolTable.get(key).incrementFrequency();
        } else {
            symbolTable.put(key, new SymbolEntry(lexeme, type, line, column));
        }
    }

    public void display() {
        System.out.println("\n========== SYMBOL TABLE ==========");
        System.out.printf("%-20s %-15s %-12s %-12s %s%n",
                "Name", "Type", "First Line", "First Col", "Frequency");
        System.out.println("=".repeat(80));

        for (SymbolEntry entry : symbolTable.values()) {
            System.out.println(entry);
        }

        System.out.println("=".repeat(80));
        System.out.println("Total Symbols: " + symbolTable.size());
    }

    public int getSize() {
        return symbolTable.size();
    }
}
