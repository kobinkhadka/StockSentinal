package org.example;

import java.util.Set;

public class Main {
    public static void main(String[] args) throws Exception {


        Set<String> tickers = CSVTickerLoader.loadFromCSV();

        for(String ticker : tickers){

           System.out.println(RSISignalService.analyzeMonthlyRSI(RSIApiService.fetchMonthlyRSI(ticker)));

        }

    }
}