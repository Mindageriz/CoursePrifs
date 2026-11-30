package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Review;
import com.example.courseprifs.model.User;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class Bolt implements Serializable {
    /** Reikšmė iki pertvarkymo (apskaičiuota "serialver"), kad seni database.txt failai liktų nuskaitomi. */
    @Serial
    private static final long serialVersionUID = 3506173850178367898L;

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

    // Paieška (GRASP Information Expert): Bolt turi sąrašus, todėl jis ir ieško juose.
    // Anksčiau tie patys ciklai buvo nukopijuoti MenuControl klasėje 19 kartų.

    public List<User> findUsersByLogin(String login) {
        return filter(allSystemUsers, u -> u.getLogin().equals(login));
    }

    public Optional<User> findUserByLogin(String login) {
        return findUsersByLogin(login).stream().findFirst();
    }

    public List<FoodOrder> findOrdersByName(String name) {
        return filter(allOrders, o -> o.getName().equals(name));
    }

    public Optional<FoodOrder> findOrderByName(String name) {
        return findOrdersByName(name).stream().findFirst();
    }

    public List<Cuisine> findCuisinesByName(String name) {
        return filter(allCuisines, c -> c.getName().equals(name));
    }

    public Optional<Cuisine> findCuisineByName(String name) {
        return findCuisinesByName(name).stream().findFirst();
    }

    public List<Review> findReviews(String commentOwnerLogin, String feedbackUserLogin) {
        return filter(allReviews, r -> r.getCommentOwner().getLogin().equals(commentOwnerLogin)
                && r.getFeedbackUser().getLogin().equals(feedbackUserLogin));
    }

    public Optional<Review> findReview(String commentOwnerLogin, String feedbackUserLogin) {
        return findReviews(commentOwnerLogin, feedbackUserLogin).stream().findFirst();
    }

    private static <T> List<T> filter(List<T> items, Predicate<T> condition) {
        return items.stream().filter(condition).toList();
    }
}
