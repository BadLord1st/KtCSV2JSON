package com.badwolf.rps.ui;

import com.badwolf.rps.model.GestureStyle;
import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JLabel;
import java.awt.Component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UiThemeTest {
    @Test
    void palettesKeepCoreTextReadableAcrossThemes() {
        for (ThemeOption themeOption : ThemeOption.values()) {
            UiTheme.ThemePalette palette = UiTheme.palette(new UserSettings(themeOption, GestureStyle.EMOJI, true), null);

            assertTrue(UiTheme.contrastRatio(palette.surface(), palette.foreground()) >= UiTheme.MIN_NORMAL_CONTRAST);
            assertTrue(UiTheme.contrastRatio(palette.accent(), palette.buttonText()) >= UiTheme.MIN_NORMAL_CONTRAST);
            assertTrue(UiTheme.contrastRatio(palette.surface(), palette.winText()) >= UiTheme.MIN_NORMAL_CONTRAST);
            assertTrue(UiTheme.contrastRatio(palette.surface(), palette.drawText()) >= UiTheme.MIN_NORMAL_CONTRAST);
        }
    }

    @Test
    void notificationPalettesKeepStatusTextReadable() {
        UserSettings darkSettings = new UserSettings(ThemeOption.DARK, GestureStyle.TEXT, false);

        UiTheme.ThemePalette errorPalette = UiTheme.palette(darkSettings, new Notification(NotificationType.ERROR, "Load failed"));
        UiTheme.ThemePalette successPalette = UiTheme.palette(darkSettings, new Notification(NotificationType.SUCCESS, "Saved"));

        assertTrue(UiTheme.contrastRatio(errorPalette.notificationBackground(), errorPalette.notificationForeground()) >= UiTheme.MIN_NORMAL_CONTRAST);
        assertTrue(UiTheme.contrastRatio(successPalette.notificationBackground(), successPalette.notificationForeground()) >= UiTheme.MIN_NORMAL_CONTRAST);
    }

    @Test
    void comboBoxesAndButtonsReceiveExplicitReadableColors() {
        UiTheme.ThemePalette palette = UiTheme.palette(new UserSettings(ThemeOption.DARK, GestureStyle.EMOJI, true), null);

        JButton button = new JButton("New Match");
        UiTheme.styleButton(button, palette);
        assertEquals(palette.accent(), button.getBackground());
        assertEquals(palette.buttonText(), button.getForeground());
        assertTrue(UiTheme.contrastRatio(button.getBackground(), button.getForeground()) >= UiTheme.MIN_NORMAL_CONTRAST);

        JComboBox<String> comboBox = new JComboBox<>(new String[]{"Light", "Dark"});
        UiTheme.styleComboBox(comboBox, palette);
        assertEquals(palette.surface(), comboBox.getBackground());
        assertEquals(palette.foreground(), comboBox.getForeground());
        assertTrue(UiTheme.contrastRatio(comboBox.getBackground(), comboBox.getForeground()) >= UiTheme.MIN_NORMAL_CONTRAST);

        @SuppressWarnings("unchecked")
        Component selected = comboBox.getRenderer().getListCellRendererComponent(new JList<>(), "Dark", 0, true, false);
        JLabel selectedLabel = (JLabel) selected;
        assertEquals(palette.accent(), selectedLabel.getBackground());
        assertEquals(palette.buttonText(), selectedLabel.getForeground());
        assertTrue(UiTheme.contrastRatio(selectedLabel.getBackground(), selectedLabel.getForeground()) >= UiTheme.MIN_NORMAL_CONTRAST);
    }
}
