package ui;

import interfaces.GameEventListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

//Scrollable text area showing all game events.Implements GameEventListener so GameEngine can send messages here.
public class EventLogPanel extends JPanel implements GameEventListener
{
    private JTextArea   logArea;
    private JScrollPane scrollPane;

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Colors
    private static final Color BG_DARK = new Color(15, 12, 8);
    private static final Color TEXT    = new Color(190, 175, 140);
    private static final Color BORDER  = new Color(70, 55, 25);
    private static final Color HDR_BG  = new Color(25, 18, 10);

    public EventLogPanel()
    {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(0, 0, 0, 0)));
        buildUI();
    }

    private void buildUI()
    {
        // Header
        JLabel header = new JLabel("  Event Log");
        header.setFont(new Font("Georgia", Font.BOLD, 12));
        header.setForeground(new Color(160, 130, 60));
        header.setBackground(HDR_BG);
        header.setOpaque(true);
        header.setBorder(new EmptyBorder(4, 8, 4, 0));
        add(header, BorderLayout.NORTH);

        // Non-editable text area
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(BG_DARK);
        logArea.setForeground(TEXT);
        logArea.setCaretColor(TEXT);
        logArea.setBorder(new EmptyBorder(6, 8, 6, 8));

        // JScrollPane wrapping the text area
        scrollPane = new JScrollPane(logArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG_DARK);
        add(scrollPane, BorderLayout.CENTER);

        // Clear button
        JButton clearBtn = new JButton("Clear");
        clearBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        clearBtn.setBackground(new Color(35, 28, 15));
        clearBtn.setForeground(new Color(140, 120, 70));
        clearBtn.setFocusPainted(false);
        clearBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        clearBtn.addActionListener(e -> logArea.setText(""));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        bottom.setBackground(new Color(20, 15, 8));
        bottom.add(clearBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    //Called by GameEngine when a game event occurs.Implements GameEventListener interface.
    // Uses invokeLater — safe to call from any thread (incl. SwingWorker).

    @Override
    public void onEvent(String message)
    {
        SwingUtilities.invokeLater(() -> {
            String time = LocalTime.now().format(TIME_FMT);
            logArea.append("[" + time + "] " + message + "\n");
            // Auto-scroll to bottom
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    //Append a system message (e.g. "Game saved") in a distinct style.
    public void appendSystem(String message)
    {
        SwingUtilities.invokeLater(() -> {
            logArea.append("--- " + message + " ---\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    //Returns the full log text — used by FileExporter.
    public String getLogText()
    {
        return logArea.getText();
    }
}