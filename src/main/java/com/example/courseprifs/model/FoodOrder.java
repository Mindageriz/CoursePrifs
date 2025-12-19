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
@Table(name = "foodorder")
public class FoodOrder implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private Double price;

    private String status;

    @ManyToOne
    private BasicUser buyer;

    @ManyToMany(
            fetch = FetchType.EAGER,
            cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE }
    )
    @JoinTable(
            name = "foodorder_cuisine",
            joinColumns = @JoinColumn(name = "food_order_id"),
            inverseJoinColumns = @JoinColumn(name = "cuisine_id")
    )
    private List<Cuisine> cuisineList;

    @OneToOne(mappedBy = "foodOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private ChatRoom chatRoom;

    @ManyToOne
    private Restaurant restaurant;

    @ManyToOne
    private Driver driver;

    public FoodOrder(String name, Restaurant restaurant, List<Cuisine> cuisineList, BasicUser buyer, Double price) {
        this.name = name;
        this.restaurant = restaurant;
        this.cuisineList = cuisineList;
        this.buyer = buyer;
        this.price = price;
    }

    @Override
    public String toString() {
        return name + " | " + price + " €" + " | " + status;
    }
}

