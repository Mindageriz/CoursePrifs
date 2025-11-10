package com.example.courseprifs.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class Cuisine implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    protected String name;
    @Transient
    protected List<String> ingredients;
    protected Double price;
    protected boolean spicy = false;
    protected boolean vegan = false;
    @ManyToMany(mappedBy = "cuisineList", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<FoodOrder> orderList;

    public Cuisine(String name, List<String> ingredients, double price, boolean spicy, boolean vegan) {
        this.name = name;
        this.ingredients = ingredients;
        this.price = price;
        this.spicy = spicy;
        this.vegan = vegan;
    }

    @Override
    public String toString() {
        return "Cuisine{" +
                "name='" + name + '\'' +
                ", ingredients=" + ingredients +
                ", price=" + price +
                ", spicy=" + spicy +
                ", vegan=" + vegan +
                '}';
    }
}

