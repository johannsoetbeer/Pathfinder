package com.github.johannsoetbeer.pathfinder.toolwindow;

import com.github.johannsoetbeer.pathfinder.services.AIClientService;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.components.*;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class PathfinderWindowFactory implements ToolWindowFactory {


    private JProgressBar progressBar;
    private JPanel resultPanel;

    @Override
    public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
        JBPanel<?> mainPanel = new JBPanel<>(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(new JBLabel("What project do you want to build?"), BorderLayout.WEST);

        // Header Panel für Icons
        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

        // Export Button
        JButton exportBtn = new JButton(AllIcons.Actions.MenuSaveall);
        exportBtn.setToolTipText("Export plan as Markdown");
        iconPanel.add(exportBtn);

        // Trash can icon
        JButton clearBtn = new JButton(AllIcons.Actions.GC);
        clearBtn.setToolTipText("Clear all");
        iconPanel.add(clearBtn);

        headerPanel.add(iconPanel, BorderLayout.EAST);

        // Input
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(JBUI.Borders.empty(5));
        inputPanel.add(headerPanel, BorderLayout.NORTH);

        JBTextField inputField = new JBTextField();
        inputPanel.add(inputField, BorderLayout.CENTER);

        JButton generateBtn = new JButton("Generate Pathfinder Plan");
        inputPanel.add(generateBtn, BorderLayout.SOUTH);

        mainPanel.add(inputPanel, BorderLayout.NORTH);

        // Progress Bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        progressBar.setBorder(JBUI.Borders.empty(5, 10));
        mainPanel.add(progressBar, BorderLayout.SOUTH);

        // Result Area
        resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));

        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.add(resultPanel, BorderLayout.NORTH);

        JBScrollPane scrollPane = new JBScrollPane(wrapperPanel);
        scrollPane.setBorder(JBUI.Borders.empty(10));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Listeners
        generateBtn.addActionListener(e -> {
            String userIdea = inputField.getText();
            if (userIdea.isEmpty()) return;

            resultPanel.removeAll();
            resultPanel.add(new JBLabel("Plan is being generated... Please wait..."));
            resultPanel.revalidate();
            resultPanel.repaint();

            AIClientService aiService = new AIClientService();
            aiService.callGemini(userIdea).thenAccept(response -> {
                SwingUtilities.invokeLater(() -> updatePlanUI(response));
            }).exceptionally(ex -> {
                SwingUtilities.invokeLater(() -> {
                    resultPanel.removeAll();
                    resultPanel.add(new JBLabel("Error: " + ex.getMessage()));
                    resultPanel.revalidate();
                    resultPanel.repaint();
                });
                return null;
            });
        });

        clearBtn.addActionListener(e -> {
            resultPanel.removeAll();
            inputField.setText("");
            progressBar.setVisible(false);
            resultPanel.revalidate();
            resultPanel.repaint();
        });

        exportBtn.addActionListener(e -> exportToMarkdown(project));

        Content content = ContentFactory.getInstance().createContent(mainPanel, "", false);
        toolWindow.getContentManager().addContent(content);
    }

    private void updatePlanUI(String cleanText) {
        resultPanel.removeAll();
        ArrayList<JBCheckBox> checkBoxes = new ArrayList<>();

        String[] lines = cleanText.split("\n");
        for (String line : lines) {
            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) continue;

            if (trimmedLine.matches("^[\\-*\\s]*\\[ \\].*")) {
                String taskText = trimmedLine.replaceAll("^[\\-*\\s]*\\[ \\]\\s*", "").trim();

                JBCheckBox checkBox = new JBCheckBox("<html><div style='width: 100%'>" + taskText + "</div></html>");
                checkBox.setAlignmentX(Component.LEFT_ALIGNMENT);
                checkBoxes.add(checkBox);

                checkBox.addActionListener(e -> updateProgress(checkBoxes));

                resultPanel.add(checkBox);
            } else {
                JTextPane textPane = new JTextPane() {
                    @Override
                    public boolean getScrollableTracksViewportWidth() {
                        return true;
                    }
                };

                textPane.setContentType("text/html");
                textPane.setText("<html><body style='font-family: sans-serif; font-size: 11pt; color: #BBBBBB;'>"
                        + trimmedLine + "</body></html>");
                textPane.setEditable(false);
                textPane.setOpaque(false);
                textPane.setBorder(JBUI.Borders.empty(5, 5, 5, 15));

                textPane.setAlignmentX(Component.LEFT_ALIGNMENT);

                resultPanel.add(textPane);
            }
        }

        if (!checkBoxes.isEmpty()) {
            progressBar.setVisible(true);
            updateProgress(checkBoxes);
        }

        resultPanel.revalidate();
        resultPanel.repaint();
    }

    private void updateProgress(ArrayList<JBCheckBox> checkBoxes) {
        long checkedCount = checkBoxes.stream().filter(AbstractButton::isSelected).count();
        int progress = (int) ((double) checkedCount / checkBoxes.size() * 100);
        progressBar.setValue(progress);
        progressBar.setString(progress + "% completed");
    }

    private void exportToMarkdown(Project project) {
        StringBuilder markdown = new StringBuilder();
        markdown.append("# Pathfinder Project Plan\n\n");

        for (Component comp : resultPanel.getComponents()) {
            if (comp instanceof JBCheckBox cb) {
                String text = cb.getText().replaceAll("<[^>]*>", "");
                markdown.append(cb.isSelected() ? "- [x] " : "- [ ] ").append(text).append("\n");
            } else if (comp instanceof JTextPane tp) {
                String text = tp.getText().replaceAll("<[^>]*>", "").trim();
                if (!text.isEmpty()) {
                    markdown.append("\n").append(text).append("\n\n");
                }
            }
        }

        com.intellij.openapi.fileChooser.FileChooserFactory factory = com.intellij.openapi.fileChooser.FileChooserFactory.getInstance();
        com.intellij.openapi.fileChooser.FileSaverDescriptor descriptor =
                new com.intellij.openapi.fileChooser.FileSaverDescriptor("Export Plan", "Save your pathfinder plan", "md");
        com.intellij.openapi.fileChooser.FileSaverDialog dialog = factory.createSaveFileDialog(descriptor, project);

        com.intellij.openapi.vfs.VirtualFileWrapper fileWrapper = dialog.save((VirtualFile) null, "PathfinderPlan.md");

        if (fileWrapper != null) {
            try {
                java.nio.file.Files.writeString(fileWrapper.getFile().toPath(), markdown.toString());
                com.intellij.openapi.ui.Messages.showInfoMessage("Plan successfully exported!", "Export");
            } catch (java.io.IOException e) {
                com.intellij.openapi.ui.Messages.showErrorDialog("Error saving file: " + e.getMessage(), "Export Error");
            }
        }
    }
}