package input;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import vector.Vector2;
import java.util.logging.Logger;

public class MouseHandler {
    private final Map<JPanel, List<Clickable>> clickables = new HashMap<>();
    private static MouseHandler instance; // Potentionlly this could be a private static list of ClickHandlers and getInstance could return a specific instance based of "layers" so like one ClickHanlder for UI, one for gameplay, ect.
    private static final Logger logger = Logger.getLogger(MouseHandler.class.getName());
    private float mouseX, mouseY;

    private MouseHandler() {
    }

    public static MouseHandler getInstance() {
        if (instance == null) {
            instance = new MouseHandler();
        }
        return  instance;
    }

    public void addClickable(JPanel panel, Clickable clickable) {
        List<Clickable> panelClickables = clickables.computeIfAbsent(panel, p -> new ArrayList<>());
        if (!panelClickables.contains(clickable)) {
            panelClickables.add(clickable);
        }
    }

    public void removeClickable(JPanel panel, Clickable clickable) {
        List<Clickable> panelClickables = clickables.get(panel);
        if (panelClickables != null) {
            panelClickables.remove(clickable);
        }
    }

    public void clearClickables(JPanel panel) {
        clickables.remove(panel);
    }

    private void notifyClickables(JPanel panel, float mouseX, float mouseY) {
        List<Clickable> panelClickables = clickables.get(panel);
        if (panelClickables == null) {
            return;
        }
        for (Clickable clickable : new ArrayList<>(panelClickables)) {
            clickable.onClick(mouseX, mouseY);
        }
    }

    public void includePanel(JPanel panel) {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {// here
                float x = e.getX();
                float y = e.getY();

                notifyClickables(panel, x, y);
                logger.info( "Click: " + x + " " + y);
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        };

        panel.addMouseListener(mouseAdapter);
        panel.addMouseMotionListener(mouseAdapter);

    }

    public Vector2 getMousePosition() {
        return new Vector2(mouseX, mouseY);
    }
}
