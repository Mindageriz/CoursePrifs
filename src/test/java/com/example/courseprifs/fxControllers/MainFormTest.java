package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.example.courseprifs.fxControllers.FxTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Charakterizaciniai testai MainForm.reloadTableData (CC 30, kognityvinis 71) ir
 * MainForm.initialize redagavimo apdorojimui (8 beveik vienodi lambda blokai).
 * Duomenų bazė pakeista Mockito CustomHibernate imitacija; JavaFX valdikliai tikri.
 */
class MainFormTest {

    private MainForm form;
    private CustomHibernate hib;

    private User admin;
    private BasicUser client;
    private Driver driver;
    private Restaurant restaurant;

    @BeforeAll
    static void fx() throws InterruptedException {
        startFx();
    }

    @BeforeEach
    void setUp() throws Exception {
        hib = mock(CustomHibernate.class);
        admin = withId(new User("admin", "a", "Ad", "Min", "1"), 1);
        client = withId(new BasicUser("cli", "c", "Cli", "Ent", "2", "Vilnius"), 2);
        driver = withId(new Driver("drv", "d", "Dri", "Ver", "3", "Kaunas", "LT-9", LocalDate.of(1995, 3, 4), VehicleType.BIKE), 3);
        restaurant = withId(new Restaurant("res", "r", "Resto", "UAB", "4", "Klaipeda"), 4);

        onFx(() -> {
            form = new MainForm();
            form.userTab = new Tab("Users");
            form.cuisineTab = new Tab("Cuisine");
            form.ordersTab = new Tab("Orders");
            form.chatTab = new Tab("Chat");
            form.reviewTab = new Tab("Reviews");
            form.tabsPane = new TabPane(form.userTab, form.cuisineTab, form.ordersTab, form.chatTab, form.reviewTab);
            form.userTable = new TableView<>();
            form.idCol = new TableColumn<>();
            form.userTypeCol = new TableColumn<>();
            form.loginCol = new TableColumn<>();
            form.passCol = new TableColumn<>();
            form.nameCol = new TableColumn<>();
            form.surnameCol = new TableColumn<>();
            form.phoneNumCol = new TableColumn<>();
            form.addrCol = new TableColumn<>();
            form.licenceCol = new TableColumn<>();
            form.bDateCol = new TableColumn<>();
            form.vehicleTypeCol = new TableColumn<>();
            form.actionCol = new TableColumn<>();
            form.userTable.getColumns().addAll(List.of(form.idCol, form.userTypeCol, form.loginCol, form.passCol,
                    form.nameCol, form.surnameCol, form.phoneNumCol, form.addrCol, form.licenceCol,
                    form.bDateCol, form.vehicleTypeCol));
            form.cuisineList = new ListView<>();
            form.ordersList = new ListView<>();
            form.chatOrderCombo = new ComboBox<>();
            form.chatList = new ListView<>();
            form.reviewsWrittenList = new ListView<>();
            form.reviewsAboutMeList = new ListView<>();
        });
    }

    private static <T extends User> T withId(T user, int id) {
        user.setId(id);
        return user;
    }

    private void loginAs(User user) throws Exception {
        setField(form, "customHibernate", hib);
        setField(form, "currentUser", user);
    }

    private void reload(Tab tab) throws Exception {
        onFx(() -> {
            tab.getTabPane().getSelectionModel().select(tab);
            form.reloadTableData();
        });
    }

    private FoodOrder order(int id, BasicUser buyer, Restaurant r) {
        FoodOrder fo = new FoodOrder("O" + id, r, new ArrayList<>(), buyer, 1.0 * id);
        fo.setId(id);
        return fo;
    }

    // ---------------------------------------------------------------- reloadTableData

    @Test
    void reload_withoutHibernate_doesNothing() throws Exception {
        onFx(() -> form.reloadTableData());

        assertTrue(form.userTable.getItems().isEmpty());
        verifyNoInteractions(hib);
    }

