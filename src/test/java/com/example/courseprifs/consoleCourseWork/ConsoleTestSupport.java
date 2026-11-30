package com.example.courseprifs.consoleCourseWork;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.function.BiConsumer;

/**
 * Pagalbinė klasė konsolinio meniu testams: paduoda įvestį per Scanner ir sugauna System.out išvestį.
 */
final class ConsoleTestSupport {

    private ConsoleTestSupport() {
    }

    /** Paleidžia meniu su nurodytomis įvesties eilutėmis ir grąžina viską, kas buvo atspausdinta. */
    static String runMenu(BiConsumer<Scanner, Bolt> menu, Bolt bolt, String... lines) {
        String input = String.join("\n", lines) + "\n";
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            menu.accept(new Scanner(input), bolt);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /** Kiek kartų tekstas pasikartoja išvestyje. */
    static int count(String output, String fragment) {
        int n = 0;
        int i = output.indexOf(fragment);
        while (i >= 0) {
            n++;
            i = output.indexOf(fragment, i + fragment.length());
        }
        return n;
    }
}
