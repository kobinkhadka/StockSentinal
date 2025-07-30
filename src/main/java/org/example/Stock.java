package org.example;


import lombok.Data;

import java.util.List;

@Data
public class Stock {
    private String ticker;
    private double rsi;
    private List<String> rsiHistoryLines;
}
