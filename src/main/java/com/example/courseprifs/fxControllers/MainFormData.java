package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.Review;
import com.example.courseprifs.model.User;
import com.example.courseprifs.model.UserRole;

import java.util.List;
import java.util.function.Function;

public class MainFormData {
    private final CustomHibernate db;
    public MainFormData(CustomHibernate db) {
        this.db = db;
    }

    public record ReviewLists(List<Review> written, List<Review> aboutMe) {
    }

    public List<UserTableParameters> userRows() {
        return db.getAllRecords(User.class).stream().map(UserTableParameters::fromUser).toList();
    }

    public List<Cuisine> cuisinesFor(User user) {
        return switch (UserRole.of(user)) {
            case ADMIN -> db.getAllRecords(Cuisine.class);
            case RESTAURANT -> restaurantMenu(user.getId());
            default -> List.of();
        };
    }

    public List<FoodOrder> ordersFor(User user) {
        UserRole role = UserRole.of(user);
        if (role.isBuyer()) {
            return db.queryList("SELECT fo FROM FoodOrder fo WHERE fo.buyer.id = :uid", FoodOrder.class, "uid", user.getId());
        }
        if (role == UserRole.RESTAURANT) {
            return db.queryList("SELECT fo FROM FoodOrder fo WHERE fo.restaurant.id = :rid", FoodOrder.class, "rid", user.getId());
        }
        return List.of();
    }

    public List<FoodOrder> chatOrdersFor(User user) {
        if (!UserRole.of(user).isBasicUser()) {
            return List.of();
        }
        return db.getAllRecords(FoodOrder.class).stream()
                .filter(order -> hasId(order.getBuyer(), user.getId()))
                .toList();
    }

    public ReviewLists reviewsFor(User user) {
        if (!UserRole.of(user).isBasicUser()) {
            return new ReviewLists(List.of(), List.of());
        }
        List<Review> all = db.getAllRecords(Review.class);
        return new ReviewLists(
                byUser(all, Review::getFeedbackUser, user.getId()),
                byUser(all, Review::getCommentOwner, user.getId()));
    }

    private List<Cuisine> restaurantMenu(int restaurantId) {
        Restaurant managed = db.getEntityById(Restaurant.class, restaurantId);
        return managed == null || managed.getMenu() == null ? List.of() : managed.getMenu();
    }

    private static List<Review> byUser(List<Review> reviews, Function<Review, User> side, int userId) {
        return reviews.stream().filter(r -> hasId(side.apply(r), userId)).toList();
    }

    private static boolean hasId(User user, int id) {
        return user != null && user.getId() == id;
    }
}
