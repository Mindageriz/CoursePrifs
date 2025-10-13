package com.example.courseprifs.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class FoodOrder {
    private int id;
    private List<Cuisine> items;
    private double price;
    private List<Chat> chat;

    public FoodOrder(int id, List<Cuisine> items, double price, List<Chat> chat) {
        this.id = id;
        this.items = items;
        this.price = price;
        this.chat = chat;
    }
}
