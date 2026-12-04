package com.example.orderbook;

import java.time.Instant;

public class Order {
    public enum Side { BUY, SELL }

    private final long id;
    private final String symbol;
    private final Side side;
    private final double price;
    private int quantity;
    private final Instant timestamp;

    public Order(long id, String symbol, Side side, double price, int quantity) {
        this.id = id;
        this.symbol = symbol;
        this.side = side;
        this.price = price;
        this.quantity = quantity;
        this.timestamp = Instant.now();
    }

    public long getId() { return id; }
    public String getSymbol() { return symbol; }
    public Side getSide() { return side; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public Instant getTimestamp() { return timestamp; }

    public void reduceQuantity(int filled) { this.quantity -= filled; }
}