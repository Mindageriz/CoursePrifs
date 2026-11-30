package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Driver;
import com.example.courseprifs.model.Restaurant;
import com.example.courseprifs.model.User;
import com.example.courseprifs.model.VehicleType;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Scanner;
import java.util.function.Function;

/** Naudotojų meniu. Anksčiau – MenuControl.generateUserMenu (CC 23, kognityvinis 50). */
class UserMenu extends ConsoleMenu {

    private static final String MENU = """
            Choose and option:
            1 - create user
            2 - view all users
            3 - view user
            4 - update user
            5 - delete user
            6 - return to main menu
            """;

    private static final String TYPE_MENU = """
            Choose a user type:
            U  - User
            BU - Basic User
            D  - Driver
            R  - Restaurant
            """;

    private static final String BASIC_FIELDS = "login;password;name;surname;phoneNumber;address";
    private static final String DRIVER_FIELDS = BASIC_FIELDS + ";licence;bDate;vehicle(CAR,SCOOTER,BIKE,BY_FOOT)";

    /**
     * Kuriamo naudotojo tipas: kodas, užklausos tekstas ir kūrimo funkcija vienoje vietoje.
     * Naujas tipas pridedamas nauja konstanta, nekeičiant meniu logikos (Open/Closed).
     */
    private enum NewUserType {
        U("Enter User data (User class): login;password;name;surname;phoneNumber",
                f -> new User(f[0], f[1], f[2], f[3], f[4])),
        BU("Enter Basic User data (BasicUser class): " + BASIC_FIELDS,
                f -> new BasicUser(f[0], f[1], f[2], f[3], f[4], f[5])),
        D("Enter Driver data (Driver class): " + DRIVER_FIELDS,
                f -> new Driver(f[0], f[1], f[2], f[3], f[4], f[5], f[6], LocalDate.parse(f[7]), VehicleType.valueOf(f[8]))),
        R("Enter Restaurant data (Restaurant class): " + BASIC_FIELDS,
                f -> new Restaurant(f[0], f[1], f[2], f[3], f[4], f[5]));

        private final String prompt;
        private final Function<String[], User> factory;

        NewUserType(String prompt, Function<String[], User> factory) {
            this.prompt = prompt;
            this.factory = factory;
        }
    }

    UserMenu(Scanner scanner, Bolt bolt) {
        super(scanner, bolt);
    }

    @Override
    protected String menuText() {
        return MENU;
    }

    @Override
    protected int exitCommand() {
        return 6;
    }

    @Override
    protected void handle(int cmd) {
        switch (cmd) {
            case 1 -> createUser();
            case 2 -> printAll(bolt.getAllSystemUsers());
            case 3 -> printAll(bolt.findUsersByLogin(ask("enter login")));
            case 4 -> bolt.findUsersByLogin(ask("enter login")).forEach(this::updateUser);
            case 5 -> removeOrReport(bolt.getAllSystemUsers(), bolt.findUserByLogin(ask("enter login")),
                    "user removed", "no such user");
            case 6 -> { }
            default -> print("");
        }
    }

    private void createUser() {
        String code = ask(TYPE_MENU);
        Arrays.stream(NewUserType.values())
                .filter(type -> type.name().equals(code))
                .findFirst()
                .ifPresent(type -> bolt.getAllSystemUsers().add(type.factory.apply(askFields(type.prompt))));
    }

    /** Paprastas User (administratorius) neredaguojamas – tik atspausdinamas, kaip ir anksčiau. */
    private void updateUser(User user) {
        print(user);
        if (!(user instanceof BasicUser basicUser)) {
            return;
        }
        String[] f = askFields("Enter new data for: " + (user instanceof Driver ? DRIVER_FIELDS : BASIC_FIELDS));
        user.setLogin(f[0]);
        user.setPassword(f[1]);
        user.setName(f[2]);
        user.setSurname(f[3]);
        user.setPhoneNumber(f[4]);
        basicUser.setAddress(f[5]);
        if (user instanceof Driver driver) {
            driver.setLicence(f[6]);
            driver.setBDate(LocalDate.parse(f[7]));
            driver.setVehicleType(VehicleType.valueOf(f[8]));
        }
    }
}