    @Test
    void reload_usersTab_mapsEveryUserTypeToTableRow() throws Exception {
        loginAs(admin);
        when(hib.getAllRecords(User.class)).thenReturn(List.of(admin, client, driver, restaurant));

        reload(form.userTab);

        List<UserTableParameters> rows = form.userTable.getItems();
        assertEquals(4, rows.size());

        UserTableParameters a = rows.get(0);
        assertEquals(1, a.getId());
        assertEquals("User", a.getUserType());
        assertEquals("admin", a.getLogin());
        assertEquals("a", a.getPassword());
        assertEquals("Ad", a.getName());
        assertEquals("Min", a.getSurname());
        assertEquals("1", a.getPhoneNum());
        assertNull(a.getAddress());
        assertNull(a.getLicence());

        assertEquals("BasicUser", rows.get(1).getUserType());
        assertEquals("Vilnius", rows.get(1).getAddress());
        assertNull(rows.get(1).getbDate());

        UserTableParameters d = rows.get(2);
        assertEquals("Driver", d.getUserType());
        assertEquals("Kaunas", d.getAddress());
        assertEquals("LT-9", d.getLicence());
        assertEquals("1995-03-04", d.getbDate());
        assertEquals("BIKE", d.getVehicleType());

        assertEquals("Restaurant", rows.get(3).getUserType());
        assertEquals("Klaipeda", rows.get(3).getAddress());
    }

    @Test
    void reload_usersTab_secondReloadReplacesRows() throws Exception {
        loginAs(admin);
        when(hib.getAllRecords(User.class)).thenReturn(List.of(admin, client), List.of(driver));

        reload(form.userTab);
        reload(form.userTab);

        assertEquals(1, form.userTable.getItems().size());
        assertEquals("drv", form.userTable.getItems().get(0).getLogin());
    }

    @Test
    void reload_cuisineTab_adminSeesAllCuisines() throws Exception {
        loginAs(admin);
        Cuisine c1 = new Cuisine("A", List.of(), 1.0, false, false);
        Cuisine c2 = new Cuisine("B", List.of(), 2.0, false, false);
        when(hib.getAllRecords(Cuisine.class)).thenReturn(List.of(c1, c2));

        reload(form.cuisineTab);

        assertEquals(List.of(c1, c2), form.cuisineList.getItems());
    }

    @Test
    void reload_cuisineTab_restaurantSeesOwnMenuFromDatabase() throws Exception {
        loginAs(restaurant);
        Cuisine mine = new Cuisine("Mano", List.of(), 1.0, false, false);
        Restaurant managed = withId(new Restaurant("res", "r", "Resto", "UAB", "4", "Klaipeda"), 4);
        managed.setMenu(List.of(mine));
        when(hib.getEntityById(Restaurant.class, 4)).thenReturn(managed);

        reload(form.cuisineTab);

        assertEquals(List.of(mine), form.cuisineList.getItems());
    }

    @Test
    void reload_cuisineTab_restaurantMissingOrWithoutMenu_isEmpty() throws Exception {
        loginAs(restaurant);
        when(hib.getEntityById(Restaurant.class, 4)).thenReturn(null);
        reload(form.cuisineTab);
        assertTrue(form.cuisineList.getItems().isEmpty());

        when(hib.getEntityById(Restaurant.class, 4)).thenReturn(restaurant); // menu == null
        reload(form.cuisineTab);
        assertTrue(form.cuisineList.getItems().isEmpty());
    }

    @Test
    void reload_cuisineTab_clientAndDriverSeeNothing() throws Exception {
        for (User u : List.of(client, driver)) {
            loginAs(u);
            reload(form.cuisineTab);
            assertTrue(form.cuisineList.getItems().isEmpty(), u.getLogin());
        }
        verify(hib, never()).getAllRecords(Cuisine.class);
    }

    @Test
    void reload_ordersTab_clientAndDriverSeeOrdersTheyBought() throws Exception {
        FoodOrder o1 = order(11, client, restaurant);
        FoodOrder o2 = order(12, driver, restaurant);
        when(hib.queryList(contains("fo.buyer.id"), eq(FoodOrder.class), eq("uid"), eq(2))).thenReturn(List.of(o1));
        when(hib.queryList(contains("fo.buyer.id"), eq(FoodOrder.class), eq("uid"), eq(3))).thenReturn(List.of(o2));

        loginAs(client);
        reload(form.ordersTab);
        assertEquals(List.of(o1), form.ordersList.getItems());

        loginAs(driver);
        reload(form.ordersTab);
        assertEquals(List.of(o2), form.ordersList.getItems());
    }

