package com.example.courseprifs.fxControllers;

import com.example.courseprifs.model.*;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import com.example.courseprifs.hibernateControl.GenericHibernate;
import jakarta.persistence.EntityManagerFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class UserForm implements Initializable {
    @FXML
    public ToggleGroup userType;
    @FXML
    public RadioButton userRadio;
    @FXML
    public RadioButton restaurantRadio;
    @FXML
    public RadioButton clientRadio;
    @FXML
    public RadioButton driverRadio;
    @FXML
    public TextField loginField;
    @FXML
    public TextField nameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public TextField surnameField;
    @FXML
    public DatePicker bDateField;
    @FXML
    public TextField phoneField;
    @FXML
    public TextField addressField;
    @FXML
    public TextField licenceField;
    @FXML
    public ComboBox<VehicleType> vehicleType;


    private EntityManagerFactory entityManagerFactory;
    private GenericHibernate genericHibernate;
    private User userForUpdate;
    private boolean isForUpdate;

    public void setData(EntityManagerFactory entityManagerFactory, User user, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.genericHibernate = new GenericHibernate(entityManagerFactory);
        this.userForUpdate = user;
        this.isForUpdate = isForUpdate;
    }

    @FXML
    public void disableFields() {
        bDateField.setDisable(false);
        bDateField.setVisible(true);
        phoneField.setDisable(false);
        phoneField.setVisible(true);
        addressField.setDisable(false);
        addressField.setVisible(true);
        licenceField.setDisable(false);
        licenceField.setVisible(true);
        vehicleType.setDisable(false);
        vehicleType.setVisible(true);
        if (userRadio.isSelected()) {
            bDateField.setDisable(true);
            bDateField.setVisible(false);
            addressField.setDisable(true);
            addressField.setVisible(false);
            licenceField.setDisable(true);
            licenceField.setVisible(false);
            vehicleType.setDisable(true);
            vehicleType.setVisible(false);
        } else if (restaurantRadio.isSelected() || clientRadio.isSelected()) {
            bDateField.setDisable(true);
            bDateField.setVisible(false);
            licenceField.setDisable(true);
            licenceField.setVisible(false);
            vehicleType.setDisable(true);
            vehicleType.setVisible(false);
        }
        // Driver nieko neslepia
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        clientRadio.setSelected(true);
        disableFields();
        vehicleType.getItems().addAll(VehicleType.values());
    }

    @FXML
    public void createNewUser() {
        if (userRadio.isSelected()) {
            User user = new User(
                    loginField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText()
            );
            genericHibernate.create(user);
        }
        if (restaurantRadio.isSelected()) {
            Restaurant restaurant = new Restaurant(
                    loginField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText()
            );
            genericHibernate.create(restaurant);
        }
        if (driverRadio.isSelected()) {
            Driver driver = new Driver(
                    loginField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    licenceField.getText(),
                    bDateField.getValue(),
                    vehicleType.getValue()
            );
            genericHibernate.create(driver);
        }
        if (clientRadio.isSelected()) {
            BasicUser basicUser = new BasicUser(
                    loginField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText()
            );
            genericHibernate.create(basicUser);
        }
        Stage stage = (Stage) loginField.getScene().getWindow();
        stage.close();
    }


}
