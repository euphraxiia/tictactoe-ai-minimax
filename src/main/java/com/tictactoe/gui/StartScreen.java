package com.tictactoe.gui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.function.BiConsumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

import com.tictactoe.models.Difficulty;

// welcome screen where the user enters their name and selects difficulty
public class StartScreen extends JPanel {

    private final RoundedTextField nameField;
    private final ButtonGroup difficultyGroup;
    private final JRadioButton easyButton;
    private final JRadioButton mediumButton;
    private final JRadioButton hardButton;
    private final BiConsumer<String, Difficulty> onStart;

    public StartScreen(BiConsumer<String, Difficulty> onStart) {
        this.onStart = onStart;
        setLayout(new BorderLayout());
        setBackground(StyleConstants.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));

        // centre content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // title
        JLabel titleLabel = createCenteredLabel("Tic-Tac-Toe", StyleConstants.TITLE_FONT);
        titleLabel.setForeground(StyleConstants.TEXT_DARK);
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(6));

        // subtitle
        JLabel subtitleLabel = createCenteredLabel("powered by Minimax AI", StyleConstants.SMALL_FONT);
        subtitleLabel.setForeground(StyleConstants.TEXT_LIGHT);
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createVerticalStrut(36));

        // card panel with rounded corners for the form
        RoundedPanel formCard = new RoundedPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));
        formCard.setMaximumSize(new Dimension(400, 350));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        // name label
        JLabel nameLabel = createLabel("Your Name", StyleConstants.LABEL_FONT);
        nameLabel.setForeground(StyleConstants.TEXT_DARK);
        formCard.add(nameLabel);
        formCard.add(Box.createVerticalStrut(8));

        // name input field
        nameField = new RoundedTextField(20);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(nameField);
        formCard.add(Box.createVerticalStrut(24));

        // difficulty label
        JLabel diffLabel = createLabel("Difficulty", StyleConstants.LABEL_FONT);
        diffLabel.setForeground(StyleConstants.TEXT_DARK);
        formCard.add(diffLabel);
        formCard.add(Box.createVerticalStrut(10));

        // radio buttons for difficulty selection
        difficultyGroup = new ButtonGroup();
        easyButton = createRadioButton("Easy", true);
        mediumButton = createRadioButton("Medium", false);
        hardButton = createRadioButton("Hard", false);

        difficultyGroup.add(easyButton);
        difficultyGroup.add(mediumButton);
        difficultyGroup.add(hardButton);

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        radioPanel.setOpaque(false);
        radioPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        radioPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        radioPanel.add(easyButton);
        radioPanel.add(mediumButton);
        radioPanel.add(hardButton);
        formCard.add(radioPanel);
        formCard.add(Box.createVerticalStrut(30));

        // start button
        RoundedButton startButton = new RoundedButton("Start Game");
        startButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        startButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        startButton.addActionListener(e -> handleStart());
        formCard.add(startButton);

        contentPanel.add(formCard);
        add(contentPanel, BorderLayout.CENTER);

        // press enter to start
        nameField.addActionListener(e -> handleStart());
    }

    // validate input and trigger game start
    private void handleStart() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            name = "Player";
        }

        Difficulty difficulty;
        if (hardButton.isSelected()) {
            difficulty = Difficulty.UNBEATABLE;
        } else if (mediumButton.isSelected()) {
            difficulty = Difficulty.MEDIUM;
        } else {
            difficulty = Difficulty.EASY;
        }

        onStart.accept(name, difficulty);
    }

    // helper — create a left-aligned label
    private JLabel createLabel(String text, java.awt.Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    // helper — create a centred label for titles
    private JLabel createCenteredLabel(String text, java.awt.Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    // helper — create a styled radio button
    private JRadioButton createRadioButton(String text, boolean selected) {
        JRadioButton rb = new JRadioButton(text, selected);
        rb.setFont(StyleConstants.BODY_FONT);
        rb.setForeground(StyleConstants.TEXT_DARK);
        rb.setOpaque(false);
        rb.setFocusPainted(false);
        return rb;
    }
}
