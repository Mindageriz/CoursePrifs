package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.FoodOrder;
import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.count;
import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.runMenu;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Charakterizaciniai testai MenuControl.generateOrderMenu (CC 33, kognityvinis 114).
 * Fiksuoja DABARTINĘ elgseną (įskaitant keistenybes), kad pertvarkymas jos nepakeistų.
 */
class OrderMenuTest {

    private Bolt bolt;
    private BasicUser buyer;
    private Restaurant restaurant;
    private Cuisine pizza;
    private Cuisine soup;

    @BeforeEach
    void setUp() {
        bolt = new Bolt();
        // Pirkėjo paieška lygina IR login, IR password su visa įvesta eilute,
        // todėl užsakymą gali sukurti tik naudotojas, kurio login == password.
        buyer = new BasicUser("ana", "ana", "Ana", "Anaite", "860000001", "Vilnius");
        restaurant = new Restaurant("resto", "pw", "Resto", "UAB", "860000002", "Kaunas");
        pizza = new Cuisine("Pica", List.of("suris"), 10.0, false, false);
        soup = new Cuisine("Sriuba", List.of("burokai"), 4.5, false, true);
        restaurant.setMenu(new ArrayList<>(List.of(pizza, soup)));
        restaurant.setFoodOrders(new ArrayList<>());
        bolt.getAllSystemUsers().add(buyer);
        bolt.getAllSystemUsers().add(restaurant);
    }

    private String run(String... lines) {
        return runMenu(MenuControl::generateOrderMenu, bolt, lines);
    }

    @Test
    void createOrder_validBuyerRestaurantAndCuisine_addsOrderToBoltAndRestaurant() {
        String out = run("1", "ana", "resto", "Pica", "Uzsakymas1", "6");

        assertEquals(1, bolt.getAllOrders().size());
        FoodOrder order = bolt.getAllOrders().get(0);
        assertEquals("Uzsakymas1", order.getName());
        assertEquals(10.0, order.getPrice());
        assertSame(buyer, order.getBuyer());
        assertSame(restaurant, order.getRestaurant());
        assertEquals(List.of(pizza), order.getCuisineList());
        assertEquals(List.of(order), restaurant.getFoodOrders());
        assertTrue(out.contains("Choose from menu (enter name)"));
        assertTrue(out.contains(pizza.toString()));
        assertTrue(out.contains("Order Created"));
    }

    @Test
    void createOrder_loginAndPasswordSeparatedBySemicolon_isNotRecognised() {
        String out = run("1", "ana;ana", "6");

        assertTrue(bolt.getAllOrders().isEmpty());
        assertTrue(out.contains("no such user"));
    }

    @Test
    void createOrder_buyerIsPlainUser_reportsNotBasicUser() {
        User tricky = new User("x", "x", "X", "X", "1");
        bolt.getAllSystemUsers().add(tricky);

        String out = run("1", "x", "6");

        assertTrue(out.contains(tricky + " Is Not a Basic User"));
        assertTrue(out.contains("no such user"));
        assertTrue(bolt.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_restaurantLoginBelongsToBasicUser_reportsNotRestaurant() {
        String out = run("1", "ana", "ana", "6");

        assertTrue(out.contains("Is Not a Restaurant"));
        assertFalse(out.contains("Choose from menu"));
        assertTrue(bolt.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_unknownRestaurant_createsNothing() {
        String out = run("1", "ana", "nera", "6");

        assertFalse(out.contains("Choose from menu"));
        assertTrue(bolt.getAllOrders().isEmpty());
    }

    @Test
    void createOrder_unknownCuisine_createsNothing() {
        String out = run("1", "ana", "resto", "Kebabas", "6");

        assertTrue(out.contains("Choose from menu (enter name)"));
        assertFalse(out.contains("Order Created"));
        assertTrue(bolt.getAllOrders().isEmpty());
    }

    @Test
    void viewAllOrders_printsEveryOrder() {
        FoodOrder a = new FoodOrder("A", restaurant, List.of(pizza), buyer, 10.0);
        FoodOrder b = new FoodOrder("B", restaurant, List.of(soup), buyer, 4.5);
        bolt.getAllOrders().addAll(List.of(a, b));

        String out = run("2", "6");

        assertTrue(out.contains(a.toString()));
        assertTrue(out.contains(b.toString()));
    }

    @Test
    void viewOrder_printsOnlyMatchingName() {
        FoodOrder a = new FoodOrder("A", restaurant, List.of(pizza), buyer, 10.0);
        FoodOrder b = new FoodOrder("B", restaurant, List.of(soup), buyer, 4.5);
        bolt.getAllOrders().addAll(List.of(a, b));

        String out = run("3", "B", "6");

        assertTrue(out.contains(b.toString()));
        assertFalse(out.contains(a.toString()));
    }

    @Test
    void updateOrder_withCuisineChange_replacesNamePriceAndCuisines() {
        FoodOrder a = new FoodOrder("A", restaurant, new ArrayList<>(List.of(pizza)), buyer, 10.0);
        bolt.getAllOrders().add(a);

        String out = run("4", "A", "A2;12.5", "y", "Sriuba", "Nera", "Pica", "done", "6");

        assertEquals("A2", a.getName());
        assertEquals(12.5, a.getPrice());
        assertEquals(List.of(soup, pizza), a.getCuisineList());
        assertTrue(out.contains("Added Sriuba"));
        assertTrue(out.contains("Added Pica"));
        assertFalse(out.contains("Added Nera"));
        assertTrue(out.contains("Order updated successfully!"));
    }

    @Test
    void updateOrder_withoutCuisineChange_keepsCuisines() {
        FoodOrder a = new FoodOrder("A", restaurant, new ArrayList<>(List.of(pizza)), buyer, 10.0);
        bolt.getAllOrders().add(a);

        String out = run("4", "A", "A2;11", "n", "6");

        assertEquals("A2", a.getName());
        assertEquals(11.0, a.getPrice());
        assertEquals(List.of(pizza), a.getCuisineList());
        assertTrue(out.contains("Order updated successfully!"));
    }

    @Test
    void updateOrder_unknownName_changesNothing() {
        FoodOrder a = new FoodOrder("A", restaurant, new ArrayList<>(List.of(pizza)), buyer, 10.0);
        bolt.getAllOrders().add(a);

        String out = run("4", "Z", "6");

        assertEquals("A", a.getName());
        assertFalse(out.contains("Order updated successfully!"));
    }

    @Test
    void deleteOrder_existing_removesIt() {
        FoodOrder a = new FoodOrder("A", restaurant, List.of(pizza), buyer, 10.0);
        bolt.getAllOrders().add(a);

        String out = run("5", "A", "6");

        assertTrue(bolt.getAllOrders().isEmpty());
        assertTrue(out.contains("order removed"));
    }

    @Test
    void deleteOrder_missing_reportsNoSuchOrder() {
        String out = run("5", "A", "6");

        assertTrue(out.contains("no such order"));
    }

    @Test
    void menu_option6ExitsAndOption7DoesNotExit() {
        // Meniu rašo "7 - return to main menu", bet ciklas baigiasi tik ties 6 (1 ND rasta klaida).
        String out = run("7", "6");

        assertEquals(2, count(out, "7 - return to main menu"));
    }

    @Test
    void menu_unknownCommand_printsEmptyLineAndContinues() {
        String out = run("42", "6");

        assertEquals(2, count(out, "Choose and option:"));
    }
}
