package com.truckmanagement;

import com.truckmanagement.app.ConsoleDemo;
import com.truckmanagement.app.FleetApp;
import javafx.application.Application;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Point d'entrée : le scénario du sujet s'affiche d'abord en console (base jetable en mémoire),
 * puis l'interface JavaFX s'ouvre sur la vraie base. Avec « --cli », seule la console tourne.
 * Cette classe n'étend pas Application pour que le lancement marche aussi sans module-info.
 */
public class Main {

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8)); // accents lisibles sous Windows
        new ConsoleDemo().run();
        if (args.length == 0 || !args[0].equals("--cli")) {
            Application.launch(FleetApp.class, args);
        }
    }
}