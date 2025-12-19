package com.example.courseprifs.fxControllers;

import com.example.courseprifs.HelloApplication;
import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class MainForm implements Initializable {

    @FXML public TabPane tabsPane;
    @FXML public Tab userTab;
    @FXML public TableView<UserTableParameters> userTable;
    @FXML public TableColumn<UserTableParameters, Integer> idCol;
    @FXML public TableColumn<UserTableParameters, String> userTypeCol;
    @FXML public TableColumn<UserTableParameters, String> loginCol;
    @FXML public TableColumn<UserTableParameters, String> passCol;
    @FXML public TableColumn<UserTableParameters, String> nameCol;
    @FXML public TableColumn<UserTableParameters, String> surnameCol;
    @FXML public TableColumn<UserTableParameters, String> phoneNumCol;
    @FXML public TableColumn<UserTableParameters, String> addrCol;
    @FXML public TableColumn<UserTableParameters, String> licenceCol;
    @FXML public TableColumn<UserTableParameters, String> bDateCol;
    @FXML public TableColumn<UserTableParameters, String> vehicleTypeCol;
    @FXML public TableColumn<UserTableParameters, Void> actionCol;

    @FXML public Tab cuisineTab;
    @FXML public ListView<Cuisine> cuisineList;

    @FXML public Tab ordersTab;
    @FXML public ListView<FoodOrder> ordersList;

    @FXML public Tab chatTab;
    @FXML public ComboBox<FoodOrder> chatOrderCombo;
    @FXML public ListView<ChatRoom> chatList;

    @FXML public Tab reviewTab;
    @FXML public ListView<Review> reviewsWrittenList;
    @FXML public ListView<Review> reviewsAboutMeList;

    private final ObservableList<Review> myReviews = FXCollections.observableArrayList();
    private final ObservableList<Review> reviewsAboutMe = FXCollections.observableArrayList();

    private final ObservableList<UserTableParameters> data = FXCollections.observableArrayList();
    private final ObservableList<Cuisine> cuisineData = FXCollections.observableArrayList();
    private final ObservableList<FoodOrder> ordersData = FXCollections.observableArrayList();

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
            User user = customHibernate.getEntityById(User.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setPassword(event.getNewValue());
            customHibernate.update(user);
        });

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setName(event.getNewValue());
            User user = customHibernate.getEntityById(User.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setName(event.getNewValue());
            customHibernate.update(user);
        });

        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        surnameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        surnameCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setSurname(event.getNewValue());
            User user = customHibernate.getEntityById(User.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setSurname(event.getNewValue());
            customHibernate.update(user);
        });

        addrCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addrCol.setCellFactory(TextFieldTableCell.forTableColumn());
        addrCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setAddress(event.getNewValue());
            BasicUser basicUser = customHibernate.getEntityById(BasicUser.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            basicUser.setAddress(event.getNewValue());
            customHibernate.update(basicUser);
        });

        phoneNumCol.setCellValueFactory(new PropertyValueFactory<>("phoneNum"));
        phoneNumCol.setCellFactory(TextFieldTableCell.forTableColumn());
        phoneNumCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setPhoneNum(event.getNewValue());
            User user = customHibernate.getEntityById(User.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            user.setPhoneNumber(event.getNewValue());
            customHibernate.update(user);
        });

        licenceCol.setCellValueFactory(new PropertyValueFactory<>("licence"));
        licenceCol.setCellFactory(TextFieldTableCell.forTableColumn());
        licenceCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setLicence(event.getNewValue());
            Driver driver = customHibernate.getEntityById(Driver.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            driver.setLicence(event.getNewValue());
            customHibernate.update(driver);
        });

        bDateCol.setCellValueFactory(new PropertyValueFactory<>("bDate"));
        bDateCol.setCellFactory(TextFieldTableCell.forTableColumn());
        bDateCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setbDate(event.getNewValue());
            Driver driver = customHibernate.getEntityById(Driver.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            driver.setBDate(LocalDate.parse(event.getNewValue()));
            customHibernate.update(driver);
        });

        vehicleTypeCol.setCellValueFactory(new PropertyValueFactory<>("vehicleType"));
        vehicleTypeCol.setCellFactory(TextFieldTableCell.forTableColumn());
        vehicleTypeCol.setOnEditCommit(event -> {
            event.getTableView().getItems().get(event.getTablePosition().getRow()).setVehicleType(event.getNewValue());
            Driver driver = customHibernate.getEntityById(Driver.class,
                    event.getTableView().getItems().get(event.getTablePosition().getRow()).getId());
            driver.setVehicleType(VehicleType.valueOf(event.getNewValue()));
            customHibernate.update(driver);
        });

        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button updateBtn = new Button("Update");
            private final Button deleteBtn = new Button("Delete");
            private final HBox box = new HBox(5, updateBtn, deleteBtn);
            {
                updateBtn.setOnAction(event -> {
                    UserTableParameters row = getTableView().getItems().get(getIndex());
                    try { openUpdateUserForm(row); } catch (IOException e) { e.printStackTrace(); }
                });
                deleteBtn.setOnAction(event -> {
                    UserTableParameters row = getTableView().getItems().get(getIndex());
                    deleteUser(row);
                });
            }
            public void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        if (chatOrderCombo != null) {
            chatOrderCombo.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldVal, newVal) -> loadChatsForOrder(newVal)
            );
        }

        if (tabsPane != null) {
            tabsPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> reloadTableData());
        }
    }

    public void setData(EntityManagerFactory entityManagerFactory, User user) {
        this.entityManagerFactory = entityManagerFactory;
        this.currentUser = user;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        reloadTableData();
    }

    public void reloadTableData() {
        if (customHibernate == null) {
            System.out.println("DEBUG: reloadTableData skip; customHibernate/userTable null");
            return;
        }

        if (userTab.isSelected()) {
            data.clear();
            List<User> users = customHibernate.getAllRecords(User.class);
            for (User u : users) {
                UserTableParameters p = new UserTableParameters();
                p.setId(u.getId());
                p.setUserType(u.getClass().getSimpleName());
                p.setLogin(u.getLogin());
                p.setPassword(u.getPassword());
                p.setName(u.getName());
                p.setSurname(u.getSurname());
                p.setPhoneNum(u.getPhoneNumber());

                if (u instanceof Driver) {
                    p.setLicence(((Driver) u).getLicence());
                    p.setbDate(String.valueOf(((Driver) u).getBDate()));
                    p.setVehicleType(String.valueOf(((Driver) u).getVehicleType()));
                }
                if (u instanceof BasicUser) {
                    p.setAddress(((BasicUser) u).getAddress());
                }
                data.add(p);
            }
            userTable.setItems(data);

        } else if (cuisineTab.isSelected()) {
            cuisineData.clear();

            if (currentUser instanceof User
                    && !(currentUser instanceof Restaurant)
                    && !(currentUser instanceof Driver)
                    && !(currentUser instanceof BasicUser)) {
                cuisineData.addAll(customHibernate.getAllRecords(Cuisine.class));
            } else if (currentUser instanceof Restaurant r) {
                Restaurant managed = customHibernate.getEntityById(Restaurant.class, r.getId());
                if (managed != null && managed.getMenu() != null) {
                    cuisineData.addAll(managed.getMenu());
                }
            }
            cuisineList.setItems(cuisineData);

        } else if (ordersTab.isSelected()) {
            ordersData.clear();

            if (currentUser instanceof BasicUser bu && !(currentUser instanceof Restaurant)) {

                List<FoodOrder> mine = customHibernate.queryList(
                        "SELECT fo FROM FoodOrder fo WHERE fo.buyer.id = :uid",
                        FoodOrder.class,
                        "uid", bu.getId()
                );
                ordersData.addAll(mine);
            } else if (currentUser instanceof Restaurant r) {

                List<FoodOrder> mine = customHibernate.queryList(
                        "SELECT fo FROM FoodOrder fo WHERE fo.restaurant.id = :rid",
                        FoodOrder.class,
                        "rid", r.getId()
                );
                ordersData.addAll(mine);
            } else {

            }

            ordersList.setItems(ordersData);

        }else if (chatTab.isSelected()) {
            ObservableList<FoodOrder> chatOrdersData = FXCollections.observableArrayList();
            List<FoodOrder> allOrders = customHibernate.getAllRecords(FoodOrder.class);

            if (currentUser instanceof BasicUser bu) {
                BasicUser managedBuyer = customHibernate.getEntityById(BasicUser.class, bu.getId());
                for (FoodOrder fo : allOrders) {
                    if (fo.getBuyer() != null && fo.getBuyer().getId() == managedBuyer.getId()) {
                        chatOrdersData.add(fo);
                    }
                }
            }

            chatOrderCombo.setItems(chatOrdersData);
            chatOrderCombo.getSelectionModel().clearSelection();
            chatList.getItems().clear();

        } else if (reviewTab.isSelected()) {
            myReviews.clear();
            reviewsAboutMe.clear();

            if (currentUser instanceof BasicUser bu) {
                BasicUser managed = customHibernate.getEntityById(BasicUser.class, bu.getId());
                List<Review> all = customHibernate.getAllRecords(Review.class);
                for (Review r : all) {
                    if (r.getFeedbackUser() != null && r.getFeedbackUser().getId() == managed.getId()) {
                        myReviews.add(r);
                    }
                    if (r.getCommentOwner() != null && r.getCommentOwner().getId() == managed.getId()) {
                        reviewsAboutMe.add(r);
                    }
                }
            }

            reviewsWrittenList.setItems(myReviews);
            reviewsAboutMeList.setItems(reviewsAboutMe);
        }
    }


    @FXML
    public void openCreateUserForm(ActionEvent ActionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-form.fxml"));
        Parent parent = fxmlLoader.load();
        UserForm controller = fxmlLoader.getController();
        controller.setData(entityManagerFactory, null, false);
        Stage dialog = new Stage();
        dialog.setTitle("Create new user");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
        reloadTableData();
    }

    @FXML
    public void openUpdateUserForm(UserTableParameters row) throws IOException {
        User user = customHibernate.getEntityById(User.class, row.getId());
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-form.fxml"));
        Parent parent = fxmlLoader.load();
        UserForm controller = fxmlLoader.getController();
        controller.setData(entityManagerFactory, user, true);
        Stage dialog = new Stage();
        dialog.setTitle("Update user");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
        reloadTableData();
    }

    private void deleteUser(UserTableParameters row) {
        try {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "DELETE USER: " + row.getLogin() + "?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait();
            if (confirm.getResult() == ButtonType.YES) {
                customHibernate.delete(User.class, row.getId());
                data.remove(row);
                userTable.refresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error in deleteUser", e);
        }
    }


    @FXML
    private void newCuisine() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("cuisine-form.fxml"));
        Parent parent = loader.load();
        CuisineForm controller = loader.getController();

        Restaurant restaurantForCuisine = null;
        if (currentUser instanceof Restaurant r) {
            restaurantForCuisine = customHibernate.getEntityById(Restaurant.class, r.getId());
        }

        controller.setData(entityManagerFactory, restaurantForCuisine, null, false);

        Stage dialog = new Stage();
        dialog.setTitle("New cuisine");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
        reloadTableData();
    }

    @FXML
    private void editCuisine() throws IOException {
        Cuisine selected = cuisineList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No cuisine selected", "Please select cuisine to update");
            return;
        }

        Cuisine managedCuisine = customHibernate.getEntityById(Cuisine.class, selected.getId());

        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("cuisine-form.fxml"));
        Parent parent = loader.load();
        CuisineForm controller = loader.getController();

        Restaurant restaurantForCuisine = null;
        if (currentUser instanceof Restaurant r) {
            restaurantForCuisine = customHibernate.getEntityById(Restaurant.class, r.getId());
        }

        controller.setData(entityManagerFactory, restaurantForCuisine, managedCuisine, true);

        Stage dialog = new Stage();
        dialog.setTitle("Edit cuisine");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
        reloadTableData();
    }

    @FXML
    private void deleteCuisine() throws IOException {
        Cuisine selected = cuisineList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No cuisine selected", "Please select cuisine to delete");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "DELETE CUISINE: " + selected.getName() + " ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() != ButtonType.YES) return;

        Cuisine managed = customHibernate.getEntityById(Cuisine.class, selected.getId());
        if (managed != null) {
            Restaurant parent = managed.getRestaurant();
            if (parent != null && parent.getMenu() != null) {
                parent.getMenu().remove(managed);
                managed.setRestaurant(null);
                customHibernate.update(parent);
            }
            customHibernate.delete(Cuisine.class, managed.getId());
        }

        cuisineList.getItems().remove(selected);
        reloadTableData();
    }



    @FXML
    private void newOrder() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("order-form.fxml"));
        Parent parent = loader.load();
        OrderForm controller = loader.getController();
        controller.setData(entityManagerFactory, (BasicUser) currentUser, null, false);

        Stage dialog = new Stage();
        dialog.setTitle("New order");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();

        tabsPane.getSelectionModel().select(ordersTab);
        reloadTableData();
    }

    @FXML
    private void editOrder() throws IOException {
        FoodOrder selected = ordersList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order to update");
            return;
        }

        FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, selected.getId());

        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("order-form.fxml"));
        Parent parent = loader.load();
        OrderForm controller = loader.getController();
        controller.setData(entityManagerFactory, (BasicUser) currentUser, managed, true);

        Stage dialog = new Stage();
        dialog.setTitle("Edit order");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();

        reloadTableData();
    }

    @FXML
    private void deleteOrder() throws IOException {
        FoodOrder selected = ordersList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order to delete");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "DELETE ORDER: " + selected.getName() + " ?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            customHibernate.deleteFoodOrder(selected.getId());
            reloadTableData();
        }
    }


    private void loadChatsForOrder(FoodOrder order) {
        chatList.getItems().clear();
        if (order == null || customHibernate == null) return;

        FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, order.getId());
        if (managed == null) return;

        ChatRoom room = managed.getChatRoom();
        if (room != null) {
            chatList.getItems().add(room);
        }
    }




    @FXML
    private void newReview() throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("review-form.fxml"));
        Parent parent = loader.load();
        ReviewForm controller = loader.getController();
        controller.setData(entityManagerFactory, (BasicUser) currentUser, null, false);

        Stage dialog = new Stage();
        dialog.setTitle("New Review");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();

        reloadTableData();
    }

    @FXML
    private void editReview() throws IOException {
        Review selected = reviewsWrittenList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No review selected", "Select your review to edit.");
            return;
        }

        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("review-form.fxml"));
        Parent parent = loader.load();
        ReviewForm controller = loader.getController();
        controller.setData(entityManagerFactory, (BasicUser) currentUser, selected, true);

        Stage dialog = new Stage();
        dialog.setTitle("Edit Review");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();

        reloadTableData();
    }

    @FXML
    private void deleteReview() {
        Review selected = reviewsWrittenList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No review selected", "Select your review to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "DELETE REVIEW?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        if (confirm.getResult() == ButtonType.YES) {
            customHibernate.delete(Review.class, selected.getId());
            reloadTableData();
        }
    }

    @FXML
    private void acceptSelectedOrder() {
        FoodOrder selected = ordersList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order to accept");
            return;
        }

        if (!(currentUser instanceof Restaurant)) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "Not allowed", "Only restaurant can accept orders");
            return;
        }

        try {
            FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, selected.getId());
            if (managed == null) return;

            if (managed.getRestaurant() == null || managed.getRestaurant().getId() != currentUser.getId()) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "Not allowed", "You can accept only your restaurant orders.");
                return;
            }

            managed.setStatus("ACCEPTED");
            customHibernate.update(managed);

            reloadTableData();
            ordersList.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error during ACCEPT", e);
        }
    }


    @FXML
    private void newChat() {
        try {
            FoodOrder selectedOrder = chatOrderCombo.getSelectionModel().getSelectedItem();
            if (selectedOrder == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order to open chat");
                return;
            }

            FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, selectedOrder.getId());
            if (managedOrder == null) return;

            ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(managedOrder.getId());
            if (room != null) managedOrder.setChatRoom(room);

            openChatDialog(managedOrder);

            loadChatsForOrder(managedOrder);

        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error opening chat", e);
        }
    }

    @FXML
    private void editChat() {
        try {
            FoodOrder selectedOrder = chatOrderCombo.getSelectionModel().getSelectedItem();
            if (selectedOrder == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order");
                return;
            }

            FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, selectedOrder.getId());
            if (managedOrder == null) return;

            ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(managedOrder.getId());
            if (room == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No chat room", "This order has no chat yet. Use New/Open.");
                return;
            }
            managedOrder.setChatRoom(room);

            openChatDialog(managedOrder);

            loadChatsForOrder(managedOrder);

        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error opening chat", e);
        }
    }

    @FXML
    private void deleteChat() {
        try {
            FoodOrder selectedOrder = chatOrderCombo.getSelectionModel().getSelectedItem();
            if (selectedOrder == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order");
                return;
            }

            ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(selectedOrder.getId());
            if (room == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No chat selected", "This order has no chat to delete");
                return;
            }

            String roomName = (room.getName() != null && !room.getName().isBlank()) ? room.getName() : ("#" + room.getId());
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "DELETE CHAT ROOM: " + roomName + " ?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait();
            if (confirm.getResult() != ButtonType.YES) return;

            customHibernate.delete(ChatRoom.class, room.getId());

            chatList.getItems().clear();

            FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, selectedOrder.getId());
            loadChatsForOrder(managedOrder);

        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error in deleteChat", e);
        }
    }

    @FXML
    private void openChatForSelectedOrder(ActionEvent event) {
        try {
            FoodOrder selected = ordersList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No order selected", "Please select order to open chat");
                return;
            }

            FoodOrder managedOrder = customHibernate.getEntityById(FoodOrder.class, selected.getId());
            if (managedOrder == null) return;

            ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(managedOrder.getId());
            if (room != null) managedOrder.setChatRoom(room);

            openChatDialog(managedOrder);

        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, "Error opening chat", e);
        }
    }


    private void openChatDialog(FoodOrder managedOrder) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("chat-form.fxml"));
        Parent parent = loader.load();

        ChatForm controller = loader.getController();
        controller.setData(entityManagerFactory, managedOrder, currentUser);

        Stage dialog = new Stage();
        dialog.setTitle("Chat (Order #" + managedOrder.getId() + ")");
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
    }





}








