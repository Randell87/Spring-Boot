package org.skypro.skyshop.service;

import org.skypro.skyshop.model.article.Article;
import org.skypro.skyshop.model.product.*;
import org.skypro.skyshop.model.search.Searchable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class StorageService {

    private final Map<UUID, Product> products = new ConcurrentHashMap<>();
    private final Map<UUID, Article> articles = new ConcurrentHashMap<>();

    public StorageService() {
        // Инициализация через отдельный метод
        initTestData();
    }

    private void initTestData() {
        // Генерируем UUID один раз для каждого объекта
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID p3Id = UUID.randomUUID();
        UUID a1Id = UUID.randomUUID();
        UUID a2Id = UUID.randomUUID();

        // Продукты
        Product p1 = new SimpleProduct(p1Id, "Хлеб", 45);
        Product p2 = new DiscountedProduct(p2Id, "Молоко", 120, 10);
        Product p3 = new FixPriceProduct(p3Id, "Батончик");

        // Статьи
        Article a1 = new Article(a1Id, "Как испечь хлеб", "Возьмите муку, воду и дрожжи...");
        Article a2 = new Article(a2Id, "Польза молока", "Молоко содержит кальций и витамин D...");

        // Добавляем в хранилища
        products.put(p1Id, p1);
        products.put(p2Id, p2);
        products.put(p3Id, p3);

        articles.put(a1Id, a1);
        articles.put(a2Id, a2);
    }

    public Collection<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }

    public Collection<Article> getAllArticles() {
        return new ArrayList<>(articles.values());
    }


    public void addProduct(Product product) {
        products.put(product.getId(), product);
    }

    public void addArticle(Article article) {
        articles.put(article.getId(), article);
    }


    public Set<Searchable> getAllSearchable() {
        Set<Searchable> all = new HashSet<>();
        all.addAll(products.values());
        all.addAll(articles.values());
        return all;
    }
}
