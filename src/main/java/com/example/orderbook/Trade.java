package com.example.orderbook;

import java.time.Instant;

public record Trade(long buyOrderId, long sellOrderId, String symbol,
                    double price, int quantity, Instant timestamp) {
}