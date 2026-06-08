package com.jplayer;

import javax.swing.*;
import java.awt.*;

public class ScreenManager {
    private static JFrame frame;
    private static JPanel cardPanel;
    private static CardLayout cardLayout;

    public static void initialize(JFrame appFrame) {
        frame = appFrame;
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        frame.setLayout(new BorderLayout());
        frame.add(cardPanel, BorderLayout.CENTER);
    }

    public static void registerScreen(String name, AppScreen screen) {
        cardPanel.add(screen.getContentPanel(), name);
    }

    public static void switchTo(String name) {
        cardLayout.show(cardPanel, name);
    }
}
