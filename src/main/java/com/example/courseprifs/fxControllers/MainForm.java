package com.example.courseprifs.fxControllers;

import com.example.courseprifs.HelloApplication;
import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class MainForm implements Initializable {
    @FXML
    public Tab userTab;
    @FXML
    public Tab managementTab;
    @FXML
    public Tab foodTab;
    @FXML
    public ListView<User> userListField;
    @FXML
    public TabPane tabsPane;
    @FXML
    public TableView<UserTableParameters> userTable;
    @FXML
    public TableColumn<UserTableParameters, Integer> idCol;
    @FXML
    public TableColumn<UserTableParameters, String> userTypeCol;
    @FXML
    public TableColumn<UserTableParameters, String> loginCol;
    @FXML
    public TableColumn<UserTableParameters, String> passCol;
    @FXML
    public TableColumn<UserTableParameters, String> nameCol;
    @FXML
    public TableColumn<UserTableParameters, String> surnameCol;
    @FXML
    public TableColumn<UserTableParameters, String> phoneNumCol;
    @FXML
    public TableColumn<UserTableParameters, String> addrCol;
    @FXML
    public TableColumn<UserTableParameters, String> licenceCol;
    @FXML
    public TableColumn<UserTableParameters, String> bDateCol;
    @FXML
    public TableColumn<UserTableParameters, String> vehicleTypeCol;

    public ListView ordersList;
    public TextField titleField;
    public ComboBox<BasicUser> clientList;

    private ObservableList<UserTableParameters> data = FXCollections.observableArrayList();

    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private User currentUser;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userTable.setEditable(true);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        userTypeCol.setCellValueFactory(new PropertyValueFactory<>("userType"));
        loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));

        passCol.setCellValueFactory(new PropertyValueFactory<>("password"));
        passCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setPassword(event.getNewValue());
            User user = customHibernate.getEntityById(User.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setPassword(event.getNewValue());
            customHibernate.update(user);
        });

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setName(event.getNewValue());
            User user = customHibernate.getEntityById(User.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setName(event.getNewValue());
            customHibernate.update(user);
        });

        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        surnameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        surnameCol.setOnEditCommit(event -> {
           event.getTableView().getItems().get(event.getTablePosition().getRow()).setSurname(event.getNewValue());
           User user = customHibernate.getEntityById(User.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
           user.setSurname(event.getNewValue());
           customHibernate.update(user);
        });

        addrCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addrCol.setCellFactory(TextFieldTableCell.forTableColumn());
        addrCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setAddress(event.getNewValue());
            BasicUser basicUser = customHibernate.getEntityById(BasicUser.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            basicUser.setAddress(event.getNewValue());
            customHibernate.update(basicUser);
        });

        phoneNumCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneNumCol.setCellFactory(TextFieldTableCell.forTableColumn());
        phoneNumCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setPhoneNum(event.getNewValue());
            User user = customHibernate.getEntityById(User.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setPhoneNumber(event.getNewValue());
            customHibernate.update(user);
        });

        licenceCol.setCellValueFactory(new PropertyValueFactory<>("licence"));
        licenceCol.setCellFactory(TextFieldTableCell.forTableColumn());
        licenceCol.setOnEditCommit(event -> {
           event.getTableView().getItems().get(event.getTablePosition().getRow()).setLicence(event.getNewValue());
           Driver driver = customHibernate.getEntityById(Driver.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
           driver.setLicence(event.getNewValue());
           customHibernate.update(driver);
        });

        bDateCol.setCellValueFactory(new PropertyValueFactory<>("bDate"));
        bDateCol.setCellFactory(TextFieldTableCell.forTableColumn());
        bDateCol.setOnEditCommit(event -> {
           event.getTableView().getItems().get(event.getTablePosition().getRow()).setbDate(event.getNewValue());
           Driver driver = customHibernate.getEntityById(Driver.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
           driver.setBDate(LocalDate.parse(event.getNewValue()));
           customHibernate.update(driver);
        });

        vehicleTypeCol.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        vehicleTypeCol.setCellFactory(TextFieldTableCell.forTableColumn());
        vehicleTypeCol.setOnEditCommit(event -> {
           event.getTableView().getItems().get(event.getTablePosition().getRow()).setVehicleType(event.getNewValue());
           Driver driver = customHibernate.getEntityById(Driver.class, event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
           driver.setVehicleType(VehicleType.valueOf(event.getNewValue()));
           customHibernate.update(driver);
        });

    }

    public void setData(EntityManagerFactory entityManagerFactory, User user) {
        this.entityManagerFactory = entityManagerFactory;
        this.currentUser = user;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        setUserFormVisibility();
        reloadTableData();
    }

    private void setUserFormVisibility() {
        if (currentUser instanceof Restaurant) {
            userTab.setDisable(true);
        } else if (currentUser instanceof Driver) {
            userTab.setDisable(true);
        } else if (currentUser instanceof BasicUser) {
            userTab.setDisable(true);
        } else if (currentUser instanceof User) {
            //superclassas useris adminas, mato viska ir daugiau?
        }
    }

    public void reloadTableData() {
        if (customHibernate != null) { System.out.println("DEBUG: customHibernate == null IN reloadTableData()"); }
        if (userTab.isSelected()) {
            data.clear();
            List<User> users = customHibernate.getAllRecords(User.class);
            for (User u : users) {
                UserTableParameters userTableParameters = new UserTableParameters();
                userTableParameters.setId(u.getId());
                userTableParameters.setUserType(u.getClass().getSimpleName());
                userTableParameters.setLogin(u.getLogin());
                userTableParameters.setPassword(u.getPassword());
                userTableParameters.setName(u.getName());
                userTableParameters.setSurname(u.getSurname());
                userTableParameters.setPhoneNum(u.getPhoneNumber());
                if (u instanceof  Driver) {
                    userTableParameters.setLicence(((Driver) u).getLicence());
                    userTableParameters.setbDate(String.valueOf(((Driver) u).getBDate()));
                    userTableParameters.setVehicleType(String.valueOf(((Driver) u).getVehicleType()));
                }
                if (u instanceof BasicUser) {
                    userTableParameters.setAddress(((BasicUser) u).getAddress());
                }
                data.add(userTableParameters);
            }
            userTable.setItems(data);
        }
        if
    }
}
