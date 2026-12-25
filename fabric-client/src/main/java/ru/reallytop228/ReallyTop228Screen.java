package ru.reallytop228;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Custom client menu. Combat automation is intentionally represented by safe training/info items only. */
public final class ReallyTop228Screen extends Screen {
    private static final String[] CATEGORIES = {"Preview", "Combat", "Movement", "Render", "Extra"};
    private static final int PURPLE = 0xFFB34CFF;
    private static final int PURPLE_DARK = 0xFF7020B8;
    private static final int PANEL = 0xE90C0A13;
    private static final int CARD = 0xB91A1525;
    private static final boolean[][] ENABLED = new boolean[5][12];
    private int selected;
    private int left, top, widthPanel, heightPanel, sideWidth;
    private int contentX, contentWidth;

    public ReallyTop228Screen() { super(Text.literal("REALLY TOP 228")); }

    private void measure() {
        widthPanel = Math.min(820, Math.max(300, width - 20));
        heightPanel = Math.min(470, Math.max(250, height - 20));
        left = (width - widthPanel) / 2;
        top = (height - heightPanel) / 2;
        sideWidth = Math.min(174, Math.max(104, widthPanel / 4));
        contentX = left + sideWidth + 12;
        contentWidth = widthPanel - sideWidth - 24;
    }

    private String[][] entries() {
        return switch (selected) {
            case 0 -> new String[][] {{"Skin Preview", "Визуальный предпросмотр скина"}, {"Full Bright", "Подсветка мира"}, {"Menu Animation", "Анимация открытия меню"}};
            case 1 -> new String[][] {{"Training Dummy", "Тренировочная цель в своём мире"}, {"Hit Counter", "Счётчик тренировочных попаданий"}, {"Target Info", "Информация о манекене"}, {"Aim Trainer", "Тренажёр точности без автонаведения"}};
            case 2 -> new String[][] {{"Sprint Status", "Индикатор бега"}, {"Movement HUD", "Отображение движения"}, {"Key Display", "Показ нажатых клавиш"}};
            case 3 -> new String[][] {{"HUD", "Игровая информационная панель"}, {"FPS", "Счётчик кадров"}, {"Coordinates", "Координаты игрока"}, {"Client Color", "Фиолетовая тема интерфейса"}};
            default -> new String[][] {{"Performance Profile", "Настройки интерфейса с низкой нагрузкой"}, {"Config", "Сохранение параметров клиента"}, {"Keybinds", "Right Shift — меню, H — HUD"}};
        };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        measure();
        int right = left + widthPanel, bottom = top + heightPanel;

        // Main glass panel and sidebar.
        ctx.fill(left, top, right, bottom, PANEL);
        ctx.fill(left, top, right, top + 2, PURPLE);
        ctx.fill(left, top, left + 2, bottom, PURPLE_DARK);
        ctx.fill(left + sideWidth, top + 8, left + sideWidth + 1, bottom - 8, 0xFF593078);
        ctx.fill(left + 10, top + 58, right - 10, top + 59, 0xFF63318A);

        ctx.drawTextWithShadow(textRenderer, Text.literal("♛ REALLY TOP 228"), left + 13, top + 15, PURPLE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("v0.3.5  •  FABRIC 26.3"), left + 13, top + 33, 0xFFBFA5D8);
        ctx.drawTextWithShadow(textRenderer, Text.literal("● ONLINE"), right - 72, top + 19, 0xFF54E58A);

        // Sidebar preview tile.
        int previewTop = top + 69;
        ctx.fill(left + 10, previewTop, left + sideWidth - 10, previewTop + 48, CARD);
        ctx.fill(left + 10, previewTop, left + sideWidth - 10, previewTop + 1, PURPLE_DARK);
        ctx.fill(left + sideWidth / 2 - 8, previewTop + 7, left + sideWidth / 2 + 8, previewTop + 23, 0xFF17131F);
        ctx.fill(left + sideWidth / 2 - 11, previewTop + 24, left + sideWidth / 2 + 11, previewTop + 40, 0xFF272033);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Preview"), left + sideWidth / 2, previewTop + 39, 0xFFD9C4F4);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 126 + i * 34;
            boolean active = selected == i;
            boolean hover = mouseX >= left + 9 && mouseX <= left + sideWidth - 9 && mouseY >= y && mouseY <= y + 28;
            int bg = active ? 0xCC5A13A6 : (hover ? 0x884D2672 : CARD);
            ctx.fill(left + 9, y, left + sideWidth - 9, y + 28, bg);
            if (active) ctx.fill(left + 9, y, left + 12, y + 28, PURPLE);
            ctx.drawTextWithShadow(textRenderer, Text.literal((active ? "◆  " : "   ") + CATEGORIES[i]), left + 18, y + 9, active ? 0xFFFFFFFF : 0xFFE6DDF0);
        }

