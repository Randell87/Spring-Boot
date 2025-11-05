package org.skypro.skyshop.model.search;


import java.util.UUID;

public interface Searchable {

    UUID getId();

    public String searchTerm();

    public String typeOfContent();

    public String getName();

    default String getStringRepresentation(){
        return getName() + " - " + typeOfContent();
    }
}
