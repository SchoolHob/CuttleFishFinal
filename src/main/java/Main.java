

import apps.Launcher;
import apps.mancala.Mancala;
import apps.othello.Othello;

import java.util.logging.Logger;

public class Main {
    static Logger logger = Logger.getLogger(Main.class.getName());

    void main() {
        System.setProperty(
                "java.util.logging.SimpleFormatter.format",
                "[%4$s] %5$s%n"
        );

        Launcher.launchGame(new Othello());
        //Launcher.launchGame(new Mancala());
        //Launcher.launchGame(new Checkers());
    }
}