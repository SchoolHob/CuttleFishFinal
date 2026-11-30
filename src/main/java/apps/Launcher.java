package apps;

import input.MouseHandler;
import vector.IntVector2;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class Launcher {
    private static List<JFrame> windows = new ArrayList<>();
    static final IntVector2 WINDOW_SIZE = new IntVector2(800, 600);
    private static Menu menu;


    public static void launchMenu() {
        menu = new Menu();
        launchGame(menu);
    }
    public static void launchGame(IApp game) {
        openGameWindow(game);

        Timer timer = new Timer(10, event -> {
            game.draw();
            game.update();
        });

        timer.start();
    }

    public static JFrame openGameWindow(IApp game, int width, int height) {
        JFrame window = new JFrame("Cuttlefish Games");
        window.setSize(width, height);
        window.setLocationRelativeTo(null); // center on screen
        window.setVisible(true);
        //    window.add(new JLabel(new ImageIcon("src/main/resources/wall.jpeg")));
        if (game instanceof Menu) {
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        } else {
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    windows.remove(window);
                    launchMenu();
                }
            });
        }
        //    window.pack();
        window.add(game.getJPanel());
        window.setVisible(true);

        // remove panel's clickables when window is closed
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MouseHandler.getInstance().clearClickables(game.getJPanel());
            }

            @Override
            public void windowClosed(WindowEvent e) {
                MouseHandler.getInstance().clearClickables(game.getJPanel());
            }
        });

        // clear all windows
        for (JFrame frame : windows) {
            frame.dispose();
        }
        windows.clear();

        windows.add(window);
        return window;
    }

    public static JFrame openGameWindow(IApp game) {
        return openGameWindow(game, WINDOW_SIZE.x, WINDOW_SIZE.y);
    }

    public static void closeAll() {
        for (JFrame window : windows) {
            window.dispose();
        }
        windows.clear();
    }

    public static int getWindowCount() {
       return windows.size();
    }
}