    @Test
    void reload_ordersTab_restaurantSeesOrdersToIt() throws Exception {
        loginAs(restaurant);
        FoodOrder o = order(13, client, restaurant);
        when(hib.queryList(contains("fo.restaurant.id"), eq(FoodOrder.class), eq("rid"), eq(4))).thenReturn(List.of(o));

        reload(form.ordersTab);

        assertEquals(List.of(o), form.ordersList.getItems());
    }

    @Test
    void reload_ordersTab_adminSeesNothing() throws Exception {
        loginAs(admin);

        reload(form.ordersTab);

        assertTrue(form.ordersList.getItems().isEmpty());
        verify(hib, never()).queryList(anyString(), any(), anyString(), any());
    }

    @Test
    void reload_chatTab_listsOnlyOrdersBoughtByCurrentUser_andResetsSelection() throws Exception {
        loginAs(client);
        FoodOrder mine = order(21, client, restaurant);
        FoodOrder others = order(22, driver, restaurant);
        FoodOrder noBuyer = order(23, null, restaurant);
        when(hib.getAllRecords(FoodOrder.class)).thenReturn(List.of(mine, others, noBuyer));
        when(hib.getEntityById(BasicUser.class, 2)).thenReturn(client);
        onFx(() -> form.chatList.getItems().add(new ChatRoom()));

        reload(form.chatTab);

        assertEquals(List.of(mine), form.chatOrderCombo.getItems());
        assertNull(form.chatOrderCombo.getSelectionModel().getSelectedItem());
        assertTrue(form.chatList.getItems().isEmpty());
    }

    @Test
    void reload_chatTab_adminSeesNoOrders() throws Exception {
        loginAs(admin);
        when(hib.getAllRecords(FoodOrder.class)).thenReturn(List.of(order(24, client, restaurant)));

        reload(form.chatTab);

        assertTrue(form.chatOrderCombo.getItems().isEmpty());
    }

    @Test
    void reload_reviewTab_splitsReviewsByFeedbackUserAndCommentOwner() throws Exception {
        loginAs(client);
        Review written = review(driver, client);   // feedbackUser == aš -> "written" sąraše
        Review aboutMe = review(client, driver);   // commentOwner == aš -> "about me" sąraše
        Review foreign = review(driver, restaurant);
        Review empty = review(null, null);
        when(hib.getAllRecords(Review.class)).thenReturn(List.of(written, aboutMe, foreign, empty));
        when(hib.getEntityById(BasicUser.class, 2)).thenReturn(client);

        reload(form.reviewTab);

        assertEquals(List.of(written), form.reviewsWrittenList.getItems());
        assertEquals(List.of(aboutMe), form.reviewsAboutMeList.getItems());
    }

    @Test
    void reload_reviewTab_adminSeesEmptyLists() throws Exception {
        loginAs(admin);

        reload(form.reviewTab);

        assertTrue(form.reviewsWrittenList.getItems().isEmpty());
        assertTrue(form.reviewsAboutMeList.getItems().isEmpty());
        verify(hib, never()).getAllRecords(Review.class);
    }

    private Review review(BasicUser owner, BasicUser feedback) {
        Review r = new Review();
        r.setCommentOwner(owner);
        r.setFeedbackUser(feedback);
        return r;
    }

    // ---------------------------------------------------------------- initialize: listeners + edit commits

    private void initialize(User user) throws Exception {
        loginAs(user);
        onFx(() -> form.initialize(null, null));
    }

    private UserTableParameters row(int id) throws Exception {
        UserTableParameters p = new UserTableParameters();
        p.setId(id);
        onFx(() -> form.userTable.getItems().setAll(p));
        return p;
    }

    private void commit(TableColumn<UserTableParameters, String> col, String value) throws Exception {
        onFx(() -> {
            TablePosition<UserTableParameters, String> pos = new TablePosition<>(form.userTable, 0, col);
            col.getOnEditCommit().handle(new TableColumn.CellEditEvent<>(form.userTable, pos, TableColumn.editCommitEvent(), value));
        });
    }

    @Test
    void initialize_makesTableEditableAndInstallsCellFactories() throws Exception {
        initialize(admin);

        assertTrue(form.userTable.isEditable());
        assertNotNull(form.idCol.getCellValueFactory());
        assertNotNull(form.nameCol.getCellFactory());
        assertNotNull(form.actionCol.getCellFactory());
        for (TableColumn<UserTableParameters, String> c : List.of(form.passCol, form.nameCol, form.surnameCol,
                form.addrCol, form.phoneNumCol, form.licenceCol, form.bDateCol, form.vehicleTypeCol)) {
            assertNotNull(c.getOnEditCommit());
            assertNotNull(c.getCellValueFactory());
        }
    }

