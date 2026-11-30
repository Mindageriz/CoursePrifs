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
import java.util.function.BiConsumer;
import java.util.function.Consumer;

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

        bindEditableColumn(passCol, "password", UserTableParameters::setPassword, User.class, User::setPassword);
        bindEditableColumn(nameCol, "name", UserTableParameters::setName, User.class, User::setName);
        bindEditableColumn(surnameCol, "surname", UserTableParameters::setSurname, User.class, User::setSurname);
        bindEditableColumn(addrCol, "address", UserTableParameters::setAddress, BasicUser.class, BasicUser::setAddress);
        bindEditableColumn(phoneNumCol, "phoneNum", UserTableParameters::setPhoneNum, User.class, User::setPhoneNumber);
        bindEditableColumn(licenceCol, "licence", UserTableParameters::setLicence, Driver.class, Driver::setLicence);
        bindEditableColumn(bDateCol, "bDate", UserTableParameters::setbDate, Driver.class,
                (driver, value) -> driver.setBDate(LocalDate.parse(value)));
        bindEditableColumn(vehicleTypeCol, "vehicleType", UserTableParameters::setVehicleType, Driver.class,
                (driver, value) -> driver.setVehicleType(VehicleType.valueOf(value)));
        // Slaptažodžio stulpelis, kaip ir anksčiau, neturi TextField redaktoriaus.
        for (TableColumn<UserTableParameters, String> column : List.of(nameCol, surnameCol, addrCol, phoneNumCol,
                licenceCol, bDateCol, vehicleTypeCol)) {
            column.setCellFactory(TextFieldTableCell.forTableColumn());
        }
        actionCol.setCellFactory(column -> new UserActionCell());

        if (chatOrderCombo != null) {
            chatOrderCombo.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldVal, newVal) -> loadChatsForOrder(newVal));
        }
        // Skirtukai perkraunami per FXML onSelectionChanged="#reloadTableData".
        // Ankstesnis tabsPane klausytojas buvo perteklinis: suveikdavo dar nepažymėjus skirtuko ir nieko nekrovė
        // (tai patvirtina MainFormTest.tabsPaneListenerFromInitialize_firesBeforeTabIsSelected_andLoadsNothing).
    }

    /**
     * Vienas bendras redaguojamo stulpelio aprašas vietoj 8 beveik vienodų lambda blokų (DRY):
     * atnaujina lentelės eilutę, susiranda esybę DB ir ją išsaugo.
     */
    private <E extends User> void bindEditableColumn(TableColumn<UserTableParameters, String> column, String property,
                                                     BiConsumer<UserTableParameters, String> rowSetter,
                                                     Class<E> entityClass, BiConsumer<E, String> entitySetter) {
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setOnEditCommit(event -> {
            UserTableParameters row = event.getRowValue();
            rowSetter.accept(row, event.getNewValue());
            E entity = customHibernate.getEntityById(entityClass, row.getId());
            if (entity != null) {
                entitySetter.accept(entity, event.getNewValue());
                customHibernate.update(entity);
            }
        });
    }

    /** Naudotojų lentelės "Update / Delete" mygtukų langelis (anksčiau – anoniminė klasė initialize viduje). */
    private final class UserActionCell extends TableCell<UserTableParameters, Void> {
        private final HBox buttons;

        private UserActionCell() {
            Button updateBtn = new Button("Update");
            Button deleteBtn = new Button("Delete");
            updateBtn.setOnAction(event -> {
                try {
                    openUpdateUserForm(currentRow());
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            deleteBtn.setOnAction(event -> deleteUser(currentRow()));
            buttons = new HBox(5, updateBtn, deleteBtn);
        }

        private UserTableParameters currentRow() {
            return getTableView().getItems().get(getIndex());
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : buttons);
        }
    }

    public void setData(EntityManagerFactory entityManagerFactory, User user) {
        this.entityManagerFactory = entityManagerFactory;
        this.currentUser = user;
        this.customHibernate = new CustomHibernate(entityManagerFactory);
        reloadTableData();
    }

    /** Perkrauna pasirinkto skirtuko duomenis. Ką rodyti pagal rolę sprendžia MainFormData. */
    public void reloadTableData() {
        if (customHibernate == null) {
            System.out.println("DEBUG: reloadTableData skip; customHibernate/userTable null");
            return;
        }
        MainFormData source = new MainFormData(customHibernate);
        if (userTab.isSelected()) {
            data.setAll(source.userRows());
            userTable.setItems(data);
        } else if (cuisineTab.isSelected()) {
            cuisineData.setAll(source.cuisinesFor(currentUser));
            cuisineList.setItems(cuisineData);
        } else if (ordersTab.isSelected()) {
            ordersData.setAll(source.ordersFor(currentUser));
            ordersList.setItems(ordersData);
        } else if (chatTab.isSelected()) {
            showChatOrders(source.chatOrdersFor(currentUser));
        } else if (reviewTab.isSelected()) {
            showReviews(source.reviewsFor(currentUser));
        }
    }

    private void showChatOrders(List<FoodOrder> orders) {
        chatOrderCombo.setItems(FXCollections.observableArrayList(orders));
        chatOrderCombo.getSelectionModel().clearSelection();
        chatList.getItems().clear();
    }

    private void showReviews(MainFormData.ReviewLists reviews) {
        myReviews.setAll(reviews.written());
        reviewsAboutMe.setAll(reviews.aboutMe());
        reviewsWrittenList.setItems(myReviews);
        reviewsAboutMeList.setItems(reviewsAboutMe);
    }

    // ---------------------------------------------------------------- bendri pagalbiniai metodai (DRY)

    /** Vienas modalinio lango atidarymo būdas vietoj 10 nukopijuotų blokų (1 ND kodo peržiūra). */
    private <C> void showModal(String fxml, String title, Consumer<C> initController) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        Parent parent = loader.load();
        initController.accept(loader.getController());
        Stage dialog = new Stage();
        dialog.setTitle(title);
        dialog.initOwner(tabsPane.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setScene(new Scene(parent));
        dialog.showAndWait();
    }

    /** Grąžina pasirinktą elementą arba parodo įspėjimą ir grąžina null. */
    private static <T> T selectedOrWarn(SelectionModel<T> selection, String header, String message) {
        T selected = selection.getSelectedItem();
        if (selected == null) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", header, message);
        }
        return selected;
    }

    private static boolean confirm(String question) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, question, ButtonType.YES, ButtonType.NO);
        confirm.showAndWait();
        return confirm.getResult() == ButtonType.YES;
    }

    /** Vykdo veiksmą ir bet kokią klaidą parodo klaidos lange (anksčiau – try/catch kopija 6 metoduose). */
    private static void runSafely(String errorHeader, FxAction action) {
        try {
            action.run();
        } catch (Exception e) {
            e.printStackTrace();
            FxUtils.generateDialogAlert(Alert.AlertType.ERROR, errorHeader, e);
        }
    }

    @FunctionalInterface
    private interface FxAction {
        void run() throws Exception;
    }

    private Restaurant managedCurrentRestaurant() {
        return currentUser instanceof Restaurant r ? customHibernate.getEntityById(Restaurant.class, r.getId()) : null;
    }

    // ---------------------------------------------------------------- naudotojai

    @FXML
    public void openCreateUserForm(ActionEvent event) throws IOException {
        this.<UserForm>showModal("user-form.fxml", "Create new user",
                form -> form.setData(entityManagerFactory, null, false));
        reloadTableData();
    }

    @FXML
    public void openUpdateUserForm(UserTableParameters row) throws IOException {
        User user = customHibernate.getEntityById(User.class, row.getId());
        this.<UserForm>showModal("user-form.fxml", "Update user",
                form -> form.setData(entityManagerFactory, user, true));
        reloadTableData();
    }

    private void deleteUser(UserTableParameters row) {
        runSafely("Error in deleteUser", () -> {
            if (confirm("DELETE USER: " + row.getLogin() + "?")) {
                customHibernate.delete(User.class, row.getId());
                data.remove(row);
                userTable.refresh();
            }
        });
    }

    // ---------------------------------------------------------------- patiekalai

    @FXML
    private void newCuisine() throws IOException {
        Restaurant restaurant = managedCurrentRestaurant();
        this.<CuisineForm>showModal("cuisine-form.fxml", "New cuisine",
                form -> form.setData(entityManagerFactory, restaurant, null, false));
        reloadTableData();
    }

    @FXML
    private void editCuisine() throws IOException {
        Cuisine selected = selectedOrWarn(cuisineList.getSelectionModel(), "No cuisine selected", "Please select cuisine to update");
        if (selected == null) {
            return;
        }
        Cuisine managedCuisine = customHibernate.getEntityById(Cuisine.class, selected.getId());
        Restaurant restaurant = managedCurrentRestaurant();
        this.<CuisineForm>showModal("cuisine-form.fxml", "Edit cuisine",
                form -> form.setData(entityManagerFactory, restaurant, managedCuisine, true));
        reloadTableData();
    }

    @FXML
    private void deleteCuisine() {
        Cuisine selected = selectedOrWarn(cuisineList.getSelectionModel(), "No cuisine selected", "Please select cuisine to delete");
        if (selected == null || !confirm("DELETE CUISINE: " + selected.getName() + " ?")) {
            return;
        }
        Cuisine managed = customHibernate.getEntityById(Cuisine.class, selected.getId());
        if (managed != null) {
            detachFromRestaurantMenu(managed);
            customHibernate.delete(Cuisine.class, managed.getId());
        }
        cuisineList.getItems().remove(selected);
        reloadTableData();
    }

    private void detachFromRestaurantMenu(Cuisine cuisine) {
        Restaurant parent = cuisine.getRestaurant();
        if (parent != null && parent.getMenu() != null) {
            parent.getMenu().remove(cuisine);
            cuisine.setRestaurant(null);
            customHibernate.update(parent);
        }
    }

    // ---------------------------------------------------------------- užsakymai

    @FXML
    private void newOrder() throws IOException {
        this.<OrderForm>showModal("order-form.fxml", "New order",
                form -> form.setData(entityManagerFactory, (BasicUser) currentUser, null, false));
        tabsPane.getSelectionModel().select(ordersTab);
        reloadTableData();
    }

    @FXML
    private void editOrder() throws IOException {
        FoodOrder selected = selectedOrWarn(ordersList.getSelectionModel(), "No order selected", "Please select order to update");
        if (selected == null) {
            return;
        }
        FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, selected.getId());
        this.<OrderForm>showModal("order-form.fxml", "Edit order",
                form -> form.setData(entityManagerFactory, (BasicUser) currentUser, managed, true));
        reloadTableData();
    }

    @FXML
    private void deleteOrder() {
        FoodOrder selected = selectedOrWarn(ordersList.getSelectionModel(), "No order selected", "Please select order to delete");
        if (selected != null && confirm("DELETE ORDER: " + selected.getName() + " ?")) {
            customHibernate.deleteFoodOrder(selected.getId());
            reloadTableData();
        }
    }

    @FXML
    private void acceptSelectedOrder() {
        FoodOrder selected = selectedOrWarn(ordersList.getSelectionModel(), "No order selected", "Please select order to accept");
        if (selected == null) {
            return;
        }
        if (!(currentUser instanceof Restaurant)) {
            FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "Not allowed", "Only restaurant can accept orders");
            return;
        }
        runSafely("Error during ACCEPT", () -> {
            FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, selected.getId());
            if (managed == null) {
                return;
            }
            if (managed.getRestaurant() == null || managed.getRestaurant().getId() != currentUser.getId()) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "Not allowed", "You can accept only your restaurant orders.");
                return;
            }
            managed.setStatus("ACCEPTED");
            customHibernate.update(managed);
            reloadTableData();
            ordersList.refresh();
        });
    }

    // ---------------------------------------------------------------- atsiliepimai

    @FXML
    private void newReview() throws IOException {
        this.<ReviewForm>showModal("review-form.fxml", "New Review",
                form -> form.setData(entityManagerFactory, (BasicUser) currentUser, null, false));
        reloadTableData();
    }

    @FXML
    private void editReview() throws IOException {
        Review selected = selectedOrWarn(reviewsWrittenList.getSelectionModel(), "No review selected", "Select your review to edit.");
        if (selected == null) {
            return;
        }
        this.<ReviewForm>showModal("review-form.fxml", "Edit Review",
                form -> form.setData(entityManagerFactory, (BasicUser) currentUser, selected, true));
        reloadTableData();
    }

    @FXML
    private void deleteReview() {
        Review selected = selectedOrWarn(reviewsWrittenList.getSelectionModel(), "No review selected", "Select your review to delete.");
        if (selected != null && confirm("DELETE REVIEW?")) {
            customHibernate.delete(Review.class, selected.getId());
            reloadTableData();
        }
    }

    // ---------------------------------------------------------------- pokalbiai

    private void loadChatsForOrder(FoodOrder order) {
        chatList.getItems().clear();
        if (order == null || customHibernate == null) {
            return;
        }
        FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, order.getId());
        if (managed != null && managed.getChatRoom() != null) {
            chatList.getItems().add(managed.getChatRoom());
        }
    }

    @FXML
    private void newChat() {
        FoodOrder selected = selectedOrWarn(chatOrderCombo.getSelectionModel(), "No order selected", "Please select order to open chat");
        if (selected != null) {
            runSafely("Error opening chat", () -> refreshChatList(openChatForOrder(selected)));
        }
    }

    @FXML
    private void editChat() {
        FoodOrder selected = selectedOrWarn(chatOrderCombo.getSelectionModel(), "No order selected", "Please select order");
        if (selected == null) {
            return;
        }
        runSafely("Error opening chat", () -> {
            if (customHibernate.getChatRoomWithMessagesByOrderId(selected.getId()) == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No chat room", "This order has no chat yet. Use New/Open.");
                return;
            }
            refreshChatList(openChatForOrder(selected));
        });
    }

    @FXML
    private void deleteChat() {
        FoodOrder selected = selectedOrWarn(chatOrderCombo.getSelectionModel(), "No order selected", "Please select order");
        if (selected == null) {
            return;
        }
        runSafely("Error in deleteChat", () -> {
            ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(selected.getId());
            if (room == null) {
                FxUtils.generateAlert(Alert.AlertType.WARNING, "Warning", "No chat selected", "This order has no chat to delete");
                return;
            }
            String roomName = room.getName() != null && !room.getName().isBlank() ? room.getName() : "#" + room.getId();
            if (!confirm("DELETE CHAT ROOM: " + roomName + " ?")) {
                return;
            }
            customHibernate.delete(ChatRoom.class, room.getId());
            chatList.getItems().clear();
            loadChatsForOrder(customHibernate.getEntityById(FoodOrder.class, selected.getId()));
        });
    }

    @FXML
    private void openChatForSelectedOrder(ActionEvent event) {
        FoodOrder selected = selectedOrWarn(ordersList.getSelectionModel(), "No order selected", "Please select order to open chat");
        if (selected != null) {
            runSafely("Error opening chat", () -> openChatForOrder(selected));
        }
    }

    /** Užsakymas iš DB su pokalbio žinutėmis + pokalbio langas. Grąžina null, jei užsakymo nebėra. */
    private FoodOrder openChatForOrder(FoodOrder order) throws IOException {
        FoodOrder managed = customHibernate.getEntityById(FoodOrder.class, order.getId());
        if (managed == null) {
            return null;
        }
        ChatRoom room = customHibernate.getChatRoomWithMessagesByOrderId(managed.getId());
        if (room != null) {
            managed.setChatRoom(room);
        }
        this.<ChatForm>showModal("chat-form.fxml", "Chat (Order #" + managed.getId() + ")",
                form -> form.setData(entityManagerFactory, managed, currentUser));
        return managed;
    }

    private void refreshChatList(FoodOrder managedOrder) {
        if (managedOrder != null) {
            loadChatsForOrder(managedOrder);
        }
    }
}
