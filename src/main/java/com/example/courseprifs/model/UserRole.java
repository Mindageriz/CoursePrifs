package com.example.courseprifs.model;

/**
 * Prisijungusio naudotojo rolė. Anksčiau rolė buvo nustatoma instanceof grandinėmis daugelyje
 * MainForm vietų (1 ND kodo peržiūra); dabar – vienoje vietoje.
 */
public enum UserRole {
    /** Paprastas User (ne BasicUser) – administratorius. */
    ADMIN,
    /** BasicUser – užsakovas. */
    CLIENT,
    DRIVER,
    RESTAURANT,
    /** Niekas neprisijungęs. */
    NONE;

    public static UserRole of(User user) {
        if (user instanceof Restaurant) {
            return RESTAURANT;
        }
        if (user instanceof Driver) {
            return DRIVER;
        }
        if (user instanceof BasicUser) {
            return CLIENT;
        }
        return user == null ? NONE : ADMIN;
    }

    /** Gali pirkti (turi "savo" užsakymus kaip pirkėjas). Restoranas – ne pirkėjas. */
    public boolean isBuyer() {
        return this == CLIENT || this == DRIVER;
    }

    /** Naudotojas yra BasicUser ar jo poklasis (CLIENT, DRIVER, RESTAURANT). */
    public boolean isBasicUser() {
        return this == CLIENT || this == DRIVER || this == RESTAURANT;
    }
}
