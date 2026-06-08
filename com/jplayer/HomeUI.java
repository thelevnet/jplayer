package com.jplayer;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import javax.swing.*;
import java.awt.*;

public class HomeUI implements AppScreen {
    private final JPanel mainPanel = new JPanel(new BorderLayout());
    private final MusicUI musicUI;
    private final String[][] playlist;

    private JButton homeBtn;
    private JButton libBtn;

    public HomeUI(String[][] playlist, MusicUI musicUI) {
        this.playlist = playlist;
        this.musicUI = musicUI;

        mainPanel.setBackground(new Color(18, 18, 18));
        mainPanel.add(buildCenterGreeting(), BorderLayout.CENTER);
        mainPanel.add(createBottomNavBar(), BorderLayout.SOUTH);
    }

    private JPanel buildCenterGreeting() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(18, 18, 18));

        String greetingText = Main.appCustomText;
        if (greetingText.isEmpty()) {
            greetingText = Main.appLocale.equals("ja") ? "こんにちは、礼冬" : "Hello, Refu";
        }

        JLabel greeting = new JLabel(greetingText);
        greeting.setFont(new Font("SansSerif", Font.BOLD, 36));
        greeting.setForeground(Color.WHITE);

        centerPanel.add(greeting);
        return centerPanel;
    }

    private JPanel createBottomNavBar() {
        JPanel navBar = new JPanel(new GridLayout(1, 2));
        navBar.setBackground(new Color(18, 18, 18));
        navBar.setPreferredSize(new Dimension(540, 70));
        navBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(45, 45, 45)));

        String homeText = Main.appLocale.equals("ja") ? "ホーム" : "Home";
        String libText = Main.appLocale.equals("ja") ? "ライブラリ" : "Library";

        homeBtn = createNavButton(homeText, "res/homeActive.svg");
        homeBtn.setForeground(Color.WHITE);

        libBtn = createNavButton(libText, "res/library.svg");
        libBtn.addActionListener(e -> ScreenManager.switchTo("LIBRARY"));

        navBar.add(homeBtn);
        navBar.add(libBtn);

        return navBar;
    }

    public void setNavActive(boolean homeActive) {
        homeBtn.setIcon(new FlatSVGIcon(homeActive ? "res/homeActive.svg" : "res/home.svg", 28, 28));
        homeBtn.setForeground(homeActive ? Color.WHITE : Color.GRAY);
        libBtn.setIcon(new FlatSVGIcon(homeActive ? "res/library.svg" : "res/libraryActive.svg", 28, 28));
        libBtn.setForeground(homeActive ? Color.GRAY : Color.WHITE);
    }

    private JButton createNavButton(String text, String iconPath) {
        JButton btn = new JButton(text);
        try { btn.setIcon(new FlatSVGIcon(iconPath, 28, 28)); } catch (Exception ignored) {}
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(Color.GRAY);
        btn.setBackground(new Color(18, 18, 18));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    public JPanel getContentPanel() {
        return mainPanel;
    }
}