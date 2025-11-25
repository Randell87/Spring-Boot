package org.skypro.skyshop.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.skypro.skyshop.model.search.SearchResult;
import org.skypro.skyshop.model.search.Searchable;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class SearchServiceTest {

    private SearchService searchService;
    private StorageService storageServiceMock;

    @BeforeEach
    void setUp() {
        storageServiceMock = mock(StorageService.class);
        searchService = new SearchService(storageServiceMock);
    }

    // Сценарий 1: Поиск при пустом хранилище
    @Test
    void search_shouldReturnEmptyList_whenStorageIsEmpty() {
        // Arrange
        when(storageServiceMock.getAllSearchable()).thenReturn(Set.of());

        // Act
        List<SearchResult> results = searchService.search("хлеб");

        // Assert
        assertThat(results).isEmpty();
    }

    // Сценарий 2: Объекты есть, но подходящих нет
    @Test
    void search_shouldReturnEmptyList_whenNoMatchingItems() {
        // Arrange
        Searchable item1 = mock(Searchable.class);
        Searchable item2 = mock(Searchable.class);

        when(item1.searchTerm()).thenReturn("Молоко");
        when(item2.searchTerm()).thenReturn("Батончик");

        when(storageServiceMock.getAllSearchable()).thenReturn(Set.of(item1, item2));

        // Act
        List<SearchResult> results = searchService.search("хлеб");

        // Assert
        assertThat(results).isEmpty();
    }

    // Сценарий 3: Есть подходящий объект
    @Test
    void search_shouldReturnMatchingItems_whenFound() {
        // Arrange
        Searchable bread = mock(Searchable.class);
        Searchable milk = mock(Searchable.class);

        UUID breadId = UUID.randomUUID();
        when(bread.getId()).thenReturn(breadId);
        when(bread.getName()).thenReturn("Хлеб");
        when(bread.typeOfContent()).thenReturn("PRODUCT");
        when(bread.searchTerm()).thenReturn("Хлеб");

        when(milk.searchTerm()).thenReturn("Молоко");

        when(storageServiceMock.getAllSearchable()).thenReturn(Set.of(bread, milk));

        // Act
        List<SearchResult> results = searchService.search("хлеб");

        // Assert
        assertThat(results).hasSize(1);
        SearchResult result = results.get(0);
        assertThat(result.getId()).isEqualTo(breadId.toString());
        assertThat(result.getName()).isEqualTo("Хлеб");
        assertThat(result.getContentType()).isEqualTo("PRODUCT");
    }

    // Сценарий 4: Поиск по части названия (регистронезависимый)
    @Test
    void search_shouldBeCaseInsensitive_andMatchSubstring() {
        // Arrange
        Searchable item = mock(Searchable.class);
        UUID id = UUID.randomUUID();
        when(item.getId()).thenReturn(id);
        when(item.getName()).thenReturn("СуперХлеб");
        when(item.typeOfContent()).thenReturn("PRODUCT");
        when(item.searchTerm()).thenReturn("СуперХлеб");

        when(storageServiceMock.getAllSearchable()).thenReturn(Set.of(item));

        // Act
        List<SearchResult> results = searchService.search("хлеб");

        // Assert
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("СуперХлеб");
    }

    // Сценарий 5: Пустой или null запрос → пустой результат
    @Test
    void search_shouldReturnEmptyList_whenQueryIsNull() {
        List<SearchResult> results = searchService.search(null);
        assertThat(results).isEmpty();
    }

    @Test
    void search_shouldReturnEmptyList_whenQueryIsBlank() {
        List<SearchResult> results = searchService.search("   ");
        assertThat(results).isEmpty();
    }
}
