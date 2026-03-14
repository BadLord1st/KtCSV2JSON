package com.badwolf.rps.ui;

import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Component;

final class UiTheme {
    static final double MIN_NORMAL_CONTRAST = 4.5d;

    private static final Color LIGHT_BACKGROUND = new Color(242, 246, 255);
    private static final Color LIGHT_SURFACE = Color.WHITE;
    private static final Color LIGHT_FOREGROUND = new Color(35, 45, 62);
    private static final Color LIGHT_ACCENT = new Color(56, 116, 203);
    private static final Color LIGHT_WIN = new Color(23, 98, 74);
    private static final Color LIGHT_DRAW = new Color(142, 103, 29);

    private static final Color DARK_BACKGROUND = new Color(28, 32, 43);
    private static final Color DARK_SURFACE = new Color(46, 52, 64);
    private static final Color DARK_FOREGROUND = new Color(236, 239, 244);
    private static final Color DARK_ACCENT = new Color(136, 192, 208);
    private static final Color DARK_TEXT_ON_LIGHT = new Color(17, 24, 39);
    private static final Color DARK_WIN = new Color(129, 199, 132);
    private static final Color DARK_DRAW = new Color(244, 208, 63);
    private static final Color ERROR_BACKGROUND = new Color(112, 28, 28);
    private static final Color SUCCESS_BACKGROUND = new Color(23, 98, 74);

    private UiTheme() {
    }

    static ThemePalette palette(UserSettings settings, Notification notification) {
        boolean dark = settings.theme() == ThemeOption.DARK;
        Color background = dark ? DARK_BACKGROUND : LIGHT_BACKGROUND;
        Color surface = dark ? DARK_SURFACE : LIGHT_SURFACE;
        Color foreground = dark ? DARK_FOREGROUND : LIGHT_FOREGROUND;
        Color accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
        Color buttonText = readableTextOn(accent);
        Color buttonBorder = accent.darker();
        Color notificationBackground = surface;
        Color notificationForeground = foreground;

        if (notification != null) {
            if (notification.type() == NotificationType.ERROR) {
                notificationBackground = ERROR_BACKGROUND;
                notificationForeground = readableTextOn(notificationBackground);
            } else if (notification.type() == NotificationType.SUCCESS) {
                notificationBackground = SUCCESS_BACKGROUND;
                notificationForeground = readableTextOn(notificationBackground);
            }
        }

        return new ThemePalette(
                background,
                surface,
                foreground,
                accent,
                buttonText,
                buttonBorder,
                notificationBackground,
                notificationForeground,
                dark ? DARK_WIN : LIGHT_WIN,
                dark ? DARK_DRAW : LIGHT_DRAW
        );
    }

    static void styleComponentTree(Component component, ThemePalette palette) {
        if (component instanceof JPanel panel) {
            panel.setOpaque(true);
            panel.setBackground(palette.surface());
            applyTitledBorderColor(panel, palette.foreground());
            for (Component child : panel.getComponents()) {
                styleComponentTree(child, palette);
            }
            return;
        }
        if (component instanceof JLabel label) {
            label.setForeground(palette.foreground());
            return;
        }
        if (component instanceof JButton button) {
            styleButton(button, palette);
            return;
        }
        if (component instanceof JComboBox<?> comboBox) {
            styleComboBox(comboBox, palette);
            return;
        }
        if (component instanceof JComponent jComponent) {
            applyTitledBorderColor(jComponent, palette.foreground());
        }
    }

    static void styleButton(JButton button, ThemePalette palette) {
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setBackground(palette.accent());
        button.setForeground(palette.buttonText());
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(palette.buttonBorder(), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        button.setFocusPainted(false);
    }

    static void styleComboBox(JComboBox<?> comboBox, ThemePalette palette) {
        comboBox.setOpaque(true);
        comboBox.setBackground(palette.surface());
        comboBox.setForeground(palette.foreground());
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus
            ) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setOpaque(true);
                label.setBackground(isSelected ? palette.accent() : palette.surface());
                label.setForeground(isSelected ? palette.buttonText() : palette.foreground());
                return label;
            }
        });
    }

    static Color readableTextOn(Color background) {
        double whiteContrast = contrastRatio(background, Color.WHITE);
        double darkContrast = contrastRatio(background, DARK_TEXT_ON_LIGHT);
        return whiteContrast >= darkContrast ? Color.WHITE : DARK_TEXT_ON_LIGHT;
    }

    static double contrastRatio(Color first, Color second) {
        double firstLuminance = relativeLuminance(first);
        double secondLuminance = relativeLuminance(second);
        double lighter = Math.max(firstLuminance, secondLuminance);
        double darker = Math.min(firstLuminance, secondLuminance);
        return (lighter + 0.05d) / (darker + 0.05d);
    }

    static String htmlColor(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static void applyTitledBorderColor(JComponent component, Color foreground) {
        if (component.getBorder() instanceof TitledBorder titledBorder) {
            titledBorder.setTitleColor(foreground);
        }
    }

    private static double relativeLuminance(Color color) {
        return 0.2126d * linearChannel(color.getRed())
                + 0.7152d * linearChannel(color.getGreen())
                + 0.0722d * linearChannel(color.getBlue());
    }

    private static double linearChannel(int value) {
        double normalized = value / 255.0d;
        return normalized <= 0.03928d
                ? normalized / 12.92d
                : Math.pow((normalized + 0.055d) / 1.055d, 2.4d);
    }

    record ThemePalette(
            Color background,
            Color surface,
            Color foreground,
            Color accent,
            Color buttonText,
            Color buttonBorder,
            Color notificationBackground,
            Color notificationForeground,
            Color winText,
            Color drawText
    ) {
    }
}
