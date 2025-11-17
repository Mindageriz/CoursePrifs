package com.example.courseprifs.fxControllers;


import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.beans.InvalidationListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class OrderForm implements Initializable {

    @FXML
    private ComboBox<Restaurant> restaurantCombo;
    @FXML
    private ListView<Cuisine> cuisineList;
    @FXML
    private TextField orderNameField;
    @FXML
    private TextField priceField;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private BasicUser buyer;
    private boolean isForUpdate;
    private FoodOrder orderForUpdate;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        cuisineList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        restaurantCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            loadMenuForRestaurant(newVal);
            updateOrderNameAndPrice();
        });
        cuisineList.getSelectionModel().getSelectedItems().addListener((ListChangeListener<Cuisine>) change -> updateOrderNameAndPrice());
    }

    public void setData (EntityManagerFactory entityManagerFactory, BasicUser buyer, FoodOrder order, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        this.isForUpdate = isForUpdate;
        this.orderForUpdate = order;
        if (isForUpdate && order != null) {
            FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, order.getId());
            this.orderForUpdate = managedOrder;
            this.buyer = (BasicUser) managedOrder.getBuyer();
        } else {
            this.orderForUpdate = null;
            this.buyer = customHibernate.getEntityById(BasicUser.class, buyer.getId());
        }
        List<Restaurant> restaurants = customHibernate.getAllRecords(Restaurant.class);
        ObservableList<Restaurant> restaurantsList = FXCollections.observableArrayList(restaurants);
        restaurantCombo.setItems(restaurantsList);
        if (isForUpdate && orderForUpdate != null) {
            prefillFields();
        } else {
            updateOrderNameAndPrice();
        }
    }

    private void prefillFields () {
        Restaurant restaurant = orderForUpdate.getRestaurant();
        if (restaurant != null) {
            for (Restaurant r : restaurantCombo.getItems()) {
                if (r.getId() == restaurant.getId()) {
                    restaurantCombo.getSelectionModel().select(r);
                    break;
                }
            }
        }
        List<Cuisine> selectedCuisines = orderForUpdate.getCuisineList();
        if (selectedCuisines != null && !selectedCuisines.isEmpty()) {
            cuisineList.getSelectionModel().clearSelection();
            for (Cuisine c : selectedCuisines) {
                for (Cuisine item : cuisineList.getItems()) {
                    if (item.getId() == c.getId()) {
                        cuisineList.getSelectionModel().select(item);
                        break;
                    }
                }
            }
        }
        orderNameField.setText(orderForUpdate.getName());
        priceField.setText(orderForUpdate.getPrice() != null ? String.valueOf(orderForUpdate.getPrice()) : "");
    }

    private void loadMenuForRestaurant (Restaurant restaurant) {
        if (restaurant == null) {
            cuisineList.setItems(FXCollections.observableArrayList());
            return;
        }
        Restaurant managed = customHibernate.getEntityById(Restaurant.class, restaurant.getId());
        List<Cuisine> menu = (managed.getMenu() != null) ? managed.getMenu() : List.of();
        cuisineList.setItems(FXCollections.observableArrayList(menu));
    }

    private void updateOrderNameAndPrice () {
        Restaurant restaurant = restaurantCombo.getSelectionModel().getSelectedItem();
        List<Cuisine> selected = new ArrayList<>(cuisineList.getSelectionModel().getSelectedItems());
        if (buyer != null && restaurant != null) {
            orderNameField.setText(buyer.getName() + " - " + restaurant.getName());
        } else {
            orderNameField.setText("");
        }
        double total = selected.stream()
                .mapToDouble(c -> c.getPrice() != null ? c.getPrice() : 0.0)
                .sum();
        priceField.setText(String.valueOf(total));
    }

    @FXML
    public void saveOrder () {
        Restaurant restaurant = restaurantCombo.getSelectionModel().getSelectedItem();
        List<Cuisine> selected = new ArrayList<>(cuisineList.getSelectionModel().getSelectedItems());
        double total = selected.stream().mapToDouble(c -> c.getPrice() != null ? c.getPrice() : 0.0).sum();
        String orderName = buyer.getName() + " - " + restaurant.getName();
        if (!isForUpdate || orderForUpdate == null) {
            FoodOrder order = new FoodOrder(orderName, restaurant, selected, buyer, total);
            customHibernate.create(order);
        } else {
            orderForUpdate.setName(orderName);
            orderForUpdate.setRestaurant(restaurant);
            orderForUpdate.setCuisineList(selected);
            orderForUpdate.setPrice(total);
            customHibernate.update(orderForUpdate);
        }
        Stage stage = (Stage) restaurantCombo.getScene().getWindow();
        stage.close();
    }



}
