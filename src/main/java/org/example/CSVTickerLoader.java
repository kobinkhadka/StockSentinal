package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashSet;
import java.util.Set;

public class CSVTickerLoader {

    public static Set<String> loadFromCSV() throws Exception {
        Set<String> tickers = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader("sp500TEST.csv"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Clean line: remove non-printable characters, quotes, trim, uppercase
                String cleaned = line.replaceAll("[^\\p{Print}]", "")
                        .replace("\"", "")
                        .trim()
                        .toUpperCase();

                // Only add if valid (letters, optional dots like BRK.B)
                if (!cleaned.isEmpty() && cleaned.matches("^[A-Z.]+$")) {
                    tickers.add(cleaned);
                } else {
                    System.err.println("Skipping invalid ticker: [" + line + "]");
                }
            }
        }

        // Print all loaded tickers
        for (String ticker : tickers) {
            // System.out.println("Loaded ticker: [" + ticker + "]");
        }

        return tickers;
    }

}
