package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Po pertvarkymo: rolės ir duomenų parinkimo logika testuojama BE JavaFX ir be refleksijos
 * (prieš pertvarkymą tai buvo įmanoma tik per visą MainForm su tikrais valdikliais).
 */
class MainFormDataTest {

    private CustomHibernate db;
    private MainFormData data;
    private final User admin = withId(new User("adm", "p", "A", "A", "1"), 1);
    private final BasicUser client = withId(new BasicUser("cli", "p", "C", "C", "2", "Vilnius"), 2);
    private final Driver driver = withId(new Driver("drv", "p", "D", "D", "3", "Kaunas", "LT", LocalDate.of(1990, 1, 2), VehicleType.CAR), 3);
    private final Restaurant restaurant = withId(new Restaurant("res", "p", "R", "R", "4", "Klaipeda"), 4);

    @BeforeEach
    void setUp() {
        db = mock(CustomHibernate.class);
        data = new MainFormData(db);
    }

    private static <T extends User> T withId(T user, int id) {
        user.setId(id);
        return user;
    }

    @Test
    void userRole_isDerivedFromClass() {
        assertEquals(UserRole.ADMIN, UserRole.of(admin));
        assertEquals(UserRole.CLIENT, UserRole.of(client));
        assertEquals(UserRole.DRIVER, UserRole.of(driver));
        assertEquals(UserRole.RESTAURANT, UserRole.of(restaurant));
        assertEquals(UserRole.NONE, UserRole.of(null));
    }

    @ParameterizedTest
    @EnumSource(UserRole.class)
    void userRole_flags(UserRole role) {
        assertEquals(role == UserRole.CLIENT || role == UserRole.DRIVER, role.isBuyer());
        assertEquals(role != UserRole.ADMIN && role != UserRole.NONE, role.isBasicUser());
    }

    @Test
    void userRows_mapsUsers() {
        when(db.getAllRecords(User.class)).thenReturn(List.of(admin, driver));

        List<UserTableParameters> rows = data.userRows();

        assertEquals(List.of("User", "Driver"), rows.stream().map(UserTableParameters::getUserType).toList());
        assertEquals("1990-01-02", rows.get(1).getbDate());
    }

    @Test
    void cuisines_adminAll_restaurantMenu_othersNone() {
        Cuisine c = new Cuisine("A", List.of(), 1.0, false, false);
        when(db.getAllRecords(Cuisine.class)).thenReturn(List.of(c));
        Restaurant managed = withId(new Restaurant("res", "p", "R", "R", "4", "K"), 4);
        managed.setMenu(List.of(c));
        when(db.getEntityById(Restaurant.class, 4)).thenReturn(managed);

        assertEquals(List.of(c), data.cuisinesFor(admin));
        assertEquals(List.of(c), data.cuisinesFor(restaurant));
        assertTrue(data.cuisinesFor(client).isEmpty());
        assertTrue(data.cuisinesFor(null).isEmpty());
    }

    @Test
    void orders_buyerQueryForClientAndDriver_restaurantQueryForRestaurant() {
        data.ordersFor(client);
        data.ordersFor(driver);
        data.ordersFor(restaurant);

        verify(db).queryList(contains("buyer"), eq(FoodOrder.class), eq("uid"), eq(2));
        verify(db).queryList(contains("buyer"), eq(FoodOrder.class), eq("uid"), eq(3));
        verify(db).queryList(contains("restaurant"), eq(FoodOrder.class), eq("rid"), eq(4));
        assertTrue(data.ordersFor(admin).isEmpty());
    }

    @Test
    void chatOrders_restaurantAsBuyer_andAdminNone() {
        FoodOrder bought = new FoodOrder("X", null, new ArrayList<>(), restaurant, 1.0);
        FoodOrder other = new FoodOrder("Y", null, new ArrayList<>(), client, 1.0);
        when(db.getAllRecords(FoodOrder.class)).thenReturn(List.of(bought, other));

        assertEquals(List.of(bought), data.chatOrdersFor(restaurant));
        assertTrue(data.chatOrdersFor(admin).isEmpty());
        verify(db, times(1)).getAllRecords(FoodOrder.class);
    }

    @Test
    void reviews_singleDatabaseCall_splitBySide() {
        Review r = new Review();
        r.setCommentOwner(driver);
        r.setFeedbackUser(driver);
        when(db.getAllRecords(Review.class)).thenReturn(List.of(r));

        MainFormData.ReviewLists lists = data.reviewsFor(driver);

        assertEquals(List.of(r), lists.written());
        assertEquals(List.of(r), lists.aboutMe());
        verify(db, times(1)).getAllRecords(Review.class);
    }
}
