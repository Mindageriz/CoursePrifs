package com.example.courseprifs.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "cuisine")
public class Cuisine implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    protected String name;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cuisine_ingredients", joinColumns = @JoinColumn(name = "cuisine_id"))
    @Column(name = "ingredient")
    protected List<String> ingredients;

    protected Double price;

    protected boolean spicy = false;
    protected boolean vegan = false;

    @ManyToOne
    private Restaurant restaurant;

    public Cuisine(String name, List<String> ingredients, double price, boolean spicy, boolean vegan) {
        this.name = name;
        this.ingredients = ingredients;
        this.price = price;
        this.spicy = spicy;
        this.vegan = vegan;
    }

    @Override
    public String toString() {
        return name + " | " + price + " | spicy: " + spicy + " | vegan: " + vegan + " | " + ingredients;
    }
}



