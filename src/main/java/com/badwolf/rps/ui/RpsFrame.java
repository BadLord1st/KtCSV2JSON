package com.badwolf.rps.ui;

import com.badwolf.rps.model.GameMode;
import com.badwolf.rps.model.Gesture;
import com.badwolf.rps.model.GestureStyle;
import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.Statistics;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class RpsFrame extends JFrame {
    private final AppController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JLabel notificationLabel = new JLabel(" ");
    private final JLabel titleLabel = new JLabel("Graphical Rock-Paper-Scissors", SwingConstants.CENTER);

    private final MenuPanel menuPanel = new MenuPanel();
    private final SetupPanel setupPanel = new SetupPanel();
    private final StatisticsPanel statisticsPanel = new StatisticsPanel();
    private final SettingsPanel settingsPanel = new SettingsPanel();
    private final MatchPanel matchPanel = new MatchPanel();
    private UiTheme.ThemePalette themePalette;

    public RpsFrame(AppController controller) {
        super("Graphical Rock-Paper-Scissors");
        this.controller = controller;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(900, 640));
        setLayout(new BorderLayout(12, 12));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        add(titleLabel, BorderLayout.NORTH);

        cards.add(menuPanel, AppController.Screen.MAIN_MENU.name());
        cards.add(setupPanel, AppController.Screen.SETUP.name());
        cards.add(matchPanel, AppController.Screen.MATCH.name());
        cards.add(statisticsPanel, AppController.Screen.STATISTICS.name());
        cards.add(settingsPanel, AppController.Screen.SETTINGS.name());
        add(cards, BorderLayout.CENTER);

        notificationLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        notificationLabel.setOpaque(true);
        add(notificationLabel, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                attemptExit();
            }
        });

        refreshUi();
    }

    private void attemptExit() {
        if (controller.hasUnfinishedMatch()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Current match progress will be lost. Exit anyway?",
                    "Leave match?",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            controller.abandonMatch();
        }
        dispose();
    }

    private void navigateToMenu() {
        if (controller.hasUnfinishedMatch()) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Current match progress will be lost. Return to main menu?",
                    "Leave match?",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            controller.abandonMatch();
        }
        controller.openMainMenu();
        refreshUi();
    }

    private void refreshUi() {
        themePalette = UiTheme.palette(controller.settings(), controller.latestNotification().orElse(null));
        cardLayout.show(cards, controller.currentScreen().name());
        menuPanel.refresh();
        setupPanel.refresh();
        statisticsPanel.refresh();
        settingsPanel.refresh();
        matchPanel.refresh();
        applyTheme();
        refreshNotification();
        revalidate();
        repaint();
    }

    private void refreshNotification() {
        Notification notification = controller.latestNotification().orElse(null);
        if (notification == null) {
            notificationLabel.setText("Ready.");
            return;
        }
        notificationLabel.setText(notification.message());
    }

    private void applyTheme() {
        UserSettings settings = controller.settings();
        Notification notification = controller.latestNotification().orElse(null);
        themePalette = UiTheme.palette(settings, notification);

        getContentPane().setBackground(themePalette.background());
        titleLabel.setForeground(themePalette.foreground());
        cards.setBackground(themePalette.background());
        notificationLabel.setBackground(themePalette.notificationBackground());
        notificationLabel.setForeground(themePalette.notificationForeground());

        UiTheme.styleComponentTree(cards, themePalette);
        statisticsPanel.applyTheme();
        matchPanel.applyTheme();
    }

    private final class MenuPanel extends JPanel {
        private MenuPanel() {
            setLayout(new GridLayout(4, 1, 12, 12));
            setBorder(BorderFactory.createEmptyBorder(40, 160, 40, 160));

            JButton newMatch = new JButton("New Match");
            newMatch.addActionListener(event -> {
                controller.openSetup();
                refreshUi();
            });
            JButton statistics = new JButton("Statistics");
            statistics.addActionListener(event -> {
                controller.openStatistics();
                refreshUi();
            });
            JButton settings = new JButton("Settings");
            settings.addActionListener(event -> {
                controller.openSettings();
                refreshUi();
            });
            JButton exit = new JButton("Exit");
            exit.addActionListener(event -> attemptExit());

            add(newMatch);
            add(statistics);
            add(settings);
            add(exit);
        }

        private void refresh() {
        }
    }

    private final class SetupPanel extends JPanel {
        private final JComboBox<GameMode> modeBox = new JComboBox<>(GameMode.values());
        private final JComboBox<Integer> roundsBox = new JComboBox<>(new Integer[]{1, 3, 5, 7, 9});

        private SetupPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(24, 120, 24, 120));

            JLabel header = heading("Match Setup");
            JLabel modeLabel = new JLabel("Mode");
            JLabel roundLabel = new JLabel("Rounds");
            JButton start = new JButton("Start Match");
            start.addActionListener(event -> {
                controller.updatePendingConfig((GameMode) modeBox.getSelectedItem(), (Integer) roundsBox.getSelectedItem());
                controller.startMatch();
                refreshUi();
            });
            JButton back = new JButton("Back");
            back.addActionListener(event -> {
                controller.openMainMenu();
                refreshUi();
            });

            add(header);
            add(modeLabel);
            add(modeBox);
            add(spacer());
            add(roundLabel);
            add(roundsBox);
            add(spacer());
            add(start);
            add(spacer());
            add(back);
        }

        private void refresh() {
            modeBox.setSelectedItem(controller.pendingConfig().mode());
            roundsBox.setSelectedItem(controller.pendingConfig().totalRounds());
        }
    }

    private final class StatisticsPanel extends JPanel {
        private final JLabel values = new JLabel();

        private StatisticsPanel() {
            setLayout(new BorderLayout(12, 12));
            setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
            add(heading("Statistics"), BorderLayout.NORTH);
            values.setVerticalAlignment(SwingConstants.TOP);
            add(values, BorderLayout.CENTER);
            JButton back = new JButton("Back");
            back.addActionListener(event -> {
                controller.openMainMenu();
                refreshUi();
            });
            add(back, BorderLayout.SOUTH);
        }

        private void refresh() {
            Statistics stats = controller.statistics();
            String emptyState = stats.totalMatchesPlayed() == 0
                    ? "<p>No completed matches yet. Finish a match to populate these counters.</p>"
                    : "";
            Color foreground = themePalette == null ? Color.BLACK : themePalette.foreground();
            Color surface = themePalette == null ? Color.WHITE : themePalette.surface();
            String html = "<html><body style='width: 600px; color: " + UiTheme.htmlColor(foreground)
                    + "; background-color: " + UiTheme.htmlColor(surface) + ";'>"
                    + "<h3>Completed matches</h3>"
                    + emptyState
                    + "Total matches played: " + stats.totalMatchesPlayed() + "<br/>"
                    + "Total rounds played: " + stats.totalRoundsPlayed() + "<br/>"
                    + "Total drawn rounds: " + stats.totalDrawnRounds() + "<br/><br/>"
                    + "<b>PvC</b><br/>"
                    + "Matches played: " + stats.pvcMatchesPlayed() + "<br/>"
                    + "Player wins: " + stats.pvcMatchesWonByPlayer() + "<br/>"
                    + "Computer wins: " + stats.pvcMatchesWonByComputer() + "<br/>"
                    + "Match draws: " + stats.pvcMatchDraws() + "<br/><br/>"
                    + "<b>PvP</b><br/>"
                    + "Matches played: " + stats.pvpMatchesPlayed() + "<br/>"
                    + "Player 1 wins: " + stats.pvpMatchesWonByPlayer1() + "<br/>"
                    + "Player 2 wins: " + stats.pvpMatchesWonByPlayer2() + "<br/>"
                    + "Match draws: " + stats.pvpMatchDraws() + "<br/>"
                    + "</body></html>";
            values.setText(html);
        }

        private void applyTheme() {
            values.setForeground(themePalette.foreground());
        }
    }

    private final class SettingsPanel extends JPanel {
        private final JComboBox<ThemeOption> themeBox = new JComboBox<>(ThemeOption.values());
        private final JComboBox<GestureStyle> gestureStyleBox = new JComboBox<>(GestureStyle.values());
        private final JComboBox<String> animationBox = new JComboBox<>(new String[]{"On", "Off"});

        private SettingsPanel() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(24, 120, 24, 120));
            JButton save = new JButton("Save");
            save.addActionListener(event -> {
                controller.saveSettings(new UserSettings(
                        (ThemeOption) themeBox.getSelectedItem(),
                        (GestureStyle) gestureStyleBox.getSelectedItem(),
                        "On".equals(animationBox.getSelectedItem())
                ));
                refreshUi();
            });
            JButton back = new JButton("Back");
            back.addActionListener(event -> {
                controller.openMainMenu();
                refreshUi();
            });

            add(heading("Settings"));
            add(new JLabel("Theme"));
            add(themeBox);
            add(spacer());
            add(new JLabel("Gesture style"));
            add(gestureStyleBox);
            add(spacer());
            add(new JLabel("Animation"));
            add(animationBox);
            add(spacer());
            add(save);
            add(spacer());
            add(back);
        }

        private void refresh() {
            UserSettings settings = controller.settings();
            themeBox.setSelectedItem(settings.theme());
            gestureStyleBox.setSelectedItem(settings.gestureStyle());
            animationBox.setSelectedItem(settings.animationEnabled() ? "On" : "Off");
        }
    }

    private final class MatchPanel extends JPanel {
        private final CardLayout contentLayout = new CardLayout();
        private final JPanel contentCards = new JPanel(contentLayout);
        private final JButton[] gestureButtons = new JButton[Gesture.values().length];

        private final JLabel scoreLabel = new JLabel();
        private final JLabel promptLabel = new JLabel();
        private final JLabel sideAChoice = new JLabel("—", SwingConstants.CENTER);
        private final JLabel sideBChoice = new JLabel("—", SwingConstants.CENTER);
        private final JLabel resultLabel = new JLabel("", SwingConstants.CENTER);
        private final JButton advanceButton = new JButton("Next Round");
        private final JLabel summaryOutcome = new JLabel("", SwingConstants.CENTER);
        private final JLabel summaryDetails = new JLabel("", SwingConstants.CENTER);

        private MatchPanel() {
            setLayout(new BorderLayout(12, 12));
            setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

            JPanel header = new JPanel(new BorderLayout());
            header.add(heading("Match"), BorderLayout.NORTH);
            header.add(scoreLabel, BorderLayout.SOUTH);
            add(header, BorderLayout.NORTH);

            JPanel roundPanel = new JPanel(new BorderLayout(12, 12));
            roundPanel.add(promptLabel, BorderLayout.NORTH);

            JPanel choicePanel = new JPanel(new GridLayout(1, 2, 12, 12));
            sideAChoice.setFont(sideAChoice.getFont().deriveFont(Font.BOLD, 28f));
            sideBChoice.setFont(sideBChoice.getFont().deriveFont(Font.BOLD, 28f));
            sideAChoice.setBorder(BorderFactory.createTitledBorder("Player 1"));
            sideBChoice.setBorder(BorderFactory.createTitledBorder("Opponent"));
            choicePanel.add(sideAChoice);
            choicePanel.add(sideBChoice);
            roundPanel.add(choicePanel, BorderLayout.CENTER);
            resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 18f));
            roundPanel.add(resultLabel, BorderLayout.SOUTH);

            JPanel actionPanel = new JPanel(new GridLayout(1, 5, 8, 8));
            Gesture[] gestures = Gesture.values();
            for (int index = 0; index < gestures.length; index++) {
                Gesture gesture = gestures[index];
                JButton button = new JButton(gesture.label());
                button.addActionListener(event -> handleGesture(gesture));
                gestureButtons[index] = button;
                actionPanel.add(button);
            }
            advanceButton.addActionListener(event -> {
                controller.advanceMatch();
                refreshUi();
            });
            JButton mainMenu = new JButton("Main Menu");
            mainMenu.addActionListener(event -> navigateToMenu());
            actionPanel.add(advanceButton);
            actionPanel.add(mainMenu);

            JPanel summaryPanel = new JPanel(new BorderLayout(12, 12));
            summaryOutcome.setFont(summaryOutcome.getFont().deriveFont(Font.BOLD, 22f));
            summaryPanel.add(summaryOutcome, BorderLayout.NORTH);
            summaryPanel.add(summaryDetails, BorderLayout.CENTER);
            JPanel summaryActions = new JPanel(new GridLayout(1, 2, 8, 8));
            JButton rematch = new JButton("Rematch");
            rematch.addActionListener(event -> {
                controller.rematch();
                refreshUi();
            });
            JButton menu = new JButton("Main Menu");
            menu.addActionListener(event -> {
                controller.openMainMenu();
                refreshUi();
            });
            summaryActions.add(rematch);
            summaryActions.add(menu);
            summaryPanel.add(summaryActions, BorderLayout.SOUTH);

            contentCards.add(roundPanel, "ROUND");
            contentCards.add(summaryPanel, "SUMMARY");
            add(contentCards, BorderLayout.CENTER);
            add(actionPanel, BorderLayout.SOUTH);
        }

        private void handleGesture(Gesture gesture) {
            int delay = controller.selectGesture(gesture);
            refreshUi();
            if (delay > 0) {
                Timer timer = new Timer(delay, event -> {
                    controller.revealRound();
                    refreshUi();
                });
                timer.setRepeats(false);
                timer.start();
            }
        }

        private void refresh() {
            if (!controller.hasMatch()) {
                return;
            }
            MatchViewModel viewModel = controller.matchViewModel();
            scoreLabel.setText(viewModel.mode().label() + " • Rounds: " + viewModel.totalRounds()
                    + " • Round " + viewModel.currentRound()
                    + " • Player 1: " + viewModel.sideAWins()
                    + " • " + viewModel.sideBName() + ": " + viewModel.sideBWins()
                    + " • Draws: " + viewModel.draws());
            promptLabel.setText(viewModel.promptMessage());
            sideAChoice.setText(viewModel.sideAChoiceText());
            sideBChoice.setText(viewModel.sideBChoiceText());
            sideAChoice.setBorder(BorderFactory.createTitledBorder(viewModel.sideAName()));
            sideBChoice.setBorder(BorderFactory.createTitledBorder(viewModel.sideBName()));
            resultLabel.setText(viewModel.resultMessage());

            Gesture[] gestures = Gesture.values();
            for (int index = 0; index < gestureButtons.length; index++) {
                gestureButtons[index].setEnabled(viewModel.gestureButtonsEnabled());
                gestureButtons[index].setText(gestures[index].render(controller.settings().gestureStyle()));
            }
            advanceButton.setVisible(viewModel.advanceVisible());
            advanceButton.setText(viewModel.advanceLabel());

            summaryOutcome.setText(viewModel.summaryOutcome());
            Color foreground = themePalette == null ? Color.BLACK : themePalette.foreground();
            Color surface = themePalette == null ? Color.WHITE : themePalette.surface();
            summaryDetails.setText("<html><div style='text-align:center; color: " + UiTheme.htmlColor(foreground)
                    + "; background-color: " + UiTheme.htmlColor(surface) + ";'>"
                    + viewModel.summaryDetails() + "</div></html>");

            contentLayout.show(contentCards, viewModel.summaryVisible() ? "SUMMARY" : "ROUND");
        }

        private void applyTheme() {
            if (themePalette == null) {
                return;
            }
            resultLabel.setForeground(switch (resultLabel.getText()) {
                case "Player 1 wins the round", "Player 2 wins the round", "Computer wins the round" -> themePalette.winText();
                case "Round draw" -> themePalette.drawText();
                default -> themePalette.foreground();
            });
            summaryOutcome.setForeground(themePalette.foreground());
            scoreLabel.setForeground(themePalette.foreground());
            promptLabel.setForeground(themePalette.foreground());
            sideAChoice.setForeground(themePalette.foreground());
            sideBChoice.setForeground(themePalette.foreground());
        }
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private Component spacer() {
        return new JLabel(" ");
    }

    public static void open(AppController controller) {
        SwingUtilities.invokeLater(() -> {
            RpsFrame frame = new RpsFrame(controller);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
