package ru.reallytop228.launcher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/** Windows-friendly launcher front-end. TLauncher remains responsible for account login and game profile selection. */
public final class LauncherApp {
    private static final Color BG = new Color(14, 14, 20);
    private static final Color PANEL = new Color(27, 25, 37);
    private static final Color PURPLE = new Color(157, 114, 255);
    private static final Preferences PREFS = Preferences.userNodeForPackage(LauncherApp.class);
    private final JLabel gameFolderLabel = new JLabel();
    private final JLabel tlauncherLabel = new JLabel();
    private final JSlider ram = new JSlider(4, 8, Math.max(4, Math.min(8, PREFS.getInt("ramGb", 6))));

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LauncherApp().show());
    }

    private void show() {
        JFrame frame = new JFrame("REALLY TOP 228");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(920, 600);
        frame.setMinimumSize(new Dimension(780, 540));
        frame.setLocationRelativeTo(null);
        frame.setContentPane(buildContent(frame));
        frame.setVisible(true);
    }

    private JPanel buildContent(JFrame frame) {
        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JLabel brand = new JLabel("REALLY TOP 228");
        brand.setForeground(Color.WHITE); brand.setFont(new Font("Dialog", Font.BOLD, 25));
        JLabel version = new JLabel("PUBLIC 26.3  •  FABRIC  •  WINDOWS 10", SwingConstants.CENTER);
        version.setForeground(new Color(190, 175, 225));
        JButton close = new JButton("×"); close.addActionListener(e -> frame.dispose()); styleButton(close, PANEL);
        top.add(brand, BorderLayout.WEST); top.add(version, BorderLayout.CENTER); top.add(close, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 18, 0)); center.setOpaque(false);
        JPanel info = card(); info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel title = heading("ТВОЙ MINECRAFT КЛИЕНТ");
        JLabel desc = muted("Отдельное приложение • запуск через TLauncher");
        JLabel menu = new JLabel("Меню в игре: RIGHT SHIFT"); menu.setForeground(PURPLE);
        info.add(title); info.add(Box.createVerticalStrut(12)); info.add(desc); info.add(Box.createVerticalStrut(24)); info.add(menu);
        info.add(Box.createVerticalGlue());

        info.add(heading("TLAUNCHER.EXE"));
        tlauncherLabel.setForeground(new Color(190,175,225)); tlauncherLabel.setText(shortPath(PREFS.get("tlauncherExe", "")));
        JButton detect = new JButton("Найти TLauncher на диске C:"); styleButton(detect, PANEL);
        detect.addActionListener(e -> detectTLauncher(frame));
        JButton chooseT = new JButton("Выбрать TLauncher.exe вручную"); styleButton(chooseT, PANEL);
        chooseT.addActionListener(e -> chooseTLauncher(frame));
        info.add(Box.createVerticalStrut(8)); info.add(tlauncherLabel); info.add(Box.createVerticalStrut(8)); info.add(detect); info.add(Box.createVerticalStrut(8)); info.add(chooseT);
        info.add(Box.createVerticalStrut(18)); info.add(heading("ПАПКА MINECRAFT (.minecraft)"));
        String defaultGame = defaultMinecraftDir();
        if (PREFS.get("gameDir", "").isBlank() && Files.isDirectory(Path.of(defaultGame))) PREFS.put("gameDir", defaultGame);
        gameFolderLabel.setForeground(new Color(190,175,225)); updateGameFolderLabel();
        JButton chooseGame = new JButton("Выбрать папку игры"); styleButton(chooseGame, PANEL);
        chooseGame.addActionListener(e -> chooseGameFolder(frame));
        info.add(Box.createVerticalStrut(8)); info.add(gameFolderLabel); info.add(Box.createVerticalStrut(8)); info.add(chooseGame);

        JPanel settings = card(); settings.setLayout(new BoxLayout(settings, BoxLayout.Y_AXIS));
        settings.add(heading("НАСТРОЙКИ ЗАПУСКА"));
        JLabel ramLabel = new JLabel("Оперативная память: " + ram.getValue() + " ГБ"); ramLabel.setForeground(Color.WHITE);
        ram.setMajorTickSpacing(1); ram.setPaintTicks(true); ram.setPaintLabels(true); ram.setOpaque(false);
        ram.addChangeListener(e -> { ramLabel.setText("Оперативная память: " + ram.getValue() + " ГБ"); PREFS.putInt("ramGb", ram.getValue()); });
        settings.add(Box.createVerticalStrut(24)); settings.add(ramLabel); settings.add(ram);
        settings.add(Box.createVerticalStrut(25));
        JLabel instructions = new JLabel("<html><div style='width:270px'>1. Нажми «Играть».<br>2. В TLauncher выбери Fabric 26.3.<br>3. Запусти игру. Меню клиента открывается клавишей Right Shift.</div></html>");
        instructions.setForeground(new Color(185,180,198)); settings.add(instructions); settings.add(Box.createVerticalGlue());
        JLabel warning = new JLabel("RAM пока сохраняется здесь и не передаётся TLauncher."); warning.setForeground(new Color(170,165,185));
        JButton play = new JButton("ИГРАТЬ ЧЕРЕЗ TLAUNCHER"); play.setFont(new Font("Dialog", Font.BOLD, 18)); styleButton(play, PURPLE);
        play.addActionListener(e -> launchTLauncher(frame));
        settings.add(warning); settings.add(Box.createVerticalStrut(10));
        JLabel ramNote = new JLabel("Память пока только сохраняется в настройках лаунчера.");
        ramNote.setForeground(new Color(170,165,185));
        settings.add(ramNote); settings.add(Box.createVerticalStrut(18)); settings.add(play);
        center.add(info); center.add(settings); root.add(center, BorderLayout.CENTER);

        JLabel footer = muted("REALLY TOP 228  •  Launcher 0.3.5"); root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JLabel heading(String value) { JLabel l = new JLabel(value); l.setForeground(Color.WHITE); l.setFont(new Font("Dialog", Font.BOLD, 17)); return l; }
    private JLabel muted(String value) { JLabel l = new JLabel(value); l.setForeground(new Color(170,165,185)); return l; }
    private JPanel card() { JPanel p = new JPanel(); p.setBackground(PANEL); p.setBorder(new EmptyBorder(22,22,22,22)); return p; }
    private void styleButton(JButton b, Color color) { b.setBackground(color); b.setForeground(Color.WHITE); b.setFocusPainted(false); b.setBorder(new EmptyBorder(11,14,11,14)); b.setAlignmentX(Component.LEFT_ALIGNMENT); }
    private String defaultMinecraftDir() { return System.getenv("APPDATA") == null ? "" : Path.of(System.getenv("APPDATA"), ".minecraft").toString(); }
    private String shortPath(String value) { return value == null || value.isBlank() ? "TLauncher пока не выбран" : value; }

    private void chooseTLauncher(JFrame frame) {
        JFileChooser chooser = new JFileChooser(); chooser.setDialogTitle("Выбери TLauncher.exe"); chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Windows application (*.exe)", "exe"));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) saveTLauncher(chooser.getSelectedFile().toPath());
    }
    private void saveTLauncher(Path path) { PREFS.put("tlauncherExe", path.toAbsolutePath().toString()); tlauncherLabel.setText(shortPath(path.toString())); }

    private void detectTLauncher(JFrame frame) {
        List<Path> candidates = new ArrayList<>();
        String appData = System.getenv("APPDATA");
        String local = System.getenv("LOCALAPPDATA");
        String user = System.getProperty("user.home");
        candidates.add(Path.of("C:\\Program Files\\TLauncher\\TLauncher.exe"));
        candidates.add(Path.of("C:\\Program Files (x86)\\TLauncher\\TLauncher.exe"));
        if (appData != null) { candidates.add(Path.of(appData, "TLauncher", "TLauncher.exe")); candidates.add(Path.of(appData, ".tlauncher", "TLauncher.exe")); }
        if (local != null) candidates.add(Path.of(local, "TLauncher", "TLauncher.exe"));
        candidates.add(Path.of(user, "Desktop", "TLauncher.exe"));
        candidates.add(Path.of(user, "Downloads", "TLauncher.exe"));
        String saved = PREFS.get("tlauncherExe", "");
        if (!saved.isBlank()) candidates.add(0, Path.of(saved));
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate) && candidate.getFileName().toString().equalsIgnoreCase("TLauncher.exe")) {
                saveTLauncher(candidate); JOptionPane.showMessageDialog(frame, "TLauncher найден:\n" + candidate, "Готово", JOptionPane.INFORMATION_MESSAGE); return;
            }
        }
        JOptionPane.showMessageDialog(frame, "Автоматически найти TLauncher не получилось. Нажми «Выбрать TLauncher.exe вручную» и укажи файл на диске C:.", "Не найден", JOptionPane.INFORMATION_MESSAGE);
    }

    private void chooseGameFolder(JFrame frame) {
        JFileChooser chooser = new JFileChooser(); chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        String previous = PREFS.get("gameDir", defaultMinecraftDir());
        if (!previous.isBlank() && Files.isDirectory(Path.of(previous))) chooser.setCurrentDirectory(new File(previous));
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) { PREFS.put("gameDir", chooser.getSelectedFile().getAbsolutePath()); updateGameFolderLabel(); }
    }
    private void updateGameFolderLabel() { gameFolderLabel.setText(PREFS.get("gameDir", "Папка .minecraft не найдена")); }

    private void installBundledClient(Path gameDir) throws Exception {
        Path modsDir = gameDir.resolve("mods");
        Files.createDirectories(modsDir);
        Path target = modsDir.resolve("really-top-228-client.jar");
        try (var input = LauncherApp.class.getResourceAsStream("/client/really-top-228-client.jar")) {
            if (input == null) throw new IllegalStateException("В этой сборке нет встроенного Fabric-мода. Проверь, что GitHub Actions собрал обе части проекта.");
            Path temp = Files.createTempFile(modsDir, "rt228-", ".tmp");
            try {
                Files.copy(input, temp, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                try {
                    Files.move(temp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                } catch (java.nio.file.AtomicMoveNotSupportedException unsupported) {
                    Files.move(temp, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        }
    }

    private void launchTLauncher(JFrame frame) {
        // Install the bundled Fabric client into the selected Minecraft instance before opening TLauncher.
        String gameDirText = PREFS.get("gameDir", defaultMinecraftDir());
        if (gameDirText.isBlank() || !Files.isDirectory(Path.of(gameDirText))) {
            JOptionPane.showMessageDialog(frame, "Папка .minecraft не найдена. Сначала выбери её в разделе «Папка Minecraft».", "Не найдена папка игры", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Path gameDir = Path.of(gameDirText);
        try {
            installBundledClient(gameDir);
        } catch (Exception installError) {
            JOptionPane.showMessageDialog(frame, "Не удалось установить клиент в папку mods:\n" + installError.getMessage(), "Ошибка установки клиента", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String exe = PREFS.get("tlauncherExe", "");
        if (exe.isBlank() || !Files.isRegularFile(Path.of(exe))) {
            int choice = JOptionPane.showConfirmDialog(frame, "TLauncher.exe не выбран. Попробовать найти его на диске C?", "TLauncher не найден", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) detectTLauncher(frame);
            exe = PREFS.get("tlauncherExe", "");
        }
        if (exe.isBlank() || !Files.isRegularFile(Path.of(exe))) return;
        try {
            ProcessBuilder process = new ProcessBuilder(exe);
            Path launcherDir = Path.of(exe).toAbsolutePath().getParent();
            if (launcherDir != null) process.directory(launcherDir.toFile());
            process.start();
            boolean fabricFound = hasFabricProfile(gameDir);
            String fabricMessage = fabricFound
                    ? "Папка профилей Fabric найдена. Проверь в TLauncher, что выбран профиль 26.3."
                    : "Профиль Fabric в выбранной папке не найден. В TLauncher установи Fabric для Minecraft 26.3 и проверь, что папка игры совпадает с выбранной здесь.";
            JOptionPane.showMessageDialog(frame,
                    "Клиент REALLY TOP 228 установлен сюда:\n" + gameDir.resolve("mods").resolve("really-top-228-client.jar")
                            + "\n\n" + fabricMessage
                            + "\n\nАвторизация и выбор профиля остаются в TLauncher.",
                    "TLauncher открыт", fabricFound ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Не удалось запустить TLauncher: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean hasFabricProfile(Path gameDir) {
        Path versions = gameDir.resolve("versions");
        if (!Files.isDirectory(versions)) return false;
        try (var entries = Files.list(versions)) {
            return entries.anyMatch(path -> Files.isDirectory(path)
                    && path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).startsWith("fabric-loader-"));
        } catch (Exception ignored) {
            return false;
        }
    }
}
