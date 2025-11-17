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
        if (isForUpdate && userForUpdate != null) {
            preFillFieldsForUpdate();
        }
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

    @FXML
    public void preFillFieldsForUpdate() {
        if (userForUpdate != null && isForUpdate) {
            loginField.setText(userForUpdate.getLogin());
            passwordField.setText(userForUpdate.getPassword());
            nameField.setText(userForUpdate.getName());
            surnameField.setText(userForUpdate.getSurname());
            phoneField.setText(userForUpdate.getPhoneNumber());
            if (userForUpdate instanceof Driver driver) {
                addressField.setText(driver.getAddress());
                licenceField.setText(driver.getLicence());
                bDateField.setValue(driver.getBDate());
                vehicleType.setValue(driver.getVehicleType());
                driverRadio.setSelected(true);
                userRadio.setDisable(true);
                clientRadio.setDisable(true);
                restaurantRadio.setDisable(true);
            } else if (userForUpdate instanceof Restaurant restaurant) {
                addressField.setText(restaurant.getAddress());
                restaurantRadio.setSelected(true);
                userRadio.setDisable(true);
                clientRadio.setDisable(true);
                driverRadio.setDisable(true);
            } else if (userForUpdate instanceof BasicUser basicUser) {
                addressField.setText(basicUser.getAddress());
                clientRadio.setSelected(true);
                userRadio.setDisable(true);
                restaurantRadio.setDisable(true);
                driverRadio.setDisable(true);
            } else {
                userRadio.setSelected(true);
                clientRadio.setDisable(true);
                restaurantRadio.setDisable(true);
                driverRadio.setDisable(true);
            }
            disableFields();
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        clientRadio.setSelected(true);
        disableFields();
        vehicleType.getItems().addAll(VehicleType.values());
    }

    @FXML
    public void saveUser() {
        if(!isForUpdate) {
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
        } else if (userForUpdate != null) {
            userForUpdate.setLogin(loginField.getText());
            userForUpdate.setPassword(passwordField.getText());
            userForUpdate.setName(nameField.getText());
            userForUpdate.setSurname(surnameField.getText());
            userForUpdate.setPhoneNumber(phoneField.getText());

            if (userForUpdate instanceof Driver driver) {
                driver.setAddress(addressField.getText());
                driver.setLicence(licenceField.getText());
                driver.setBDate(bDateField.getValue());
                driver.setVehicleType(vehicleType.getValue());
                genericHibernate.update(driver);
            }
            if (userForUpdate instanceof Restaurant restaurant) {
                restaurant.setAddress(addressField.getText());
                genericHibernate.update(restaurant);
            }
            if (userForUpdate instanceof BasicUser basicUser) {
                basicUser.setAddress(addressField.getText());
                genericHibernate.update(basicUser);
            } else {
                genericHibernate.update(userForUpdate);
            }
        }
        Stage stage = (Stage) loginField.getScene().getWindow();
        stage.close();
    }

}
