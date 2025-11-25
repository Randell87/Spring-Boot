package org.skypro.skyshop.model.basket;

import java.util.List;

public record UserBasket(List<BasketItem> items) {
    public UserBasket {
        items = List.copyOf(items);
    }

    public int total() {
        return items.stream()
                .mapToInt(item -> item.product().getPrice() * item.quantity())
                .sum();
    }
}