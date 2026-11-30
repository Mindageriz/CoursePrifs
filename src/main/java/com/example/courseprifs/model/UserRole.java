package com.example.courseprifs.model;

public enum UserRole {
    ADMIN,
    CLIENT,
    DRIVER,
    RESTAURANT,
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

    public boolean isBuyer() {
        return this == CLIENT || this == DRIVER;
    }

    public boolean isBasicUser() {
        return this == CLIENT || this == DRIVER || this == RESTAURANT;
    }
}
