package com.github.johannsoetbeer.pathfinder.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBTextArea;
import com.intellij.ui.components.JBTextField;

import javax.swing.*;
import java.awt.*;

public class PathfinderConfigurable implements Configurable {
    private JBTextField apiKeyField;

    @Override
    public String getDisplayName() {
        return "Pathfinder AI Settings";
    }

    @Override
    public JComponent createComponent() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel settingsPanel = new JPanel(new GridLayout(0, 1));
        apiKeyField = new JBTextField();
        settingsPanel.add(new JBLabel("API key:"));
        settingsPanel.add(apiKeyField);
        mainPanel.add(settingsPanel, BorderLayout.NORTH);
        return mainPanel;
    }

    @Override
    public boolean isModified() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        return !apiKeyField.getText().equals(settings.apiKey);
    }

    @Override
    public void apply() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        settings.apiKey = apiKeyField.getText();
    }

    @Override
    public void reset() {
        PathfinderSettingsState settings = PathfinderSettingsState.getInstance();
        apiKeyField.setText(settings.apiKey);
    }
}
