package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.hibernateControl.GenericHibernate;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.Restaurant;
import jakarta.persistence.EntityManagerFactory;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.awt.event.ActionEvent;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class CuisineForm implements Initializable {
    @FXML
    public CheckBox spicyCheck;
    @FXML
    public CheckBox veganCheck;
    @FXML
    public TextField ingredientsField;
    @FXML
    public TextField priceField;
    @FXML
    public TextField nameField;

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private Restaurant restaurantForCuisine;
    private boolean isForUpdate;
    private Cuisine cuisineForUpdate;

    @Override
    public void initialize(URL location, ResourceBundle resources) {

    }

    public void setData(EntityManagerFactory entityManagerFactory, Restaurant restaurant, Cuisine cuisine, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.restaurantForCuisine = restaurant;
        this.isForUpdate = isForUpdate;
        this.cuisineForUpdate = cuisine;
        this.customHibernate = new CustomHibernate(this.entityManagerFactory);
        if (isForUpdate && cuisineForUpdate != null) {
            prefillFields();
        }
    }

    private void prefillFields() {
        nameField.setText(cuisineForUpdate.getName());
        ingredientsField.setText(String.join(", ", cuisineForUpdate.getIngredients()));
        priceField.setText(cuisineForUpdate.getPrice().toString());
        spicyCheck.setSelected(cuisineForUpdate.isSpicy());
        veganCheck.setSelected(cuisineForUpdate.isVegan());
    }

    @FXML
    public void saveCuisine () {
        String ingredients = ingredientsField.getText();
        List<String> ingredientList = Arrays.stream(ingredients.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
        if (!isForUpdate) {
            Cuisine newCuisine = new Cuisine(nameField.getText(), ingredientList, Double.parseDouble(priceField.getText()), spicyCheck.isSelected(), veganCheck.isSelected());
            if (restaurantForCuisine != null) {
                newCuisine.setRestaurant(restaurantForCuisine);
                if (restaurantForCuisine.getMenu() == null) {
                    restaurantForCuisine.setMenu(new java.util.ArrayList<>());
                }
                restaurantForCuisine.getMenu().add(newCuisine);

            }
            customHibernate.create(newCuisine);
        } else {
            cuisineForUpdate.setName(nameField.getText());
            cuisineForUpdate.setIngredients(ingredientList);
            cuisineForUpdate.setPrice(Double.valueOf(priceField.getText()));
            cuisineForUpdate.setSpicy(spicyCheck.isSelected());
            cuisineForUpdate.setVegan(veganCheck.isSelected());
            customHibernate.update(cuisineForUpdate);
        }
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }


}
