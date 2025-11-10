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
public class FoodOrder implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private Double price;
    @ManyToOne
    private BasicUser buyer;
    @ManyToMany
    private List<Cuisine> cuisineList;
    @OneToOne
    private Chat chat;
    @ManyToOne
    private Restaurant restaurant;

    public FoodOrder(String name, Restaurant restaurant, List<Cuisine> cuisineList, BasicUser buyer, Double price) {
        this.name = name;
        this.restaurant = restaurant;
        this.cuisineList = cuisineList;
        this.buyer = buyer;
        this.price = price;
    }

    @Override
    public String toString() {
        return "FoodOrder{" +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", buyer=" + buyer.getName() +
                ", restaurant=" + restaurant.getName() +
                ", cuisineList=" + cuisineList +
                ", chat=" + (chat != null ? "Chat[id=" + chat.getId() + "]" : "null") +
                '}';
    }



}
