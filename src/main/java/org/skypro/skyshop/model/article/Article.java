package org.skypro.skyshop.model.article;


import com.fasterxml.jackson.annotation.JsonIgnore;
import org.skypro.skyshop.model.search.Searchable;

import java.util.Objects;
import java.util.UUID;

public final class Article implements Searchable {
    private final UUID id;
    private final String name;
    private final String text;

    public Article(UUID id, String name, String text) {
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
        this.name = name;
        this.text = text;
    }

    @Override
    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return getName() + "\n" + getText();
    }

    @Override
    @JsonIgnore
    public String searchTerm() {
        return getName() + " " + getText();
    }

    @Override
    @JsonIgnore
    public String typeOfContent() {
        return "ARTICLE";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Article article)) return false;
        return Objects.equals(name, article.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
