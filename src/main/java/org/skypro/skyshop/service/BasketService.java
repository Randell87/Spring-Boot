// org.skypro.skyshop.service.BasketService.java

package org.skypro.skyshop.service;

import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BasketService {

    private final ProductBasket productBasket;
    private final StorageService storageService;

    public BasketService(ProductBasket productBasket, StorageService storageService) {
        this.productBasket = productBasket;
        this.storageService = storageService;
    }

    public void addProductToBasket(UUID productId) {
        storageService.getProductById(productId)
                .orElseThrow(() -> new NoSuchProductException("Товар с ID " + productId + " не найден"));

        productBasket.addProduct(productId);
    }

    public UserBasket getUserBasket() {
        var basketItems = productBasket.getItems();

        List<BasketItem> items = basketItems.entrySet().stream()
                .map(entry -> {
                    UUID id = entry.getKey();
                    int quantity = entry.getValue();
                    Product product = storageService.getProductById(id)
                            .orElseThrow(() -> new NoSuchProductException("Товар с ID " + id + " не найден"));
                    return new BasketItem(product, quantity);
                })
                .toList();

        return new UserBasket(items);
    }
}