    @Test
    void editCommit_userFields_updateRowAndPersistUser() throws Exception {
        initialize(admin);
        UserTableParameters p = row(2);
        when(hib.getEntityById(User.class, 2)).thenReturn(client);

        commit(form.passCol, "naujas");
        commit(form.nameCol, "Vardas");
        commit(form.surnameCol, "Pavarde");
        commit(form.phoneNumCol, "+370");

        assertEquals("naujas", p.getPassword());
        assertEquals("Vardas", p.getName());
        assertEquals("Pavarde", p.getSurname());
        assertEquals("+370", p.getPhoneNum());
        assertEquals("naujas", client.getPassword());
        assertEquals("Vardas", client.getName());
        assertEquals("Pavarde", client.getSurname());
        assertEquals("+370", client.getPhoneNumber());
        verify(hib, times(4)).update(client);
    }

    @Test
    void editCommit_address_persistsBasicUser() throws Exception {
        initialize(admin);
        UserTableParameters p = row(2);
        when(hib.getEntityById(BasicUser.class, 2)).thenReturn(client);

        commit(form.addrCol, "Trakai");

        assertEquals("Trakai", p.getAddress());
        assertEquals("Trakai", client.getAddress());
        verify(hib).update(client);
    }

    @Test
    void editCommit_driverFields_parseAndPersistDriver() throws Exception {
        initialize(admin);
        UserTableParameters p = row(3);
        when(hib.getEntityById(Driver.class, 3)).thenReturn(driver);

        commit(form.licenceCol, "LT-NEW");
        commit(form.bDateCol, "2001-12-24");
        commit(form.vehicleTypeCol, "CAR");

        assertEquals("LT-NEW", p.getLicence());
        assertEquals("2001-12-24", p.getbDate());
        assertEquals("CAR", p.getVehicleType());
        assertEquals("LT-NEW", driver.getLicence());
        assertEquals(LocalDate.of(2001, 12, 24), driver.getBDate());
        assertEquals(VehicleType.CAR, driver.getVehicleType());
        verify(hib, times(3)).update(driver);
    }

    @Test
    void selectingTab_viaFxmlOnSelectionChanged_reloadsThatTab() throws Exception {
        initialize(admin);
        Cuisine c = new Cuisine("A", List.of(), 1.0, false, false);
        when(hib.getAllRecords(Cuisine.class)).thenReturn(List.of(c));

        onFx(() -> {
            // kaip main-form.fxml: <Tab onSelectionChanged="#reloadTableData">
            for (Tab t : form.tabsPane.getTabs()) t.setOnSelectionChanged(e -> form.reloadTableData());
            form.tabsPane.getSelectionModel().select(form.cuisineTab);
        });

        assertEquals(List.of(c), form.cuisineList.getItems());
    }

    @Test
    void tabsPaneListenerFromInitialize_firesBeforeTabIsSelected_andLoadsNothing() throws Exception {
        // TabPane pirmiau pakeičia selectedItem, o tik po to Tab.selected=true,
        // todėl initialize() registruotas klausytojas nė vienos šakos neįvykdo (perteklinis kodas).
        initialize(admin);

        onFx(() -> form.tabsPane.getSelectionModel().select(form.cuisineTab));

        assertTrue(form.cuisineList.getItems().isEmpty());
        verify(hib, never()).getAllRecords(any());
    }

    @Test
    void selectingChatOrder_showsItsChatRoom() throws Exception {
        initialize(client);
        FoodOrder o = order(31, client, restaurant);
        ChatRoom room = new ChatRoom();
        room.setId(5);
        FoodOrder managed = order(31, client, restaurant);
        managed.setChatRoom(room);
        when(hib.getEntityById(FoodOrder.class, 31)).thenReturn(managed);

        onFx(() -> {
            form.chatOrderCombo.getItems().setAll(o);
            form.chatOrderCombo.getSelectionModel().select(o);
        });

        assertEquals(List.of(room), form.chatList.getItems());
    }
}
