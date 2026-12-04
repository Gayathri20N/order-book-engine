package com.example.orderbook;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderBookTest {

    private OrderBook book;

    @BeforeEach
    void setUp() {
        book = new OrderBook("ABC");
    }

    private Order buy(long id, double price, int qty) {
        return new Order(id, "ABC", Order.Side.BUY, price, qty);
    }

    private Order sell(long id, double price, int qty) {
        return new Order(id, "ABC", Order.Side.SELL, price, qty);
    }

    @Test
    void noTradeWhenPricesDoNotCross() {
        book.addOrder(sell(1, 105.0, 10));
        List<Trade> trades = book.addOrder(buy(2, 100.0, 10));

        assertTrue(trades.isEmpty());
        assertEquals(1, book.buyCount());
        assertEquals(1, book.sellCount());
    }

    @Test
    void fullMatchAtRestingPrice() {
        book.addOrder(sell(1, 100.0, 10));
        List<Trade> trades = book.addOrder(buy(2, 102.0, 10));

        assertEquals(1, trades.size());
        assertEquals(100.0, trades.get(0).price(), 0.0001);
        assertEquals(10, trades.get(0).quantity());
        assertEquals(0, book.buyCount());
        assertEquals(0, book.sellCount());
    }

    @Test
    void partialFillLeavesRemainderInBook() {
        book.addOrder(sell(1, 100.0, 5));
        List<Trade> trades = book.addOrder(buy(2, 100.0, 8));

        assertEquals(1, trades.size());
        assertEquals(5, trades.get(0).quantity());
        assertEquals(1, book.buyCount());   // 3 shares still waiting
        assertEquals(0, book.sellCount());
    }

    @Test
    void bestPriceMatchesFirst() {
        book.addOrder(sell(1, 102.0, 5));
        book.addOrder(sell(2, 100.0, 5));
        List<Trade> trades = book.addOrder(buy(3, 105.0, 5));

        assertEquals(1, trades.size());
        assertEquals(2, trades.get(0).sellOrderId()); // cheaper seller first
    }

    @Test
    void earlierOrderMatchesFirstAtSamePrice() {
        book.addOrder(sell(1, 100.0, 5));
        book.addOrder(sell(2, 100.0, 5));
        List<Trade> trades = book.addOrder(buy(3, 100.0, 5));

        assertEquals(1, trades.size());
        assertEquals(1, trades.get(0).sellOrderId()); // first in line
    }

    @Test
    void oneBigOrderMatchesSeveralSmallOnes() {
        book.addOrder(sell(1, 100.0, 4));
        book.addOrder(sell(2, 101.0, 4));
        List<Trade> trades = book.addOrder(buy(3, 101.0, 8));

        assertEquals(2, trades.size());
        assertEquals(0, book.sellCount());
        assertEquals(0, book.buyCount());
    }
}