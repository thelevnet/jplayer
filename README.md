# JPlayer

Lightweight music player using `yt-dlp` and `ffmpeg`, bundled with a custom Java runtime via `jpackage`.

## Dependencies

Before running JPlayer, ensure you have the following system dependencies installed:

* `ffmpeg`
* `yt-dlp`
* `alsa-utils`

---

## Installation

### Arch Linux (AUR)

The recommended way to install JPlayer on Arch Linux is via AUR. This automatically handles system shortcuts, icons, and updates.

Using an AUR helper (e.g., `yay`):

```bash
yay -S jplayer-bin

```

Alternatively, you can clone and build the package manually:

```bash
git clone https://aur.archlinux.org/jplayer-bin.git
cd jplayer-bin
makepkg -si

```

### Other Linux Distributions (Ubuntu, Debian, Fedora, openSUSE, etc.)

Since other distributions do not have direct access to the AUR, you can install the standalone binary build.

1. Download the latest `JPlayer-linux.tar.gz` from the GitHub Releases page.
2. Extract the archive into your preferred directory (e.g., `/opt`):
```bash
sudo mkdir -p /opt/jplayer
sudo tar -xzf JPlayer-linux.tar.gz -C /opt/jplayer --strip-components=1

```


3. Create a symlink to make the player accessible from your terminal:
```bash
sudo ln -s /opt/jplayer/bin/JPlayer /usr/local/bin/jplayer

```


4. Launch the player by simply running:
```bash
jplayer

```


---

## Configuration & Localization

On the first launch, JPlayer automatically creates a unified configuration file at `~/.jplayer/jplayer.conf`.

### Configuration Format

You can modify this file using any text editor:

```text
[settings]
locale=en
custom_text=Welcome to JPlayer!

[playlist]
# Track Title || Artist Name || cover.png || https://youtu.be/video_id
Track Title 1 || Artist 1 || cover1.png || https://youtu.be/video_id_1
Track Title 2 || Artist 2 || cover2.png || https://youtu.be/video_id_2

```

### Properties

* **`locale`** — Sets the application interface language (`en` or `ja`).
* **`custom_text`** — Overrides the central greeting string on the Home Screen. If left empty, it falls back to the default locale welcomes (*"Welcome to JPlayer!"*).
* **`playlist`** — Your playlist, with items being separated by "||".
