package com.jplayer;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.ui.FlatSliderUI;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;

public class MusicUI implements AppScreen {
    private final JPanel musicPanel = new JPanel(new GridBagLayout()) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (blurredBackgroundImg != null) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int panelWidth = getWidth();
                int panelHeight = getHeight();
                int imgWidth = blurredBackgroundImg.getWidth();
                int imgHeight = blurredBackgroundImg.getHeight();

                double scaleX = (double) panelWidth / imgWidth;
                double scaleY = (double) panelHeight / imgHeight;
                double scale = Math.max(scaleX, scaleY);

                int newWidth = (int) (imgWidth * scale);
                int newHeight = (int) (imgHeight * scale);

                int x = (panelWidth - newWidth) / 2;
                int y = (panelHeight - newHeight) / 2;

                g2d.drawImage(blurredBackgroundImg, x, y, newWidth, newHeight, null);

                g2d.setColor(new Color(0, 0, 0, 125));
                g2d.fillRect(0, 0, panelWidth, panelHeight);
                g2d.dispose();
            }
        }
    };

    private BufferedImage blurredBackgroundImg = null;

    public final JButton backButton = createTransparentButton("res/burger.svg", 24);
    public final JButton moreButton = createTransparentButton("res/more.svg", 24);
    public final JLabel musicCover = new JLabel("");
    public final JLabel musicName = new JLabel("No Song", SwingConstants.CENTER);
    public final JLabel musicAuthor = new JLabel("Unknown Artist", SwingConstants.CENTER);
    public final JSlider timelineSlider = new JSlider(0, 100, 0);
    public final JLabel songStart = new JLabel("0:00");
    public final JLabel songEnd = new JLabel("0:00");
    public final JButton shuffleButton = createTransparentButton("res/shuffle.svg", 24);
    public final JButton musicButtonPrevious = createTransparentButton("res/prev.svg", 32);
    public final JButton musicButtonPause    = createTransparentButton("res/play.svg", 80);
    public final JButton musicButtonNext     = createTransparentButton("res/next.svg", 32);
    public final JButton repeatButton = createTransparentButton("res/repeat.svg", 24);

    public MusicUI() {
        buildUI();
    }

    @Override
    public JPanel getContentPanel() {
        return musicPanel;
    }

    private void buildUI() {
        musicPanel.setOpaque(false);

        JPanel topBarPanel = new JPanel(new GridBagLayout());
        JPanel topPanel = new JPanel(new GridBagLayout());
        JPanel timePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        JPanel timestampsPanel = new JPanel(new GridBagLayout());
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 5, 10, 0));

        topBarPanel.setOpaque(false);
        topPanel.setOpaque(false);
        timePanel.setOpaque(false);
        timestampsPanel.setOpaque(false);
        buttonsPanel.setOpaque(false);
        timelineSlider.setOpaque(false);

        timelineSlider.setFocusable(false);
        timelineSlider.setUI(new CustomSliderUI());
        timelineSlider.setPreferredSize(new Dimension(540, 50));

        songStart.setForeground(new Color(255, 255, 255, 180));
        songEnd.setForeground(new Color(255, 255, 255, 180));
        songStart.setFont(new Font("SansSerif", Font.PLAIN, 12));
        songEnd.setFont(new Font("SansSerif", Font.PLAIN, 12));

        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.gridx = 0;
        mainGbc.fill = GridBagConstraints.BOTH;
        mainGbc.weightx = 1.0;

        mainGbc.gridy = 0;
        mainGbc.weighty = 0.05;
        mainGbc.insets = new Insets(15, 25, 5, 25);
        GridBagConstraints barGbc = new GridBagConstraints();
        barGbc.weightx = 1.0;
        barGbc.anchor = GridBagConstraints.WEST;
        topBarPanel.add(backButton, barGbc);
        barGbc.anchor = GridBagConstraints.EAST;
        topBarPanel.add(moreButton, barGbc);
        musicPanel.add(topBarPanel, mainGbc);

        mainGbc.gridy = 1;
        mainGbc.weighty = 0.60;
        mainGbc.insets = new Insets(10, 25, 10, 25);
        GridBagConstraints topGbc = new GridBagConstraints();
        topGbc.gridx = 0;

        topGbc.gridy = 0;
        topGbc.fill = GridBagConstraints.CENTER;
        topGbc.insets = new Insets(0, 0, 20, 0);
        topPanel.add(musicCover, topGbc);

        topGbc.gridy = 1;
        topGbc.fill = GridBagConstraints.HORIZONTAL;
        musicName.setHorizontalAlignment(SwingConstants.LEFT);
        musicName.setFont(new Font("SansSerif", Font.BOLD, 26));
        musicName.setForeground(Color.WHITE);
        topPanel.add(musicName, topGbc);

        topGbc.gridy = 2;
        musicAuthor.setHorizontalAlignment(SwingConstants.LEFT);
        musicAuthor.setFont(new Font("SansSerif", Font.PLAIN, 16));
        musicAuthor.setForeground(new Color(255, 255, 255, 200));
        topPanel.add(musicAuthor, topGbc);
        musicPanel.add(topPanel, mainGbc);

        mainGbc.gridy = 2;
        mainGbc.weighty = 0.15;
        mainGbc.insets = new Insets(10, 30, 10, 30);
        GridBagConstraints timeGbc = new GridBagConstraints();
        timeGbc.weightx = 1.0;
        timeGbc.gridx = 0;
        timeGbc.anchor = GridBagConstraints.WEST;
        timestampsPanel.add(songStart, timeGbc);
        timeGbc.gridx = 1;
        timeGbc.anchor = GridBagConstraints.EAST;
        timestampsPanel.add(songEnd, timeGbc);
        timePanel.add(timelineSlider);
        timePanel.add(timestampsPanel);
        musicPanel.add(timePanel, mainGbc);

        mainGbc.gridy = 3;
        mainGbc.weighty = 0.20;
        mainGbc.insets = new Insets(5, 40, 25, 40);
        buttonsPanel.add(shuffleButton);
        buttonsPanel.add(musicButtonPrevious);
        buttonsPanel.add(musicButtonPause);
        buttonsPanel.add(musicButtonNext);
        buttonsPanel.add(repeatButton);
        musicPanel.add(buttonsPanel, mainGbc);
    }

    public void changeSong(String name, String artist, String iconPath) {
        musicCover.setPreferredSize(new Dimension(470, 470));
        File coverFile = new File(Main.COVERS_DIR, iconPath);

        try (FileInputStream imgStream = coverFile.exists() ? new FileInputStream(coverFile) : null) {
            if (imgStream == null) {
                throw new IllegalArgumentException("Cover file invalid or missing: " + coverFile.getAbsolutePath());
            }
            BufferedImage rawImage = ImageIO.read(imgStream);

            int minEdge = Math.min(rawImage.getWidth(), rawImage.getHeight());
            int cropX = (rawImage.getWidth() - minEdge) / 2;
            int cropY = (rawImage.getHeight() - minEdge) / 2;
            BufferedImage croppedImage = rawImage.getSubimage(cropX, cropY, minEdge, minEdge);

            BufferedImage roundedImage = new BufferedImage(470, 470, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = roundedImage.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setClip(new RoundRectangle2D.Float(0, 0, 470, 470, 35, 35));
            g2.drawImage(croppedImage, 0, 0, 470, 470, null);
            g2.dispose();
            musicCover.setIcon(new ImageIcon(roundedImage));

            int scaleDownSize = 256;
            BufferedImage vibrantSrc = new BufferedImage(scaleDownSize, scaleDownSize, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gVibrant = vibrantSrc.createGraphics();
            gVibrant.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            gVibrant.drawImage(croppedImage, 0, 0, scaleDownSize, scaleDownSize, null);

            gVibrant.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
            gVibrant.drawImage(croppedImage, 0, 0, scaleDownSize, scaleDownSize, null);
            gVibrant.dispose();

            BufferedImage blurred = vibrantSrc;
            for (int i = 0; i < 3; i++) {
                blurred = highQualityVibrantBlur(blurred, 8);
            }

            blurredBackgroundImg = blurred;
            musicPanel.repaint();
        } catch (Exception e) {
            e.printStackTrace();
            musicCover.setIcon(null);
            musicCover.setText("Image failed to load");
        }
        musicName.setText(name);
        musicAuthor.setText(artist);
    }

    private JButton createTransparentButton(String svgPath, int size) {
        JButton btn = new JButton(new FlatSVGIcon(svgPath, size, size));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusable(false);
        return btn;
    }

    private static BufferedImage highQualityVibrantBlur(BufferedImage src, int radius) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage dest = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);

        int[] inPixels = src.getRGB(0, 0, w, h, null, 0, w);
        int[] outPixels = new int[w * h];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int r = 0, g = 0, b = 0, totalWeight = 0;
                for (int dx = -radius; dx <= radius; dx++) {
                    int nx = Math.min(Math.max(x + dx, 0), w - 1);
                    int pixel = inPixels[y * w + nx];
                    int weight = radius + 1 - Math.abs(dx);

                    r += ((pixel >> 16) & 0xFF) * weight;
                    g += ((pixel >> 8) & 0xFF) * weight;
                    b += (pixel & 0xFF) * weight;
                    totalWeight += weight;
                }
                outPixels[y * w + x] = (0xFF << 24) | ((r / totalWeight) << 16) | ((g / totalWeight) << 8) | (b / totalWeight);
            }
        }

        int[] finalPixels = new int[w * h];
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int r = 0, g = 0, b = 0, totalWeight = 0;
                for (int dy = -radius; dy <= radius; dy++) {
                    int ny = Math.min(Math.max(y + dy, 0), h - 1);
                    int pixel = outPixels[ny * w + x];
                    int weight = radius + 1 - Math.abs(dy);

                    r += ((pixel >> 16) & 0xFF) * weight;
                    g += ((pixel >> 8) & 0xFF) * weight;
                    b += (pixel & 0xFF) * weight;
                    totalWeight += weight;
                }

                int finalR = r / totalWeight;
                int finalG = g / totalWeight;
                int finalB = b / totalWeight;

                finalR = Math.min(255, (int)(finalR * 1.15));
                finalG = Math.min(255, (int)(finalG * 1.15));
                finalB = Math.min(255, (int)(finalB * 1.15));

                finalPixels[y * w + x] = (0xFF << 24) | (finalR << 16) | (finalG << 8) | finalB;
            }
        }

        dest.setRGB(0, 0, w, h, finalPixels, 0, w);
        return dest;
    }

    private static class CustomSliderUI extends FlatSliderUI {
        private static final int TRACK_HEIGHT = 4;
        private static final int THUMB_WIDTH = 4;
        private static final int THUMB_HEIGHT = 18;

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = trackRect.width;
            int trackX = trackRect.x;
            int trackY = trackRect.y + (trackRect.height - TRACK_HEIGHT) / 2;
            int arc = TRACK_HEIGHT;
            int thumbX = thumbRect.x + (thumbRect.width / 2);

            g2d.setColor(new Color(240, 240, 240, 220));
            g2d.setClip(new RoundRectangle2D.Float(trackX, trackY, width, TRACK_HEIGHT, arc, arc));
            g2d.fillRect(trackX, trackY, thumbX - trackX, TRACK_HEIGHT);

            g2d.setColor(new Color(255, 255, 255, 40));
            g2d.fillRect(thumbX, trackY, (trackX + width) - thumbX, TRACK_HEIGHT);

            g2d.setClip(null);
            g2d.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
        }
    }
}