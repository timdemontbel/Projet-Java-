package javazic;

import javazic.controller.Controller;

/**
 * Point d'entrée du programme JAVAZIC.
 *
 * Compilation (depuis le dossier "Projet Java") :
 *   javac -d out src/javazic/model/*.java src/javazic/view/*.java src/javazic/controller/*.java src/javazic/Main.java
 *
 * Exécution :
 *   java -cp out javazic.Main
 */
public class Main {
    public static void main(String[] args) {
        Controller controller = new Controller();
        controller.run();
    }
}
