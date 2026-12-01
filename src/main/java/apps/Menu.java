package apps;

import Styles.Style;
import apps.checkers.Checkers;
import apps.connectfour.ConnectFour;
import apps.mancala.Mancala;
import apps.othello.Othello;
import game.GameLibrary;
import game.GamePanel;
import input.Clickable;
import primitive.Drawable;
import primitive.Rectangle;
import primitive.Text;
import vector.Vector2;
import vector.Vector3;

import javax.swing.*;
import java.awt.*;

public class Menu implements IApp, Drawable, Clickable {
    private static final Style MENU_STYLE = Style.builder()
            .fill(new Color(30, 30, 40))
            .outline(new Color(200, 200, 220))
            .build();
    private static final Style BUTTON_STYLE = Style.builder()
            .fill(new Color(60, 60, 90))
            .outline(new Color(200, 200, 220))
            .build();

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 50;
    private static final int BUTTON_GAP = 20;

    // Same index = same button, like pitsAndStores[] and marbles[] in MancalaBoard
    private final String[] names = {"Checkers", "Connect 4", "Mancala", "Othello", "Player Config"};
    private final Runnable[] actions = {
            () -> Launcher.launchGame(GameLibrary.getInstance().getCheckers()),
            () -> Launcher.launchGame(GameLibrary.getInstance().getConnectFour()),
            () -> Launcher.launchGame(GameLibrary.getInstance().getMancala()),
            () -> Launcher.launchGame(GameLibrary.getInstance().getOthello()),
            () -> Launcher.launchGame(GameLibrary.getInstance().getPlayerSettings())
    };
    private final Rectangle[] buttons = new Rectangle[names.length];
    private final Text[] labels = new Text[names.length];

    private final GamePanel gamePanel = new GamePanel(600, 600, MENU_STYLE);

    public Menu() {
        Text title = new Text("Cuttlefish Games", new Vector2(200, 100), 30, MENU_STYLE.getOutline());

        // Stack the buttons down the middle of the panel
        for (int i = 0; i < names.length; i++) {
            double x = (600 - BUTTON_WIDTH) / 2.0;
            double y = 180 + i * (BUTTON_HEIGHT + BUTTON_GAP);

            buttons[i] = new Rectangle(Vector3.at(x, y), BUTTON_WIDTH, BUTTON_HEIGHT)
                    .getStyledRectangle(BUTTON_STYLE);
            labels[i] = new Text(names[i], Vector2.at(x + 15, y + BUTTON_HEIGHT / 2.0 + 6),
                    18, BUTTON_STYLE.getOutline());
        }

        gamePanel.include(title, this);              // the menu draws itself
    }

    @Override
    public void onClick(float mouseX, float mouseY) {
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i].contains(mouseX, mouseY)) {
                actions[i].run();                    // launch that game
                return;
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].draw(g);
            labels[i].draw(g);
        }
    }

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }

    @Override
    public void update() {}
}