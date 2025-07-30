package org.example;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class RSIApiService {

    private static final String RSI_API_KEY = "e58446bf455a41e48cbfdcd79ad1edcb";

    public static Stock fetchMonthlyRSI(String symbol) throws IOException, InterruptedException {
        if (symbol == null || symbol.isBlank() || !symbol.matches("^[A-Z.]+$")) {
            throw new IllegalArgumentException("Invalid Ticker: " + symbol);
        }

        String rsiEndpoint = String.format(
                "https://api.twelvedata.com/rsi?apikey=%s&interval=1month&symbol=%s",
                RSI_API_KEY, symbol.toUpperCase()
        );

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(rsiEndpoint))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JsonElement jsonElement = JsonParser.parseString(response.body());
        if (!jsonElement.isJsonObject()) {
            throw new IllegalStateException("Unexpected response format: not a JSON object.");
        }

        JsonObject jsonObject = jsonElement.getAsJsonObject();

        // Check for error message
        if (jsonObject.has("status") && "error".equalsIgnoreCase(jsonObject.get("status").getAsString())) {
            String message = jsonObject.has("message") ? jsonObject.get("message").getAsString() : "Unknown error";
            throw new IllegalStateException("API error: " + message);
        }

        if (!jsonObject.has("values") || !jsonObject.get("values").isJsonArray()) {
            throw new IllegalStateException("RSI data not found in the response for symbol: " + symbol);
        }

        JsonArray valuesArray = jsonObject.getAsJsonArray("values");
        String actualSymbol = jsonObject.has("meta") ? jsonObject.getAsJsonObject("meta").get("symbol").getAsString() : symbol;

        // Parse latest RSI value (index 0) for quick access
        JsonObject latestEntry = valuesArray.get(0).getAsJsonObject();
        double latestRSI = latestEntry.has("rsi") ? latestEntry.get("rsi").getAsDouble() : Double.NaN;

        // Build RSI history lines (last 12 months)
        Stock stock = new Stock();
        stock.setTicker(actualSymbol);
        stock.setRsi(latestRSI);

        // Store RSI history as list of Strings for convenience
        var historyList = new java.util.ArrayList<String>();
        for (int i = 0; i < Math.min(12, valuesArray.size()); i++) {
            JsonObject entry = valuesArray.get(i).getAsJsonObject();
            String date = entry.has("datetime") ? entry.get("datetime").getAsString() : "N/A";
            double rsi = entry.has("rsi") ? entry.get("rsi").getAsDouble() : Double.NaN;
            historyList.add(String.format("%s: %.2f" + "\n", date, rsi));
        }
        stock.setRsiHistoryLines(historyList);

        return stock;
    }
}
