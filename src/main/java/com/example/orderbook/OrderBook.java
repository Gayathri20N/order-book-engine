package com.example.orderbook;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class OrderBook {
    private final String symbol;

    // Buys: highest price first; same price -> earliest first
    private final PriorityQueue<Order> buys = new PriorityQueue<>(
            Comparator.comparingDouble(Order::getPrice).reversed()
                    .thenComparing(Order::getTimestamp)
                    .thenComparingLong(Order::getId));

    // Sells: lowest price first; same price -> earliest first
    private final PriorityQueue<Order> sells = new PriorityQueue<>(
            Comparator.comparingDouble(Order::getPrice)
                    .thenComparing(Order::getTimestamp)
                    .thenComparingLong(Order::getId));

    public OrderBook(String symbol) {
        this.symbol = symbol;
    }

    public List<Trade> addOrder(Order order) {
        if (!order.getSymbol().equals(symbol)) {
            throw new IllegalArgumentException("Wrong symbol for this order book");
        }

        List<Trade> trades = new ArrayList<>();
        PriorityQueue<Order> opposite = order.getSide() == Order.Side.BUY ? sells : buys;

        while (order.getQuantity() > 0 && !opposite.isEmpty()
                && pricesCross(order, opposite.peek())) {
            Order resting = opposite.peek();
            int qty = Math.min(order.getQuantity(), resting.getQuantity());

            // Trade happens at the resting order's price
            Order buy = order.getSide() == Order.Side.BUY ? order : resting;
            Order sell = order.getSide() == Order.Side.SELL ? order : resting;
            trades.add(new Trade(buy.getId(), sell.getId(), symbol,
                    resting.getPrice(), qty, Instant.now()));

            order.reduceQuantity(qty);
            resting.reduceQuantity(qty);
            if (resting.getQuantity() == 0) {
                opposite.poll();
            }
        }

        // Anything left over waits in the book
        if (order.getQuantity() > 0) {
            (order.getSide() == Order.Side.BUY ? buys : sells).add(order);
        }
        return trades;
    }

    private boolean pricesCross(Order incoming, Order resting) {
        return incoming.getSide() == Order.Side.BUY
                ? incoming.getPrice() >= resting.getPrice()
                : incoming.getPrice() <= resting.getPrice();
    }

    public int buyCount() { return buys.size(); }
    public int sellCount() { return sells.size(); }
}