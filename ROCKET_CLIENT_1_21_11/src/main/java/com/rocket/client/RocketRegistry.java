package com.rocket.client;

import java.util.*;

public final class RocketRegistry {
    public static final List<String> CATEGORIES = List.of(
        "Combat Training", "Movement", "Player QoL", "Visuals", "HUD",
        "World", "World Map", "Camera", "Animations", "Particles",
        "Sound", "Interface", "Social", "Debug", "Profiles"
    );

    // 50 configurable catalog entries in every category. These are UI/config
    // entries; a catalog entry is not automatically a finished gameplay feature.
    private static final String[] MODULES = {
        "Overlay", "Tracker", "Counter", "Display", "Monitor", "Graph", "Panel",
        "Indicator", "Notifier", "History", "Recorder", "Visualizer", "Preview",
        "Customizer", "Controller", "Manager", "Assistant", "Analyzer", "Scanner",
        "Highlighter", "Marker", "Compass", "Timer", "Statistics", "Widget",
        "Profile", "Preset", "Filter", "Search", "Browser", "Inspector", "Logger",
        "Diagnostics", "Status", "Reminder", "Alert", "Animator", "Theme",
        "Layout", "Scale", "Opacity", "Color", "Font", "Sound Pack", "Shortcut",
        "Hotkey", "Quick Toggle", "Favorites", "Session Info", "Export"
    };

    private static final Map<String, String> PURPOSES = Map.ofEntries(
        Map.entry("Combat Training", "Тренировочная статистика и отображение информации. Не автоматизирует атаки."),
        Map.entry("Movement", "Информация о передвижении и инструменты тренировки в одиночном мире."),
        Map.entry("Player QoL", "Удобство инвентаря, предметов и локальных игровых напоминаний."),
        Map.entry("Visuals", "Клиентские визуальные эффекты и отображение объектов."),
        Map.entry("HUD", "Элементы интерфейса поверх игрового экрана."),
        Map.entry("World", "Информация о текущем мире, блоках и окружении."),
        Map.entry("World Map", "Метки, координаты и навигационная информация."),
        Map.entry("Camera", "Настройки камеры и локального обзора."),
        Map.entry("Animations", "Настройки анимаций интерфейса и визуальных эффектов."),
        Map.entry("Particles", "Настройки декоративных частиц и их отображения."),
        Map.entry("Sound", "Звуковые уведомления и локальные аудионастройки."),
        Map.entry("Interface", "Настройки ClickGUI, поиска, панелей и горячих клавиш."),
        Map.entry("Social", "Локальные списки, заметки и удобство чата."),
        Map.entry("Debug", "Диагностика производительности и соединения."),
        Map.entry("Profiles", "Профили настроек, импорт и экспорт конфигураций.")
    );

    private static final List<RocketModule> ALL = new ArrayList<>();

    static {
        for (String category : CATEGORIES) {
            String prefix = shortPrefix(category);
            for (int i = 0; i < MODULES.length; i++) {
                String suffix = MODULES[i];
                String id = (prefix + "_" + String.format("%02d", i + 1)).toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9_]", "_");
                String name = suffix.equals("Overlay") ? category + " Overlay" : category + " " + suffix;
                String desc = PURPOSES.get(category) + " Пункт каталога: " + suffix
                    + ". Для этого пункта доступны состояние, интенсивность, цвет и клавиша.";
                ALL.add(new RocketModule(category, id, name, desc));
            }
        }
    }

    private static String shortPrefix(String value) {
        StringBuilder b = new StringBuilder();
        for (String part : value.split(" ")) b.append(part.charAt(0));
        return b.toString();
    }

    public static List<RocketModule> all() { return Collections.unmodifiableList(ALL); }

    public static List<RocketModule> byCategory(String category) {
        return ALL.stream().filter(m -> m.category.equals(category)).toList();
    }

    public static RocketModule byId(String id) {
        return ALL.stream().filter(m -> m.id.equals(id)).findFirst().orElse(null);
    }
}
