package com.jplayer;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import javax.swing.*;
import java.awt.Dimension;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class Main {
    static int currentSongIndex = 0;
    private static Thread playbackThread;
    private static Process ytDlpProcess;
    private static Process ffmpegProcess;
    private static Process aplayProcess;
    private static volatile boolean isStreaming = false;

    private static volatile int totalSeconds = 0;
    private static volatile int elapsedSeconds = 0;
    private static volatile boolean userDragging = false;
    private static Timer sliderTimer;

    private static String[][] playlist;
    private static MusicUI musicScreen;
    static AtomicBoolean playing;

    public static String appLocale = "en";
    public static String appCustomText = "";

    private static final String APP_DIR = System.getProperty("user.home") + File.separator + ".jplayer";
    private static final String CACHE_DIR = APP_DIR + File.separator + "cache";
    private static final String CONFIG_FILE = APP_DIR + File.separator + "jplayer.conf";
    public static final String COVERS_DIR = APP_DIR + File.separator + "covers";

    public static void main(String[] args) throws IOException {
        FlatDarkLaf.setup();

        File cacheFolder = new File(CACHE_DIR);
        if (!cacheFolder.exists()) {
            cacheFolder.mkdirs();
        }

        File coversFolder = new File(COVERS_DIR);
        if (!coversFolder.exists()) {
            coversFolder.mkdirs();
        }

        loadAppConfiguration();

        JFrame frame = new JFrame("JPlayer");
        frame.setResizable(false);
        frame.setSize(540, 900);
        frame.setMinimumSize(new Dimension(540, 900));
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        java.io.InputStream iconStream = Main.class.getResourceAsStream("/res/icon.png");
        if (iconStream != null) {
            frame.setIconImage(javax.imageio.ImageIO.read(iconStream));
        }

        ScreenManager.initialize(frame);

        musicScreen = new MusicUI();
        HomeUI homeScreen = new HomeUI(playlist, musicScreen);
        LibraryUI libraryScreen = new LibraryUI(playlist, musicScreen);

        ScreenManager.registerScreen("HOME", homeScreen);
        ScreenManager.registerScreen("MUSIC_PLAYER", musicScreen);
        ScreenManager.registerScreen("LIBRARY", libraryScreen);

        if (playlist.length > 0) {
            musicScreen.changeSong(playlist[currentSongIndex][0], playlist[currentSongIndex][1], playlist[currentSongIndex][2]);
        }

        musicScreen.backButton.addActionListener(e -> {
            ScreenManager.switchTo("LIBRARY");
            libraryScreen.setNavActive(true);
        });

        playing = new AtomicBoolean(false);

        musicScreen.timelineSlider.addChangeListener(e -> {
            if (musicScreen.timelineSlider.getValueIsAdjusting()) {
                userDragging = true;
                musicScreen.songStart.setText(formatTime(musicScreen.timelineSlider.getValue()));
            } else if (userDragging) {
                userDragging = false;
                int seekTo = musicScreen.timelineSlider.getValue();
                elapsedSeconds = seekTo;
                if (playing.get() && playlist.length > 0) {
                    seekAudio(seekTo, playlist[currentSongIndex][3]);
                }
            }
        });

        sliderTimer = new Timer(1000, e -> {
            if (isStreaming && playing.get() && !userDragging && totalSeconds > 0) {
                elapsedSeconds++;
                if (elapsedSeconds > totalSeconds) elapsedSeconds = totalSeconds;
                SwingUtilities.invokeLater(() -> {
                    musicScreen.timelineSlider.setValue(elapsedSeconds);
                    musicScreen.songStart.setText(formatTime(elapsedSeconds));
                });
            }
        });
        sliderTimer.start();

        musicScreen.musicButtonPause.addActionListener(e -> {
            if (playlist.length == 0) return;
            if (playing.get()) {
                musicScreen.musicButtonPause.setIcon(new FlatSVGIcon("res/play.svg", 80, 80, Main.class.getClassLoader()));
                playing.set(false);
                pauseAudio();
            } else {
                musicScreen.musicButtonPause.setIcon(new FlatSVGIcon("res/pause.svg", 80, 80, Main.class.getClassLoader()));
                playing.set(true);
                if (playbackThread == null || !playbackThread.isAlive()) {
                    playSong(playlist[currentSongIndex][3]);
                } else {
                    resumeAudio();
                }
            }
        });

        musicScreen.musicButtonNext.addActionListener(e -> {
            if (playlist.length == 0) return;
            currentSongIndex = (currentSongIndex + 1) % playlist.length;
            musicScreen.changeSong(playlist[currentSongIndex][0], playlist[currentSongIndex][1], playlist[currentSongIndex][2]);
            resetSlider();

            if (playing.get()) {
                playSong(playlist[currentSongIndex][3]);
            } else {
                stopAudio();
            }
        });

        musicScreen.musicButtonPrevious.addActionListener(e -> {
            if (playlist.length == 0) return;
            currentSongIndex = (currentSongIndex - 1 + playlist.length) % playlist.length;
            musicScreen.changeSong(playlist[currentSongIndex][0], playlist[currentSongIndex][1], playlist[currentSongIndex][2]);
            resetSlider();

            if (playing.get()) {
                playSong(playlist[currentSongIndex][3]);
            } else {
                stopAudio();
            }
        });

        ScreenManager.switchTo("HOME");
        frame.setVisible(true);
    }

    private static void loadAppConfiguration() {
        File configFile = new File(CONFIG_FILE);
        ArrayList<String[]> loadedTracks = new ArrayList<>();

        if (!configFile.exists()) {
            try {
                configFile.getParentFile().mkdirs();
                try (FileWriter fw = new FileWriter(configFile)) {
                    fw.write("[settings]\n");
                    fw.write("locale=en\n");
                    fw.write("custom_text=Welcome to JPlayer!\n\n");
                    fw.write("[playlist]\n");
                    fw.write("# Track Title || Artist Name || cover.png || https://youtu.be/video_id\n");
                }
            } catch (IOException ignored) {}
        }

        try (BufferedReader br = new BufferedReader(new FileReader(configFile))) {
            String line;
            String currentSection = "";

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) continue;

                if (line.startsWith("[") && line.endsWith("]")) {
                    currentSection = line.substring(1, line.length() - 1).toLowerCase();
                    continue;
                }

                if (currentSection.equals("settings")) {
                    if (line.contains("=")) {
                        String[] parts = line.split("=", 2);
                        String key = parts[0].trim().toLowerCase();
                        String value = parts[1].trim();
                        if (key.equals("locale")) {
                            appLocale = value.toLowerCase();
                        } else if (key.equals("custom_text")) {
                            appCustomText = value;
                        }
                    }
                } else if (currentSection.equals("playlist")) {
                    String[] tokens = line.split("\\s*\\|\\|\\s*");
                    if (tokens.length == 4) {
                        loadedTracks.add(tokens);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to read configuration file.");
        }

        playlist = loadedTracks.toArray(new String[0][0]);
    }

    private static String getLocalCachePath(String videoUrl) {
        String id = videoUrl.contains("v=") ? videoUrl.split("v=")[1] : videoUrl.substring(videoUrl.lastIndexOf("/") + 1);
        if (id.contains("?")) id = id.split("\\?")[0];
        if (id.contains("&")) id = id.split("&")[0];
        return CACHE_DIR + File.separator + id + ".mp3";
    }

    private static void playSong(String videoUrl) {
        System.out.println("[DEBUG] Starting: " + videoUrl);
        stopAudio();
        resetSlider();
        isStreaming = true;

        playbackThread = new Thread(() -> {
            try {
                String targetAudioPath = getLocalCachePath(videoUrl);
                File cachedFile = new File(targetAudioPath);

                if (!cachedFile.exists()) {
                    System.out.println("[CACHE] File not found. Downloading via yt-dlp to: " + targetAudioPath);
                    ProcessBuilder downloadBuilder = new ProcessBuilder(
                            "yt-dlp", "-x", "--audio-format", "mp3",
                            "-o", targetAudioPath, videoUrl
                    );
                    downloadBuilder.redirectErrorStream(true);
                    Process downloadProcess = downloadBuilder.start();

                    try (BufferedReader br = new BufferedReader(new InputStreamReader(downloadProcess.getInputStream()))) {
                        while (br.readLine() != null) { }
                    }
                    downloadProcess.waitFor();
                } else {
                    System.out.println("[CACHE] Found cached local file: " + targetAudioPath);
                }

                if (!cachedFile.exists()) {
                    System.err.println("[ERROR] Failed to obtain local audio source file.");
                    return;
                }

                ffmpegProcess = new ProcessBuilder(
                        "ffmpeg", "-i", targetAudioPath,
                        "-f", "s16le", "-acodec", "pcm_s16le",
                        "-ar", "44100", "-ac", "2", "-"
                ).start();

                aplayProcess = new ProcessBuilder("aplay", "-f", "cd")
                        .redirectErrorStream(true)
                        .start();

                new Thread(() -> {
                    try (BufferedInputStream bis = new BufferedInputStream(ffmpegProcess.getInputStream())) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while (isStreaming && (bytesRead = bis.read(buffer)) != -1) {
                            aplayProcess.getOutputStream().write(buffer, 0, bytesRead);
                            aplayProcess.getOutputStream().flush();
                        }
                    } catch (Exception ignored) {
                    }
                }).start();

                new Thread(() -> {
                    try (BufferedReader r = new BufferedReader(new InputStreamReader(ffmpegProcess.getErrorStream()))) {
                        String line;
                        while (isStreaming && (line = r.readLine()) != null) {
                            if (line.contains("Duration:") && totalSeconds == 0) {
                                try {
                                    java.util.regex.Matcher m = java.util.regex.Pattern
                                            .compile("Duration:\\s*(\\d+):(\\d+):(\\d+\\.?\\d*)")
                                            .matcher(line);
                                    if (m.find()) {
                                        int h = Integer.parseInt(m.group(1));
                                        int min = Integer.parseInt(m.group(2));
                                        int s = (int) Double.parseDouble(m.group(3));
                                        totalSeconds = h * 3600 + min * 60 + s;
                                        final int dur = totalSeconds;
                                        System.out.println("[DEBUG] Duration: " + dur + "s");
                                        SwingUtilities.invokeLater(() -> {
                                            musicScreen.timelineSlider.setMaximum(dur);
                                            musicScreen.songEnd.setText(formatTime(dur));
                                        });
                                    }
                                } catch (Exception ignored) {
                                }
                            }
                            if (line.contains("size=")) System.out.println("[ffmpeg] " + line);
                        }
                    } catch (Exception ignored) {
                    }
                }).start();

                ffmpegProcess.waitFor();
                aplayProcess.waitFor();

                if (isStreaming && playing.get()) {
                    System.out.println("[DEBUG] Track ended naturally. Auto-next.");
                    currentSongIndex = (currentSongIndex + 1) % playlist.length;
                    final int next = currentSongIndex;
                    SwingUtilities.invokeLater(() -> {
                        musicScreen.changeSong(playlist[next][0], playlist[next][1], playlist[next][2]);
                    });
                    playSong(playlist[currentSongIndex][3]);
                }

            } catch (InterruptedException e) {
                System.out.println("[DEBUG] Playback interrupted.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        playbackThread.start();
    }

    private static void seekAudio(int seconds, String videoUrl) {
        System.out.println("[DEBUG] Seek to: " + seconds + "s");

        isStreaming = false;
        killProcess(ffmpegProcess);
        killProcess(aplayProcess);
        if (playbackThread != null && playbackThread.isAlive()) playbackThread.interrupt();

        isStreaming = true;

        playbackThread = new Thread(() -> {
            try {
                String targetAudioPath = getLocalCachePath(videoUrl);
                File cachedFile = new File(targetAudioPath);

                if (!cachedFile.exists()) {
                    System.err.println("[ERROR] Cache missing during seek. Re-fetching whole song.");
                    playSong(videoUrl);
                    return;
                }

                ffmpegProcess = new ProcessBuilder(
                        "ffmpeg", "-ss", String.valueOf(seconds),
                        "-i", targetAudioPath,
                        "-f", "s16le", "-acodec", "pcm_s16le",
                        "-ar", "44100", "-ac", "2", "-"
                ).start();

                aplayProcess = new ProcessBuilder("aplay", "-f", "cd")
                        .redirectErrorStream(true)
                        .start();

                new Thread(() -> {
                    try (BufferedInputStream bis = new BufferedInputStream(ffmpegProcess.getInputStream())) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while (isStreaming && (bytesRead = bis.read(buffer)) != -1) {
                            aplayProcess.getOutputStream().write(buffer, 0, bytesRead);
                            aplayProcess.getOutputStream().flush();
                        }
                    } catch (Exception ignored) {
                    }
                }).start();

                new Thread(() -> {
                    try (BufferedReader r = new BufferedReader(new InputStreamReader(ffmpegProcess.getErrorStream()))) {
                        String line;
                        while (isStreaming && (line = r.readLine()) != null) {
                            if (line.contains("size=")) System.out.println("[ffmpeg] " + line);
                        }
                    } catch (Exception ignored) {
                    }
                }).start();

                ffmpegProcess.waitFor();
                aplayProcess.waitFor();

                if (isStreaming && playing.get()) {
                    currentSongIndex = (currentSongIndex + 1) % playlist.length;
                    final int next = currentSongIndex;
                    SwingUtilities.invokeLater(() -> {
                        musicScreen.changeSong(playlist[next][0], playlist[next][1], playlist[next][2]);
                    });
                    playSong(playlist[currentSongIndex][3]);
                }

            } catch (InterruptedException e) {
                System.out.println("[DEBUG] Seek interrupted.");
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        playbackThread.start();
    }

    private static void pauseAudio() {
        sendSignal("STOP", ffmpegProcess);
        sendSignal("STOP", aplayProcess);
    }

    private static void resumeAudio() {
        sendSignal("CONT", ffmpegProcess);
        sendSignal("CONT", aplayProcess);
    }

    private static void sendSignal(String signal, Process process) {
        if (process != null && process.isAlive()) {
            try {
                Runtime.getRuntime().exec(new String[]{"kill", "-" + signal, String.valueOf(process.pid())});
            } catch (Exception ignored) {
            }
        }
    }

    private static void killProcess(Process p) {
        if (p != null && p.isAlive()) p.destroyForcibly();
    }

    private static void stopAudio() {
        System.out.println("[DEBUG] Stop.");
        isStreaming = false;
        killProcess(ffmpegProcess);
        killProcess(aplayProcess);
        killProcess(ytDlpProcess);
        if (playbackThread != null && playbackThread.isAlive()) playbackThread.interrupt();
    }

    private static void resetSlider() {
        elapsedSeconds = 0;
        totalSeconds = 0;
        SwingUtilities.invokeLater(() -> {
            musicScreen.timelineSlider.setMaximum(100);
            musicScreen.timelineSlider.setValue(0);
            musicScreen.songStart.setText("0:00");
            musicScreen.songEnd.setText("0:00");
        });
    }

    private static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public static void playSongFromLibrary(String url) {
        if (playing == null) playing = new AtomicBoolean(false);
        playing.set(true);
        playSong(url);
    }
}