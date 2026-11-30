package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.count;
import static com.example.courseprifs.consoleCourseWork.ConsoleTestSupport.runMenu;
import static org.junit.jupiter.api.Assertions.*;

/** Charakterizaciniai testai MenuControl.generateUserMenu (CC 23, kognityvinis 50). */
class UserMenuTest {

    private Bolt bolt;

    @BeforeEach
    void setUp() {
        bolt = new Bolt();
    }

    private String run(String... lines) {
        return runMenu(MenuControl::generateUserMenu, bolt, lines);
    }

    @Test
    void createPlainUser() {
        run("1", "U", "jonas;pw;Jonas;Jonaitis;861", "6");

        User u = bolt.getAllSystemUsers().get(0);
        assertEquals(User.class, u.getClass());
        assertEquals("jonas", u.getLogin());
        assertEquals("pw", u.getPassword());
        assertEquals("Jonas", u.getName());
        assertEquals("Jonaitis", u.getSurname());
        assertEquals("861", u.getPhoneNumber());
    }

    @Test
    void createBasicUser() {
        run("1", "BU", "bu;pw;Bu;Bus;862;Vilnius", "6");

        BasicUser u = (BasicUser) bolt.getAllSystemUsers().get(0);
        assertEquals(BasicUser.class, u.getClass());
        assertEquals("bu", u.getLogin());
        assertEquals("Vilnius", u.getAddress());
    }

    @Test
    void createDriver() {
        run("1", "D", "dr;pw;Dr;Drs;863;Kaunas;LT-123;1990-05-17;SCOOTER", "6");

        Driver d = (Driver) bolt.getAllSystemUsers().get(0);
        assertEquals("dr", d.getLogin());
        assertEquals("Kaunas", d.getAddress());
        assertEquals("LT-123", d.getLicence());
        assertEquals(LocalDate.of(1990, 5, 17), d.getBDate());
        assertEquals(VehicleType.SCOOTER, d.getVehicleType());
    }

    @Test
    void createRestaurant() {
        run("1", "R", "re;pw;Re;UAB;864;Klaipeda", "6");

        Restaurant r = (Restaurant) bolt.getAllSystemUsers().get(0);
        assertEquals("re", r.getLogin());
        assertEquals("Klaipeda", r.getAddress());
    }

    @Test
    void createWithUnknownType_addsNothing() {
        run("1", "X", "6");

        assertTrue(bolt.getAllSystemUsers().isEmpty());
    }

    @Test
    void viewAll_printsEveryUser() {
        User a = new User("a", "p", "A", "A", "1");
        User b = new User("b", "p", "B", "B", "2");
        bolt.getAllSystemUsers().add(a);
        bolt.getAllSystemUsers().add(b);

        String out = run("2", "6");

        assertTrue(out.contains(a.toString()));
        assertTrue(out.contains(b.toString()));
    }

    @Test
    void viewByLogin_printsOnlyThatUser() {
        User a = new User("a", "p", "Aaa", "A", "1");
        User b = new User("b", "p", "Bbb", "B", "2");
        bolt.getAllSystemUsers().add(a);
        bolt.getAllSystemUsers().add(b);

        String out = run("3", "b", "6");

        assertTrue(out.contains("name='Bbb'"));
        assertFalse(out.contains("name='Aaa'"));
    }

    @Test
    void updateDriver_updatesAllNineFields() {
        Driver d = new Driver("dr", "pw", "Dr", "Drs", "863", "Kaunas", "LT-1", LocalDate.of(1990, 1, 1), VehicleType.CAR);
        bolt.getAllSystemUsers().add(d);

        String out = run("4", "dr", "dr2;pw2;N;S;999;Vilnius;LT-2;2000-02-29;BIKE", "6");

        assertTrue(out.contains("licence;bDate;vehicle"));
        assertEquals("dr2", d.getLogin());
        assertEquals("pw2", d.getPassword());
        assertEquals("N", d.getName());
        assertEquals("S", d.getSurname());
        assertEquals("999", d.getPhoneNumber());
        assertEquals("Vilnius", d.getAddress());
        assertEquals("LT-2", d.getLicence());
        assertEquals(LocalDate.of(2000, 2, 29), d.getBDate());
        assertEquals(VehicleType.BIKE, d.getVehicleType());
    }

    @Test
    void updateRestaurant_updatesBaseFieldsAndAddress() {
        Restaurant r = new Restaurant("re", "pw", "Re", "UAB", "864", "Klaipeda");
        bolt.getAllSystemUsers().add(r);

        run("4", "re", "re2;pw2;N;S;1;Siauliai", "6");

        assertEquals("re2", r.getLogin());
        assertEquals("pw2", r.getPassword());
        assertEquals("Siauliai", r.getAddress());
    }

    @Test
    void updateBasicUser_updatesBaseFieldsAndAddress() {
        BasicUser b = new BasicUser("bu", "pw", "Bu", "Bus", "862", "Vilnius");
        bolt.getAllSystemUsers().add(b);

        run("4", "bu", "bu2;pw2;N;S;2;Alytus", "6");

        assertEquals("bu2", b.getLogin());
        assertEquals("N", b.getName());
        assertEquals("S", b.getSurname());
        assertEquals("2", b.getPhoneNumber());
        assertEquals("Alytus", b.getAddress());
    }

    @Test
    void updatePlainUser_onlyPrintsUserAndDoesNotAskForData() {
        User u = new User("adm", "pw", "Adm", "A", "1");
        bolt.getAllSystemUsers().add(u);

        String out = run("4", "adm", "6");

        assertTrue(out.contains(u.toString()));
        assertFalse(out.contains("Enter new data for"));
        assertEquals("adm", u.getLogin());
    }

    @Test
    void delete_existing_removesUser() {
        bolt.getAllSystemUsers().add(new User("a", "p", "A", "A", "1"));

        String out = run("5", "a", "6");

        assertTrue(bolt.getAllSystemUsers().isEmpty());
        assertTrue(out.contains("user removed"));
    }

    @Test
    void delete_missing_reportsNoSuchUser() {
        String out = run("5", "a", "6");

        assertTrue(out.contains("no such user"));
    }

    @Test
    void unknownCommand_continuesUntil6() {
        String out = run("9", "6");

        assertEquals(2, count(out, "6 - return to main menu"));
    }
}
