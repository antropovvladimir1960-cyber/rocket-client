package com.rocket.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class RocketScreen extends Screen {
    private int selectedCategory = 0;
    private int scroll = 0;
    private RocketModule selectedModule;
    private String search = "";
    private boolean editingSearch = false;

    private static final int BG = 0xF20A0B12;
    private static final int PANEL = 0xF2141622;
    private static final int PURPLE = 0xFF9B7BFF;
    private static final int TEXT = 0xFFF0F0F7;
    private static final int MUTED = 0xFF999BAE;

    public RocketScreen() {
        super(Component.literal("ROCKET CLIENT"));
    }

    @Override
    protected void init() {
        super.init();
        selectFirstModule();
    }

    private void selectFirstModule() {
        if (selectedCategory < RocketRegistry.CATEGORIES.size()) {
            List<RocketModule> list =
                RocketRegistry.byCategory(RocketRegistry.CATEGORIES.get(selectedCategory));

            if (!list.isEmpty()) {
                selectedModule = list.get(0);
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);

        int w = Math.min(940, width - 32);
        int h = Math.min(570, height - 32);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        g.fill(x, y, x + w, y + h, BG);
        g.fill(x, y, x + 178, y + h, PANEL);

        g.drawString(font, "ROCKET CLIENT", x + 18, y + 18, TEXT);
        g.drawString(font, "Minecraft 1.21.11", x + 18, y + 36, MUTED);
        g.fill(x + 14, y + 53, x + 164, y + 54, PURPLE);

        g.drawString(font, "CATEGORIES", x + 18, y + 70, MUTED);

        for (int i = 0; i < RocketRegistry.CATEGORIES.size(); i++) {
            int cy = y + 91 + i * 27;

            if (i == selectedCategory) {
                g.fill(x + 9, cy - 5, x + 168, cy + 18, 0xFF302747);
            }

            g.drawString(
                font,
                RocketRegistry.CATEGORIES.get(i),
                x + 19,
                cy,
                i == selectedCategory ? TEXT : MUTED
            );
        }

        int listX = x + 194;
        int listY = y + 85;
        int listW = w - 220;

        g.drawString(font, "MODULES", listX, y + 20, TEXT);
        g.drawString(
            font,
            "Search: " + search + (editingSearch ? "_" : ""),
            listX,
            y + 48,
            MUTED
        );

        List<RocketModule> modules = filteredModules();

        int rowH = 29;
        int visible = Math.max(1, (h - 125) / rowH);

        for (int i = scroll; i < Math.min(modules.size(), scroll + visible); i++) {
            RocketModule module = modules.get(i);
            int ry = listY + (i - scroll) * rowH;

            if (module == selectedModule) {
                g.fill(listX, ry, listX + listW, ry + 24, 0xFF302747);
            }

            g.drawString(font, module.name, listX + 8, ry + 8, TEXT);
            g.drawString(
                font,
                module.enabled ? "ON" : "OFF",
                listX + listW - 40,
                ry + 8,
                module.enabled ? 0xFF7EE0B5 : MUTED
            );
        }

        if (selectedModule != null) {
            int infoX = x + w - 210;

            g.drawString(font, "SELECTED MODULE", infoX, y + 75, MUTED);
            g.drawString(font, selectedModule.name, infoX, y + 100, TEXT);
            g.drawString(
                font,
                selectedModule.enabled ? "ENABLED" : "DISABLED",
                infoX,
                y + 125,
                selectedModule.enabled ? 0xFF7EE0B5 : MUTED
            );
            g.drawString(
                font,
                "Intensity: " + selectedModule.intensity,
                infoX,
                y + 150,
                TEXT
            );
        }

        g.drawString(font, "RIGHT SHIFT - OPEN MENU", x + 18, y + h - 25, MUTED);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private List<RocketModule> filteredModules() {
        String category = RocketRegistry.CATEGORIES.get(selectedCategory);
        String query = search.toLowerCase(Locale.ROOT);

        return RocketRegistry.byCategory(category).stream()
            .filter(m -> query.isEmpty()
                || m.name.toLowerCase(Locale.ROOT).contains(query))
            .toList();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        int w = Math.min(940, width - 32);
        int h = Math.min(570, height - 32);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        if (mx >= x + 8 && mx <= x + 172
            && my >= y + 86
            && my <= y + 86 + RocketRegistry.CATEGORIES.size() * 27) {

            int index = (int) ((my - (y + 86)) / 27);

            if (index >= 0 && index < RocketRegistry.CATEGORIES.size()) {
                selectedCategory = index;
                scroll = 0;
                selectFirstModule();
                return true;
            }
        }

        int listX = x + 194;
        int listY = y + 85;
        int listW = w - 220;

        if (mx >= listX && mx <= listX + listW
            && my >= y + 35 && my <= y + 58) {
            editingSearch = true;
            return true;
        }

        if (mx >= listX && mx <= listX + listW && my >= listY) {
            int index = scroll + (int) ((my - listY) / 29);
            List<RocketModule> modules = filteredModules();

            if (index >= 0 && index < modules.size()) {
                selectedModule = modules.get(index);
                selectedModule.enabled = !selectedModule.enabled;
                RocketConfig.save();
                return true;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (editingSearch) {
            if (event.isAllowedChatCharacter()) {
                search += event.codepointAsString();
            }
            return true;
        }

        return super.charTyped(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();

        if (editingSearch && key == 256) {
            editingSearch = false;
            search = "";
            return true;
        }

        if (editingSearch && key == 259) {
            if (!search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
            }
            return true;
        }

        if (key == 256) {
            RocketConfig.save();
            onClose();
            return true;
        }

        if (key == 264) {
            scroll++;
            return true;
        }

        if (key == 265) {
            scroll = Math.max(0, scroll - 1);
            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        RocketConfig.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
