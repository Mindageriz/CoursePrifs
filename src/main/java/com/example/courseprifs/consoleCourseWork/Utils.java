package com.example.courseprifs.consoleCourseWork;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Konsolinės versijos duomenų išsaugojimas į failą.
 * Pertvarkyta: try-with-resources visada uždaro srautus (1 ND radinys P4 – readBoltFromFile neuždarydavo failo);
 * pašalintas niekur nenaudojamas writeUserToFile (jis neišvalydavo buferio, todėl o.txt likdavo tuščias).
 */
public final class Utils {

    private static final String DATABASE_FILE = "database.txt";

    private Utils() {
    }

    public static void writeBoltToFile(Bolt bolt) {
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(DATABASE_FILE)))) {
            out.writeObject(bolt);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Bolt readBoltFromFile() {
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(DATABASE_FILE)))) {
            return (Bolt) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
