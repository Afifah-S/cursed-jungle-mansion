package ui;

import model.Player;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

//Displays player health, energy, level, score, and relic count.
public class StatsPanel extends JPanel
{
    private final Player player;

    // Swing components
    private JProgressBar healthBar;
    private JProgressBar energyBar;
    private JLabel scoreLabel;
    private JLabel relicsLabel;
    private JLabel roomLabel;
    private JLabel nameLabel;

    // Colors
    private static final Color BG = new Color(20, 16, 10);
    private static final Color HEALTH_C = new Color(180, 50, 50);
    private static final Color ENERGY_C = new Color(50, 120, 200);
    private static final Color GOLD = new Color(200, 170, 80);
    private static final Color MUTED = new Color(130, 110, 80);
    private static final Color RELIC_C = new Color(150, 80, 200);
    private static final Color BORDER = new Color(80, 60, 30);

    public StatsPanel(Player player)
    {
        this.player = player;
        setBackground(BG);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 12, 10, 12)));
        setLayout(new GridBagLayout());
        buildUI();
    }

    private void buildUI()
    {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 2, 3, 2);

        // Player name
        nameLabel = new JLabel(player.getPlayerName());
        nameLabel.setFont(new Font("Georgia", Font.BOLD, 14));
        nameLabel.setForeground(GOLD);
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 2;
        add(nameLabel, g);

        // Separator
        g.gridy = 1;
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        add(sep, g);

        // Health bar
        g.gridwidth = 1;
        g.gridy = 2;
        g.gridx = 0;
        g.weightx = 0;
        add(statLabel("HP"), g);
        g.gridx = 1;
        g.weightx = 1;
        healthBar = makeBar(player.getHealth(), player.getMaxHealth(), HEALTH_C);
        add(healthBar, g);

        // Energy bar
        g.gridx = 0;
        g.gridy = 3;
        g.weightx = 0;
        add(statLabel("EN"), g);
        g.gridx = 1;
        g.weightx = 1;
        energyBar = makeBar(player.getEnergy(), player.getMaxEnergy(), ENERGY_C);
        add(energyBar, g);

        // Level
        g.gridx = 0;
        g.gridy = 4;
        g.gridwidth = 2;

        // Score
        g.gridy = 5;
        scoreLabel = infoLabel("Score: " + player.getScore());
        add(scoreLabel, g);

        // Relics
        g.gridy = 6;
        relicsLabel = new JLabel(relicDots());
        relicsLabel.setFont(new Font("Arial", Font.BOLD, 12));
        relicsLabel.setForeground(RELIC_C);
        add(relicsLabel, g);

        // Current room
        g.gridy = 7;
        roomLabel = new JLabel("Room: loading...");
        roomLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        roomLabel.setForeground(new Color(100, 85, 60));
        add(roomLabel, g);
    }

    //Refresh all stat displays.Called by GameFrame after every action.
    public void refresh(String currentRoomName)
    {
        // Update health bar
        healthBar.setMaximum(player.getMaxHealth());
        healthBar.setValue(player.getHealth());
        healthBar.setString(player.getHealth() + "/" + player.getMaxHealth());
        healthBar.setForeground(player.getHealth() <= 30 ? new Color(220, 30, 30) : HEALTH_C);

        // Update energy bar
        energyBar.setMaximum(player.getMaxEnergy());
        energyBar.setValue(player.getEnergy());
        energyBar.setString(player.getEnergy() + "/" + player.getMaxEnergy());

        // Update labels
        scoreLabel.setText("Score: "  + player.getScore());
        relicsLabel.setText(relicDots());
        roomLabel.setText("Room: " + currentRoomName);

        repaint();
    }

    //Helpers
    private JProgressBar makeBar(int val, int max, Color color)
    {
        JProgressBar bar = new JProgressBar(0, max);
        bar.setValue(val);
        bar.setStringPainted(true);
        bar.setString(val + "/" + max);
        bar.setForeground(color);
        bar.setBackground(new Color(40, 30, 18));
        bar.setFont(new Font("Arial", Font.PLAIN, 11));
        bar.setBorder(BorderFactory.createLineBorder(new Color(70, 55, 30)));
        return bar;
    }

    private JLabel statLabel(String text)
    {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 11));
        l.setForeground(MUTED);
        return l;
    }

    private JLabel infoLabel(String text)
    {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, 12));
        l.setForeground(MUTED);
        return l;
    }

    private String relicDots()
    {
        int found = player.getRelicsFound();
        return "Relics: " +
                (found > 0 ? "● " : "○ ") +
                (found > 1 ? "● " : "○ ") +
                (found > 2 ? "●"  : "○");
    }
}