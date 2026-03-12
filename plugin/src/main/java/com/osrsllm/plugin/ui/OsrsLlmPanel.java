package com.osrsllm.plugin.ui;

import com.osrsllm.plugin.api.BackendClient;
import com.osrsllm.plugin.model.AskResponse;
import com.osrsllm.plugin.model.SourceLink;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class OsrsLlmPanel extends PluginPanel
{
    private static final Color PANEL_BG = new Color(23, 27, 34);
    private static final Color CARD_BG = new Color(30, 35, 43);
    private static final Color USER_BG = new Color(37, 76, 122);
    private static final Color BOT_BG = new Color(46, 58, 50);
    private static final Color SYSTEM_BG = new Color(92, 41, 41);
    private static final Color TEXT = new Color(232, 236, 241);
    private static final Color MUTED = new Color(154, 166, 178);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 16);

    private final BackendClient backendClient;
    private final JPanel conversationPanel = new JPanel();
    private final JTextField questionField = new JTextField();
    private final JButton askButton = new JButton("Ask Wiki");
    private final JButton clearButton = new JButton("Clear");
    private final JLabel statusLabel = new JLabel("Ready");
    private final JScrollPane scrollPane;

    public OsrsLlmPanel(BackendClient backendClient)
    {
        super(false);
        this.backendClient = backendClient;

        setLayout(new BorderLayout(0, 12));
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(buildHeader(), BorderLayout.NORTH);

        conversationPanel.setLayout(new BoxLayout(conversationPanel, BoxLayout.Y_AXIS));
        conversationPanel.setBackground(PANEL_BG);
        resetConversation();

        scrollPane = new JScrollPane(conversationPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(PANEL_BG);
        add(scrollPane, BorderLayout.CENTER);

        add(buildComposer(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 59, 69)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel title = new JLabel("OSRS Wiki Copilot");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel("Grounded answers, direct source links, clean chat workflow.");
        subtitle.setForeground(MUTED);

        panel.add(title);
        panel.add(Box.createVerticalStrut(4));
        panel.add(subtitle);
        return panel;
    }

    private JPanel buildComposer()
    {
        JPanel wrapper = new JPanel(new BorderLayout(8, 8));
        wrapper.setBackground(PANEL_BG);

        questionField.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        questionField.setForeground(TEXT);
        questionField.setCaretColor(TEXT);
        questionField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 59, 69)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        questionField.setToolTipText("Ask an OSRS question grounded in the wiki");
        questionField.addActionListener(event -> submitQuestion());

        askButton.setFocusPainted(false);
        askButton.setBackground(new Color(194, 133, 52));
        askButton.setForeground(Color.BLACK);
        askButton.addActionListener(event -> submitQuestion());

        clearButton.setFocusPainted(false);
        clearButton.setBackground(new Color(70, 78, 88));
        clearButton.setForeground(TEXT);
        clearButton.addActionListener(event -> resetConversation());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttonRow.setBackground(PANEL_BG);
        buttonRow.add(clearButton);
        buttonRow.add(askButton);

        statusLabel.setForeground(MUTED);

        wrapper.add(questionField, BorderLayout.CENTER);
        wrapper.add(buttonRow, BorderLayout.EAST);
        wrapper.add(statusLabel, BorderLayout.SOUTH);
        return wrapper;
    }

    private void resetConversation()
    {
        conversationPanel.removeAll();
        conversationPanel.add(createIntroCard());
        conversationPanel.add(Box.createVerticalStrut(8));
        conversationPanel.revalidate();
        conversationPanel.repaint();
        statusLabel.setText("Ready");
        scrollToBottom();
    }

    private JPanel createIntroCard()
    {
        JTextArea intro = buildMessageText(
            "Try: best early money makers, how to get defenders, where to train ranged, or requirements for Recipe for Disaster.",
            TEXT
        );
        return buildMessageCard("Guide", CARD_BG, intro, null);
    }

    private void submitQuestion()
    {
        String question = questionField.getText().trim();
        if (question.isEmpty())
        {
            statusLabel.setText("Enter a question first.");
            return;
        }

        questionField.setText("");
        setBusy(true, "Checking the wiki...");
        appendMessage("You", question, USER_BG, null);

        new SwingWorker<AskResponse, Void>()
        {
            @Override
            protected AskResponse doInBackground() throws Exception
            {
                return backendClient.ask(question);
            }

            @Override
            protected void done()
            {
                try
                {
                    AskResponse response = get();
                    appendMessage("Wiki", response.getAnswer(), BOT_BG, response.getSources());
                    int sourceCount = response.getSources() == null ? 0 : response.getSources().size();
                    statusLabel.setText("Ready. " + sourceCount + " source" + (sourceCount == 1 ? "" : "s") + " attached.");
                }
                catch (Exception exception)
                {
                    appendMessage("System", "Request failed: " + exception.getMessage(), SYSTEM_BG, null);
                    statusLabel.setText("Backend request failed.");
                }
                finally
                {
                    setBusy(false, statusLabel.getText());
                }
            }
        }.execute();
    }

    private void setBusy(boolean busy, String status)
    {
        askButton.setEnabled(!busy);
        clearButton.setEnabled(!busy);
        questionField.setEnabled(!busy);
        statusLabel.setText(status);
    }

    private void appendMessage(String sender, String message, Color background, List<SourceLink> sources)
    {
        JTextArea textArea = buildMessageText(message, TEXT);
        JPanel card = buildMessageCard(sender, background, textArea, sources);
        conversationPanel.add(card);
        conversationPanel.add(Box.createVerticalStrut(8));
        conversationPanel.revalidate();
        conversationPanel.repaint();
        scrollToBottom();
    }

    private JTextArea buildMessageText(String message, Color color)
    {
        JTextArea area = new JTextArea(message);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(color);
        return area;
    }

    private JPanel buildMessageCard(String sender, Color background, JTextArea textArea, List<SourceLink> sources)
    {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(background);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(background.brighter()),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel senderLabel = new JLabel(sender);
        senderLabel.setForeground(MUTED);
        senderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(senderLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(textArea);

        if (sources != null && !sources.isEmpty())
        {
            card.add(Box.createVerticalStrut(10));
            card.add(buildSourcesRow(sources));
        }

        return card;
    }

    private JPanel buildSourcesRow(List<SourceLink> sources)
    {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setBackground(new Color(0, 0, 0, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (SourceLink source : sources)
        {
            JButton link = new JButton(source.getTitle());
            link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            link.setFocusPainted(false);
            link.setBackground(new Color(217, 185, 120));
            link.setForeground(Color.BLACK);
            link.addActionListener(event -> openLink(source.getUrl()));
            row.add(link);
        }

        return row;
    }

    private void scrollToBottom()
    {
        SwingUtilities.invokeLater(() ->
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum())
        );
    }

    private void openLink(String url)
    {
        if (!Desktop.isDesktopSupported())
        {
            statusLabel.setText("Desktop links are not supported here.");
            return;
        }

        try
        {
            Desktop.getDesktop().browse(URI.create(url));
        }
        catch (IOException exception)
        {
            statusLabel.setText("Could not open source link.");
        }
    }
}