        // Content heading and close affordance.
        ctx.drawTextWithShadow(textRenderer, Text.literal(CATEGORIES[selected].toUpperCase()), contentX + 12, top + 77, PURPLE);
        ctx.fill(right - 31, top + 14, right - 12, top + 33, CARD);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("×"), right - 21, top + 19, PURPLE);
        ctx.drawTextWithShadow(textRenderer, Text.literal("LKM — включить  •  ПКМ — настройки"), contentX + 12, top + 94, 0xFFBFA5D8);

        String[][] rows = entries();
        int rowY = top + 116;
        for (int i = 0; i < rows.length; i++) {
            int y = rowY + i * 43;
            boolean hover = mouseX >= contentX + 8 && mouseX <= right - 12 && mouseY >= y && mouseY <= y + 36;
            ctx.fill(contentX + 8, y, right - 12, y + 36, hover ? 0xD02B1D3B : CARD);
            ctx.fill(contentX + 8, y, contentX + 10, y + 36, enabled(selected, i) ? PURPLE : 0xFF49345D);
            ctx.fill(contentX + 19, y + 14, contentX + 25, y + 20, PURPLE);
            ctx.drawTextWithShadow(textRenderer, Text.literal(rows[i][0]), contentX + 34, y + 7, 0xFFF4ECFF);
            ctx.drawTextWithShadow(textRenderer, Text.literal(rows[i][1]), contentX + 34, y + 21, 0xFFB9A9C9);
            int pillX = right - 49;
            ctx.fill(pillX, y + 9, pillX + 29, y + 27, enabled(selected, i) ? 0xFF7622C7 : 0xFF393342);
            ctx.fill(enabled(selected, i) ? pillX + 15 : pillX + 2, y + 11, enabled(selected, i) ? pillX + 26 : pillX + 13, y + 25, 0xFFEFE7F7);
        }

        ctx.fill(contentX + 8, bottom - 43, right - 12, bottom - 42, 0xFF63318A);
        ctx.drawTextWithShadow(textRenderer, Text.literal("Right Shift — меню   |   H — HUD"), contentX + 12, bottom - 29, 0xFFBFA5D8);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private static boolean enabled(int category, int index) {
        if (category == 3 && index == 0) return ReallyTop228Client.isHudEnabled();
        if (category == 3 && index == 1) return ReallyTop228Client.isShowFps();
        if (category == 3 && index == 2) return ReallyTop228Client.isShowCoordinates();
        if (category == 4 && index == 0) return ReallyTop228Client.isPerformanceProfile();
        return ENABLED[category][index];
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        measure();
        if (button == 0) {
            if (mouseX >= left + 9 && mouseX <= left + sideWidth - 9) {
                int index = (int) ((mouseY - (top + 126)) / 34);
                if (index >= 0 && index < CATEGORIES.length && mouseY <= top + 126 + index * 34 + 28) {
                    selected = index;
                    return true;
                }
            }
            if (mouseX >= left + widthPanel - 34 && mouseY >= top + 12 && mouseY <= top + 36) {
                close(); return true;
            }
            String[][] rows = entries();
            int rowY = top + 116;
            for (int i = 0; i < rows.length; i++) {
                int y = rowY + i * 43;
                if (mouseX >= contentX + 8 && mouseX <= left + widthPanel - 12 && mouseY >= y && mouseY <= y + 36) {
                    if (selected == 3 && i == 0) ReallyTop228Client.toggleHud();
                    else if (selected == 3 && i == 1) ReallyTop228Client.toggleFps();
                    else if (selected == 3 && i == 2) ReallyTop228Client.toggleCoordinates();
                    else if (selected == 4 && i == 0) ReallyTop228Client.togglePerformanceProfile();
                    else ENABLED[selected][i] = !ENABLED[selected][i];
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean shouldPause() { return false; }
}
