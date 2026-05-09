package com.github.johannsoetbeer.pathfinder.toolwindow;

import com.github.johannsoetbeer.pathfinder.services.AIClientService;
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
            String userIdea = inputField.getText();
            resultArea.setText("Plan is being created... Please wait...");


            AIClientService aiService = new AIClientService();

            aiService.callGemini(userIdea).thenAccept(response -> {
                SwingUtilities.invokeLater(() -> {
                    resultArea.setText(response);
                });
            }).exceptionally(ex -> {
                SwingUtilities.invokeLater(() -> {
                    resultArea.setText("Error: " + ex.getMessage());
                });
                return null;
            });
        });

        Content content = ContentFactory.getInstance().createContent(panel, "", false);
        toolWindow.getContentManager().addContent(content);
    }
}
