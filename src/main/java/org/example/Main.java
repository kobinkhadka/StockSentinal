package org.example;

import java.util.Set;

public class Main {
    public static void main(String[] args) throws Exception {


        Set<String> tickers = CSVTickerLoader.loadFromCSV();

        for(String ticker : tickers){

           Stock stockDetails =  RSIApiService.fetchMonthlyRSI(ticker);

           RSISignalService.analyzeMonthlyRSI(stockDetails);

            System.out.println(RSISignalService.analyzeMonthlyRSI(stockDetails));

        }

    }
}