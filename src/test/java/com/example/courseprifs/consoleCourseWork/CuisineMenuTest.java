package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Cuisine;
import com.example.courseprifs.model.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.count;
import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.runMenu;
import static org.junit.jupiter.api.Assertions.*;

/** Charakterizaciniai testai MenuControl.generateCuisineMenu (CC 24, kognityvinis 63). */
class CuisineMenuTest {

    private Bolt bolt;
    private Cuisine pizza;

    @BeforeEach
    void setUp() {
        bolt = new Bolt();
        pizza = new Cuisine("Pica", new ArrayList<>(List.of("suris", "padazas")), 10.0, false, false);
    }

    private String run(String... lines) {
        return runMenu(MenuControl::generateCuisineMenu, bolt, lines);
    }

    @Test
    void create_parsesAllFields() {
        run("1", "Kebabas;mesa,svogunai;6.5;true;false", "6", "x", "y");

        Cuisine c = bolt.getAllCuisines().get(0);
        assertEquals("Kebabas", c.getName());
        assertEquals(List.of("mesa", "svogunai"), c.getIngredients());
        assertEquals(6.5, c.getPrice());
        assertTrue(c.isSpicy());
        assertFalse(c.isVegan());
    }

    @Test
    void viewAll_printsEveryCuisine() {
        Cuisine soup = new Cuisine("Sriuba", List.of("burokai"), 4.0, false, true);
        bolt.getAllCuisines().addAll(List.of(pizza, soup));

        String out = run("2", "6", "x", "y");

        assertTrue(out.contains(pizza.toString()));
        assertTrue(out.contains(soup.toString()));
    }

    @Test
    void viewByName_printsOnlyMatching() {
        Cuisine soup = new Cuisine("Sriuba", List.of("burokai"), 4.0, false, true);
        bolt.getAllCuisines().addAll(List.of(pizza, soup));

        String out = run("3", "Sriuba", "6", "x", "y");

        assertTrue(out.contains(soup.toString()));
        assertFalse(out.contains(pizza.toString()));
    }

    @Test
    void update_replacesAllFields() {
        bolt.getAllCuisines().add(pizza);

        run("4", "Pica", "Pica XL;suris,kumpis;14;true;true", "6", "x", "y");

        assertEquals("Pica XL", pizza.getName());
        assertEquals(List.of("suris", "kumpis"), pizza.getIngredients());
        assertEquals(14.0, pizza.getPrice());
        assertTrue(pizza.isSpicy());
        assertTrue(pizza.isVegan());
    }

    @Test
    void delete_existing() {
        bolt.getAllCuisines().add(pizza);

        String out = run("5", "Pica", "6", "x", "y");

        assertTrue(bolt.getAllCuisines().isEmpty());
        assertTrue(out.contains("cuisine removed"));
    }

    @Test
    void delete_missing() {
        String out = run("5", "Pica", "6", "x", "y");

        assertTrue(out.contains("no such cuisine"));
    }

    @Test
    void addToMenu_restaurantWithoutMenu_createsMenuAndAdds_thenLeavesMenu() {
        // Komanda 6 ne tik prideda patiekalą, bet ir išeina iš meniu (ciklas baigiasi ties 6).
        Restaurant r = new Restaurant("resto", "pw", "R", "UAB", "1", "Kaunas");
        bolt.getAllSystemUsers().add(r);
        bolt.getAllCuisines().add(pizza);

        String out = run("6", "resto", "Pica");

        assertEquals(List.of(pizza), r.getMenu());
        assertTrue(out.contains("Cuisine added to menu"));
        assertEquals(1, count(out, "Choose and option:"));
    }

    @Test
    void addToMenu_restaurantWithMenu_appends() {
        Cuisine soup = new Cuisine("Sriuba", List.of("burokai"), 4.0, false, true);
        Restaurant r = new Restaurant("resto", "pw", "R", "UAB", "1", "Kaunas");
        r.setMenu(new ArrayList<>(List.of(soup)));
        bolt.getAllSystemUsers().add(r);
        bolt.getAllCuisines().add(pizza);

        run("6", "resto", "Pica");

        assertEquals(List.of(soup, pizza), r.getMenu());
    }

    @Test
    void addToMenu_loginOfBasicUser_reportsNotRestaurant() {
        bolt.getAllSystemUsers().add(new BasicUser("bu", "pw", "B", "B", "1", "a"));

        String out = run("6", "bu");

        assertTrue(out.contains("Is Not a Restaurant"));
        assertTrue(out.contains("no such Restaurant"));
    }

    @Test
    void addToMenu_unknownRestaurant() {
        String out = run("6", "nera");

        assertTrue(out.contains("no such Restaurant"));
        assertFalse(out.contains("Is Not a Restaurant"));
    }

    @Test
    void addToMenu_unknownCuisine_leavesMenuUntouched() {
        Restaurant r = new Restaurant("resto", "pw", "R", "UAB", "1", "Kaunas");
        bolt.getAllSystemUsers().add(r);

        String out = run("6", "resto", "Nera");

        assertNull(r.getMenu());
        assertFalse(out.contains("Cuisine added to menu"));
    }

    @Test
    void option7_doesNotLeaveMenu_unknownCommandPrintsMenuAgain() {
        // "7 - return to main menu" neveikia: grįžtama tik per 6.
        String out = run("7", "8", "6", "nera");

        assertEquals(3, count(out, "Choose and option:"));
    }
}
