package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Review;
import com.example.courseprifs.model.User;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Bolt implements Serializable {
    private List<User> allSystemUsers;
    private List<FoodOrder> allOrders;
    private List<Cuisine> allCuisines;
    private List<Review> allReviews;

    public Bolt() {
        this.allSystemUsers = new ArrayList<>();
        this.allOrders = new ArrayList<>();
        this.allCuisines = new ArrayList<>();
        this.allReviews = new ArrayList<>();
    }

    public List<User> getAllSystemUsers() {
        return allSystemUsers;
    }

    public void setAllSystemUsers(List<User> allSystemUsers) {
        this.allSystemUsers = allSystemUsers;
    }

    public List<FoodOrder> getAllOrders() {
        return allOrders;
    }

    public void setAllOrders(List<FoodOrder> allOrders) {
        this.allOrders = allOrders;
    }

    public List<Cuisine> getAllCuisines() {
        return allCuisines;
    }

    public void setAllCuisines(List<Cuisine> allCuisines) {
        this.allCuisines = allCuisines;
    }

    public List<Review> getAllReviews() {
        return allReviews;
    }

    public void setAllReviews(List<Review> allReviews) {
        this.allReviews = allReviews;
    }
}
