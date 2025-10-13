package com.example.courseprifs.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Cuisine {
    private int id;
    private Ingredients ingredients;
    private Allergens allergens;
    private PortionSize portionSize;
    private double price;

    public Cuisine(int id, Ingredients ingredients, Allergens allergens, PortionSize portionSize, double price) {
        this.id = id;
        this.ingredients = ingredients;
        this.allergens = allergens;
        this.portionSize = portionSize;
        this.price = price;
    }
}
