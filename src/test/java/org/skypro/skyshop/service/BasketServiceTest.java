package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skypro.skyshop.exception.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.skypro.skyshop.model.product.Product;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

public class BasketServiceTest {

    private BasketService basketService;
    private ProductBasket productBasketMock;
    private StorageService storageServiceMock;

    @BeforeEach
    void setUp() {
        productBasketMock = mock(ProductBasket.class);
        storageServiceMock = mock(StorageService.class);
        basketService = new BasketService(productBasketMock, storageServiceMock);
    }

    // Сценарий 1: Добавление несуществующего товара → исключение
    @Test
    void addProductToBasket_shouldThrowNoSuchProductException_whenProductDoesNotExist() {
        // Arrange
        UUID nonExistentId = UUID.randomUUID();
        when(storageServiceMock.getProductById(nonExistentId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> basketService.addProductToBasket(nonExistentId))
                .isInstanceOf(NoSuchProductException.class)
                .hasMessage("Товар с ID " + nonExistentId + " не найден");
    }

    // Сценарий 2: Добавление существующего товара → вызывается addProduct у ProductBasket
    @Test
    void addProductToBasket_shouldCallAddProductOnBasket_whenProductExists() {
        // Arrange
        UUID productId = UUID.randomUUID();
        Product product = mock(Product.class);
        when(storageServiceMock.getProductById(productId))
                .thenReturn(Optional.of(product));

        // Act
        basketService.addProductToBasket(productId);

        // Assert
        verify(productBasketMock).addProduct(productId);
    }

    // Сценарий 3
    @Test
    void getUserBasket_shouldReturnEmptyBasket_whenBasketIsEmpty() {
        when(productBasketMock.getItems()).thenReturn(Map.of());

        UserBasket userBasket = basketService.getUserBasket();

        assertThat(userBasket.items()).isEmpty();      // ← items(), не getItems()
        assertThat(userBasket.total()).isEqualTo(0);   // ← total(), не getTotal()
    }

    // Сценарий 4
    @Test
    void getUserBasket_shouldReturnCorrectBasket_whenBasketHasItems() {
        // Arrange
        UUID productId = UUID.randomUUID();
        Product product = mock(Product.class); //
        when(product.getId()).thenReturn(productId);
        when(product.getName()).thenReturn("Хлеб");
        when(product.getPrice()).thenReturn(45);

        when(storageServiceMock.getProductById(productId))
                .thenReturn(Optional.of(product));

        when(productBasketMock.getItems())
                .thenReturn(Map.of(productId, 2)); // 2 штуки

        // Act
        UserBasket userBasket = basketService.getUserBasket();

        // Assert
        assertThat(userBasket.items()).hasSize(1);
        BasketItem item = userBasket.items().get(0);
        assertThat(item.product()).isEqualTo(product); // ← теперь product виден
        assertThat(item.quantity()).isEqualTo(2);
        assertThat(userBasket.total()).isEqualTo(90);
    }

    // Дополнительный сценарий: товар в корзине, но удалён из StorageService → ошибка
    @Test
    void getUserBasket_shouldThrowException_whenBasketContainsNonExistentProduct() {
        // Arrange
        UUID productId = UUID.randomUUID();
        when(productBasketMock.getItems())
                .thenReturn(Map.of(productId, 1));
        when(storageServiceMock.getProductById(productId))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> basketService.getUserBasket())
                .isInstanceOf(NoSuchProductException.class)
                .hasMessage("Товар с ID " + productId + " не найден");
    }
}