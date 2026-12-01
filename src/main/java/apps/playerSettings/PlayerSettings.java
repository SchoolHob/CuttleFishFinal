package apps.playerSettings;

import Styles.Style;
import apps.IApp;
import apps.Launcher;
import game.GameLibrary;
import game.GamePanel;
import game.Player;
import input.Clickable;
import primitive.Drawable;
import primitive.Rectangle;
import primitive.StyledRectangle;
import primitive.Text;
import vector.Vector2;
import vector.Vector3;

import javax.swing.*;
import java.awt.*;

public class PlayerSettings implements IApp, Drawable, Clickable {
    private static final Style SETTINGS_STYLE = Style.builder()
            .fill(new Color(31, 40, 30))
            .outline(new Color(200, 220, 212))
            .build();
    private static final Style BUTTON_STYLE = Style.builder()
            .fill(new Color(60, 90, 75))
            .outline(new Color(158, 229, 149))
            .build();

    private static final int PANEL_SIZE = 600;
    private static final int FIELD_WIDTH = 240;
    private static final int FIELD_HEIGHT = 32;
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 50;

    private final GamePanel gamePanel = new GamePanel(PANEL_SIZE, PANEL_SIZE, SETTINGS_STYLE);

    private final JTextField playerOneField;
    private final JTextField playerTwoField;
    private final StyledRectangle confirmButton;
    private final Text confirmLabel;

    public PlayerSettings() {
        GameLibrary library = GameLibrary.getInstance();
        double fieldX = (PANEL_SIZE - FIELD_WIDTH) / 2.0;

        Text title = new Text("Player Settings", Vector2.at(200, 100), 30, SETTINGS_STYLE.getOutline());
        Text playerOneLabel = new Text("Player 1", Vector2.at(fieldX, 175), 18, SETTINGS_STYLE.getOutline());
        Text playerTwoLabel = new Text("Player 2", Vector2.at(fieldX, 275), 18, SETTINGS_STYLE.getOutline());

        gamePanel.setLayout(null); // for absolute positioning
        playerOneField = createField(library.getPlayerOne().getName(), fieldX, 185);
        playerTwoField = createField(library.getPlayerTwo().getName(), fieldX, 285);
        gamePanel.add(playerOneField);
        gamePanel.add(playerTwoField);

        double buttonX = (PANEL_SIZE - BUTTON_WIDTH) / 2.0;
        double buttonY = 380;
        confirmButton = new Rectangle(Vector3.at(buttonX, buttonY), BUTTON_WIDTH, BUTTON_HEIGHT)
                .getStyledRectangle(BUTTON_STYLE);
        confirmLabel = new Text("Confirm", Vector2.at(buttonX + 60, buttonY + BUTTON_HEIGHT / 2.0 + 6),
                18, BUTTON_STYLE.getOutline());

        gamePanel.include(title, playerOneLabel, playerTwoLabel, this); // the settings screen draws the button
    }

    private JTextField createField(String text, double x, double y) {
        JTextField field = new JTextField(text);
        field.setBounds((int) x, (int) y, FIELD_WIDTH, FIELD_HEIGHT);
        return field;
    }

    @Override
    public void onClick(float mouseX, float mouseY) {
        if (confirmButton.contains(mouseX, mouseY)) {
            confirm();
        }
    }

    private void confirm() {
        GameLibrary library = GameLibrary.getInstance();
        Player oldOne = library.getPlayerOne();
        Player oldTwo = library.getPlayerTwo();

        //Keep each player's existing style and apply the new name
        library.setPlayerOne(new Player(nameOrDefault(playerOneField, oldOne), oldOne.getStyle()));
        library.setPlayerTwo(new Player(nameOrDefault(playerTwoField, oldTwo), oldTwo.getStyle()));
        Launcher.launchGame(GameLibrary.getInstance().getMenu());
    }

    private String nameOrDefault(JTextField field, Player fallback) {
        String name = field.getText().trim();
        return name.isEmpty() ? fallback.getName() : name;
    }

    @Override
    public void draw(Graphics g) {
        confirmButton.draw(g);
        confirmLabel.draw(g);
    }

    @Override
    public void update() {

    }

    @Override
    public JPanel getJPanel() {
        return gamePanel;
    }
}
