package com.github.johannsoetbeer.pathfinder.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.components.*;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import java.awt.*;

public class PathfinderConfigurable implements Configurable {
    private JBPasswordField apiKeyField;

    @Override
    public String getDisplayName() {
        return "Pathfinder AI Settings";
    }

    @Override
    public JComponent createComponent() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel settingsPanel = new JPanel();
        settingsPanel.setLayout(new BoxLayout(settingsPanel, BoxLayout.Y_AXIS));
        settingsPanel.setBorder(JBUI.Borders.empty(20, 30));

        // Title
        JBLabel titleLabel = new JBLabel("Gemini AI Configuration");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Explanation
        JBLabel descLabel = new JBLabel("<html><body style='width: 300px;'>" +
                "Enter your Gemini API key to generate pathfinder plans. " +
                "Support for OpenAI and Anthropic is planned for future updates.</body></html>");
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JBLabel apiLabel = new JBLabel("API key:");
        apiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        apiKeyField = new JBPasswordField();
        apiKeyField.setAlignmentX(Component.LEFT_ALIGNMENT);
        apiKeyField.setMaximumSize(new Dimension(450, apiKeyField.getPreferredSize().height));

        // For users who do not have an API key yet
        JBLabel linkLabel = new JBLabel("<html><a href='https://aistudio.google.com/app/apikey'>Get a free Gemini API key here</a></html>");
        linkLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        linkLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                try {
                    Desktop.getDesktop().browse(new java.net.URI("https://aistudio.google.com/app/apikey"));
                } catch (Exception ex) { /* Ignore */ }
            }
        });

        settingsPanel.add(titleLabel);
        settingsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        settingsPanel.add(descLabel);
        settingsPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        settingsPanel.add(apiLabel);
        settingsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        settingsPanel.add(apiKeyField);
        settingsPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        settingsPanel.add(linkLabel);

        // version
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JBLabel versionLabel = new JBLabel("Pathfinder v0.0.1");
        versionLabel.setForeground(UIUtil.getContextHelpForeground());
        versionLabel.setFont(UIUtil.getLabelFont(UIUtil.FontSize.SMALL));
        footerPanel.add(versionLabel);

        mainPanel.add(settingsPanel, BorderLayout.NORTH);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    @Override
    public boolean isModified() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        return !new String(apiKeyField.getPassword()).equals(settings.apiKey);
    }

    @Override
    public void apply() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        settings.apiKey = new String(apiKeyField.getPassword());
    }

    @Override
    public void reset() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        apiKeyField.setText(settings.apiKey);
    }
}