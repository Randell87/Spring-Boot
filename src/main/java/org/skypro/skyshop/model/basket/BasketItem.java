package org.skypro.skyshop.model.basket;

import org.skypro.skyshop.model.product.Product;

public final record BasketItem(Product product, int quantity) {}