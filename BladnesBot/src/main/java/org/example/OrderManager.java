package org.example;

import java.util.*;

public class OrderManager {
    private final Map<Long, List<Order>> userOrders = new HashMap<>();

    public void addOrder(long chatId, Order order) {
        userOrders.computeIfAbsent(chatId, k -> new ArrayList<>()).add(order);
    }

    public List<Order> getOrders(long chatId) {
        return userOrders.getOrDefault(chatId, new ArrayList<>());
    }

    public String getCartSummary(long chatId) {
        List<Order> orders = getOrders(chatId);
        if (orders.isEmpty()) {
            return "🛒 Ваша корзина пуста!";
        }

        StringBuilder sb = new StringBuilder("🛍️ Ваша корзина:\n\n");
        double total = 0;
        for (Order o : orders) {
            sb.append("• ").append(o).append("\n");
            total += o.getTotalPrice();
        }
        sb.append("\n💰 Итого: ").append((int)total).append("Сумм");
        sb.append("\n\nЧтобы оформить заказ, напишите администратору.");
        return sb.toString();
    }

    public void clearCart(long chatId) {
        userOrders.remove(chatId);
    }
}
