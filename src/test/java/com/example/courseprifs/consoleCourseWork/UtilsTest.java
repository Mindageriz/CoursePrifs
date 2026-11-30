package com.example.courseprifs.consoleCourseWork;

import com.example.courseprifs.model.BasicUser;
import com.example.courseprifs.model.Cuisine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Utils rašo / skaito "database.txt" darbiniame kataloge.
 * Surefire darbinis katalogas = target/test-work, todėl tikras projekto failas neliečiamas.
 *
 * Pastaba: readBoltFromFile() neuždaro srauto (1 ND radinys P4), todėl Windows sistemoje failas lieka
 * užrakintas ir jo ištrinti nepavyksta. Dėl to "failo nėra" testas vykdomas pirmas.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UtilsTest {

    private final File db = new File("database.txt");

    @BeforeEach
    void checkWorkingDirectory() {
        assertTrue(new File("").getAbsolutePath().replace('\\', '/').endsWith("target/test-work"),
                "testai turi veikti target/test-work kataloge");
    }

    @Test
    @Order(1)
    void read_missingFile_returnsNull() {
        db.delete();
        assertFalse(db.exists());

        assertNull(Utils.readBoltFromFile());
    }

    @Test
    @Order(2)
    void writeThenRead_roundTripsBolt() {
        Bolt bolt = new Bolt();
        bolt.getAllSystemUsers().add(new BasicUser("ana", "pw", "Ana", "A", "1", "Vilnius"));
        bolt.getAllCuisines().add(new Cuisine("Pica", new ArrayList<>(List.of("suris")), 10.0, false, false));

        Utils.writeBoltToFile(bolt);
        Bolt read = Utils.readBoltFromFile();

        assertTrue(db.length() > 0);
        assertNotNull(read);
        assertEquals("ana", read.getAllSystemUsers().get(0).getLogin());
        assertEquals("Vilnius", ((BasicUser) read.getAllSystemUsers().get(0)).getAddress());
        assertEquals("Pica", read.getAllCuisines().get(0).getName());
        assertTrue(read.getAllOrders().isEmpty());
    }

    @Test
    @Order(5)
    void read_releasesFile_soItCanBeDeletedImmediately() {
        // Naujas testas po pertvarkymo (P4): prieš pertvarkymą failas likdavo užrakintas ir delete() grąžindavo false.
        Utils.writeBoltToFile(new Bolt());
        assertNotNull(Utils.readBoltFromFile());

        assertTrue(db.delete());
    }

    @Test
    @Order(4)
    void boltSerialVersionUid_staysTheSame() {
        // Pertvarkant Bolt (pvz. pridedant metodus) automatiškai apskaičiuotas serialVersionUID pasikeistų
        // ir anksčiau išsaugotas database.txt nebebūtų nuskaitomas. Ši reikšmė apskaičiuota "serialver" įrankiu.
        assertEquals(3506173850178367898L, java.io.ObjectStreamClass.lookup(Bolt.class).getSerialVersionUID());
    }

    @Test
    @Order(3)
    void writeTwice_secondWriteOverwritesFirst() {
        Bolt first = new Bolt();
        first.getAllCuisines().add(new Cuisine("A", new ArrayList<>(), 1.0, false, false));
        Utils.writeBoltToFile(first);

        Utils.writeBoltToFile(new Bolt());

        assertTrue(Utils.readBoltFromFile().getAllCuisines().isEmpty());
    }
}
