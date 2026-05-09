package com.github.johannsoetbeer.pathfinder.toolwindow;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.components.*;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBScrollPane;
import com.intellij.ui.components.JBTextArea;
import com.intellij.ui.components.JBTextField;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import org.jetbrains.annotations.NotNull;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PathfinderWindowFactory implements ToolWindowFactory {
    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        JBPanel<?> panel = new JBPanel<>(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(0, 1));

        inputPanel.add(new JBLabel("What project do you want to build?"));
        JBTextField inputField = new JBTextField();
        inputPanel.add(inputField);

        JButton generateBtn = new JButton("Generate Pathfinder Plan");
        inputPanel.add(generateBtn);

        panel.add(inputPanel, BorderLayout.NORTH);

        JBTextArea resultArea = new JBTextArea("Your Plan will appear here...");
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);

        JBScrollPane scrollPane = new JBScrollPane(resultArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> {
            String userIdea = inputField.getText().toLowerCase();

            java.util.List<String> steps = new java.util.ArrayList<>();

            if (userIdea.contains("plugin")) {
                steps.add("Study the IntelliJ SDK Documentation");
                steps.add("Import the official JetBrains template");
                steps.add("Create the ToolWindow structure");
                steps.add("Register everything in the plugin.xml");
            } else if (userIdea.contains("web") || userIdea.contains("app")) {
                steps.add("Choose a Frontend Framework (React/Vue)");
                steps.add("Setup a Backend Server");
                steps.add("Deploy to a Hosting Provider");
            } else {
                steps.add("Research the core requirements for: " + userIdea);
                steps.add("Create a basic prototype");
            }

            StringBuilder planBuilder = new StringBuilder("Pathfinder Plan for: " + inputField.getText() + "\n\n");
            for (int i = 0; i < steps.size(); i++) {
                planBuilder.append((i + 1)).append(". ").append(steps.get(i)).append("\n");
            }

            resultArea.setText(planBuilder.toString());
        });

        Content content = ContentFactory.getInstance().createContent(panel, "", false);
        toolWindow.getContentManager().addContent(content);
    }
}
