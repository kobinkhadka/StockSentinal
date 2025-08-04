package org.example;


import java.util.List;

public class RSISignalService {

    public static String analyzeMonthlyRSI(Stock stock) {

        if (stock == null || stock.getRsiHistoryLines() == null || stock.getRsiHistoryLines().size() < 3) {
            return "No sufficient RSI data.";
        }

        List<String> history = stock.getRsiHistoryLines();
        double rsiNow = stock.getRsi();
        double rsiPrev = rsiNow;

        try {
            String prevLine = history.get(2);
            rsiPrev = Double.parseDouble(prevLine.substring(prevLine.indexOf(":") + 1).trim());
        } catch (Exception ignored) {}

        String signal = getSignalString(rsiNow, rsiPrev);

        String header = stock.getTicker() + " | RSI: " + String.format("%.2f", rsiNow) + " | Signal: " + signal;
        String historyText = "Last 12 months RSI:\n";

        for (String line : history) {
            historyText += "  " + line + "\n";
        }

        return header + "\n" + historyText;

    }





    private static String getSignalString(double rsiNow, double rsiPrev) {

        final String RESET = "\u001B[0m";
        final String BOLD = "\u001B[1m";
        final String RED = "\u001B[31m";
        final String GREEN = "\u001B[32m";
        final String YELLOW = "\u001B[33m";

        if (rsiNow < 30 && rsiNow > rsiPrev) {
            return GREEN + BOLD + "LAST 12 MONTHS RSI SIGNALS: BUY" + RESET;
        } else if (rsiNow > 70 && rsiNow < rsiPrev) {
            return RED + BOLD + "LAST 12 MONTHS RSI SIGNALS: SELL" + RESET;
        } else {
            return YELLOW + BOLD + "LAST 12 MONTHS RSI SIGNALS: HOLD" + RESET;
        }
    }
}
