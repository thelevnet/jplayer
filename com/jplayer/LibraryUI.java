package com.jplayer;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

public class LibraryUI implements AppScreen {
    private final JPanel mainPanel = new JPanel(new BorderLayout());
    private final JPanel listContainer = new JPanel();
    private final MusicUI musicUI;
    private final String[][] playlist;
    private boolean miniIsPlaying = false;

    private final JPanel miniPlayer = new JPanel(new BorderLayout(20, 0));
    private final JLabel miniTitle = new JLabel();
    private final JLabel miniArtist = new JLabel();
    private final JLabel miniIconLabel = new JLabel();
    private final JButton miniPlayButton = new JButton();

    private JButton homeBtn;
    private JButton libBtn;

    public LibraryUI(String[][] playlist, MusicUI musicUI) {
        this.playlist = playlist;
        this.musicUI = musicUI;

        mainPanel.setBackground(new Color(18, 18, 18));

        // Локализация заголовка окна
        String headerText = Main.appLocale.equals("ja") ? "歌" : "Songs";
        JLabel title = new JLabel(headerText);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        mainPanel.add(title, BorderLayout.NORTH);

        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(new Color(18, 18, 18));

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getViewport().setBackground(new Color(18, 18, 18));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        for (int i = 0; i < playlist.length; i++) {
            listContainer.add(createSongRow(playlist[i], i));
        }

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(createMiniPlayer(), BorderLayout.NORTH);
        bottomContainer.add(createBottomNavBar(), BorderLayout.SOUTH);

        mainPanel.add(bottomContainer, BorderLayout.SOUTH);

        updateMiniPlayer();
    }

    private JPanel createSongRow(String[] songData, int index) {
        JPanel item = new JPanel(new BorderLayout(20, 0));
        item.setMaximumSize(new Dimension(540, 95));
        item.setBackground(new Color(18, 18, 18));
        item.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Main.currentSongIndex = index;
                musicUI.changeSong(songData[0], songData[1], songData[2]);
                Main.playSongFromLibrary(songData[3]);
                musicUI.musicButtonPause.setIcon(new FlatSVGIcon("res/pause.svg", 80, 80, Main.class.getClassLoader()));
                miniIsPlaying = true;
                updateMiniPlayer();
            }
        });

        File coverFile = new File(Main.COVERS_DIR, songData[2]);
        ImageIcon icon = coverFile.exists() ? new ImageIcon(coverFile.getAbsolutePath()) : new ImageIcon();
        JLabel iconLabel = new JLabel(getRoundedIcon(icon, 75, 75, 12));
        item.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setBackground(new Color(18, 18, 18));
        textPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JLabel titleLbl = new JLabel(songData[0]);
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel artistLbl = new JLabel(songData[1]);
        artistLbl.setForeground(new Color(170, 170, 170));
        artistLbl.setFont(new Font("SansSerif", Font.PLAIN, 15));

        textPanel.add(titleLbl);
        textPanel.add(artistLbl);
        item.add(textPanel, BorderLayout.CENTER);

        return item;
    }

    private JPanel createMiniPlayer() {
        miniPlayer.setBackground(new Color(35, 35, 35));
        miniPlayer.setPreferredSize(new Dimension(540, 85));
        miniPlayer.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        miniPlayer.setCursor(new Cursor(Cursor.HAND_CURSOR));

        miniPlayer.add(miniIconLabel, BorderLayout.WEST);

        JPanel miniTextPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        miniTextPanel.setBackground(new Color(35, 35, 35));
        miniTextPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));

        miniTitle.setForeground(Color.WHITE);
        miniTitle.setFont(new Font("SansSerif", Font.BOLD, 16));

        miniArtist.setForeground(new Color(180, 180, 180));
        miniArtist.setFont(new Font("SansSerif", Font.PLAIN, 13));

        miniTextPanel.add(miniTitle);
        miniTextPanel.add(miniArtist);
        miniPlayer.add(miniTextPanel, BorderLayout.CENTER);

        miniPlayButton.setBorderPainted(false);
        miniPlayButton.setContentAreaFilled(false);
        miniPlayButton.setFocusPainted(false);
        miniPlayButton.addActionListener(e -> {
            musicUI.musicButtonPause.doClick();
            miniIsPlaying = Main.playing.get();
            SwingUtilities.invokeLater(this::updateMiniPlayer);
        });
        miniPlayer.add(miniPlayButton, BorderLayout.EAST);

        miniPlayer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getSource() != miniPlayButton) {
                    ScreenManager.switchTo("MUSIC_PLAYER");
                }
            }
        });

        return miniPlayer;
    }

    private JPanel createBottomNavBar() {
        JPanel navBar = new JPanel(new GridLayout(1, 2));
        navBar.setBackground(new Color(18, 18, 18));
        navBar.setPreferredSize(new Dimension(540, 70));
        navBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(45, 45, 45)));

        // Локализация кнопок меню снизу
        String homeText = Main.appLocale.equals("ja") ? "ホーム" : "Home";
        String libText = Main.appLocale.equals("ja") ? "ライブラリ" : "Library";

        homeBtn = createNavButton(homeText, "res/home.svg");
        homeBtn.addActionListener(e -> {
            ScreenManager.switchTo("HOME");
        });

        libBtn = createNavButton(libText, "res/libraryActive.svg");
        libBtn.setForeground(Color.WHITE);

        navBar.add(homeBtn);
        navBar.add(libBtn);

        return navBar;
    }

    public void setNavActive(boolean libraryActive) {
        homeBtn.setIcon(new FlatSVGIcon(libraryActive ? "res/home.svg" : "res/homeActive.svg", 28, 28));
        homeBtn.setForeground(libraryActive ? Color.GRAY : Color.WHITE);
        libBtn.setIcon(new FlatSVGIcon(libraryActive ? "res/libraryActive.svg" : "res/library.svg", 28, 28));
        libBtn.setForeground(libraryActive ? Color.WHITE : Color.GRAY);
    }

    private JButton createNavButton(String text, String iconPath) {
        JButton btn = new JButton(text);
        try {
            btn.setIcon(new FlatSVGIcon(iconPath, 28, 28));
        } catch (Exception ignored) {}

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

    public void updateMiniPlayer() {
        if (playlist == null || playlist.length == 0) return;

        String[] currentSong = playlist[Main.currentSongIndex];
        miniTitle.setText(currentSong[0]);
        miniArtist.setText(currentSong[1]);

        File coverFile = new File(Main.COVERS_DIR, currentSong[2]);
        ImageIcon icon = coverFile.exists() ? new ImageIcon(coverFile.getAbsolutePath()) : new ImageIcon();
        miniIconLabel.setIcon(new ImageIcon(getRoundedIcon(icon, 60, 60, 10).getImage()));

        miniPlayButton.setIcon(new FlatSVGIcon(
                miniIsPlaying ? "res/pause.svg" : "res/play.svg", 40, 40));
    }

    private ImageIcon getRoundedIcon(ImageIcon icon, int w, int h, int radius) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, radius, radius));
        g2.setComposite(AlphaComposite.SrcIn);
        g2.drawImage(icon.getImage(), 0, 0, w, h, null);
        g2.dispose();
        return new ImageIcon(img);
    }

    @Override
    public JPanel getContentPanel() {
        return mainPanel;
    }
}