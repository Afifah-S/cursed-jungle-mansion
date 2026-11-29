package ui;

import engine.GameEngine;
import model.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

//Displays the player's inventory as colored item cards.Each card has a Use button wired to GameEngine.useItem().
public class InventoryPanel extends JPanel
{
    private final GameEngine   engine;
    private final EventLogPanel eventLog;
    private       JPanel        itemListPanel;

    // Type colors
    private static final Color WEAPON_C = new Color(200, 80,  60);
    private static final Color RELIC_C = new Color(150, 80, 200);
    private static final Color CONS_C = new Color(60,  160, 80);
    private static final Color KEY_C = new Color(200, 160, 40);
    private static final Color BG = new Color(18,  14,  9);
    private static final Color CARD_BG = new Color(30,  24,  14);
    private static final Color BORDER = new Color(70,  55,  25);

    public InventoryPanel(GameEngine engine, EventLogPanel eventLog)
    {
        this.engine   = engine;
        this.eventLog = eventLog;
        setLayout(new BorderLayout());
        setBackground(BG);
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(0, 0, 0, 0)));
        buildUI();
    }

    private void buildUI()
    {
        // Header
        JLabel header = new JLabel("  Inventory");
        header.setFont(new Font("Georgia", Font.BOLD, 12));
        header.setForeground(new Color(160, 130, 60));
        header.setBackground(new Color(25, 18, 10));
        header.setOpaque(true);
        header.setBorder(new EmptyBorder(4, 8, 4, 0));
        add(header, BorderLayout.NORTH);

        // Scrollable item list
        itemListPanel = new JPanel();
        itemListPanel.setLayout(new BoxLayout(itemListPanel, BoxLayout.Y_AXIS));
        itemListPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(itemListPanel);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);

        // Type legend at bottom
        add(buildLegend(), BorderLayout.SOUTH);
    }

    /**
     * Rebuild the item list from the player's live inventory.
     * Called by GameFrame after any action that changes inventory.
     */
    public void refresh()
    {
        itemListPanel.removeAll();
        List<Item> inventory = engine.getPlayer().getInventory();

        if (inventory.isEmpty())
        {
            JLabel empty = new JLabel("  No items collected yet.", SwingConstants.LEFT);
            empty.setFont(new Font("Arial", Font.ITALIC, 12));
            empty.setForeground(new Color(90, 75, 50));
            empty.setBorder(new EmptyBorder(10, 8, 0, 0));
            itemListPanel.add(empty);
        }
        else
        {
            for (Item item : inventory)
            {
                itemListPanel.add(buildItemCard(item));
                itemListPanel.add(Box.createVerticalStrut(4));
            }
        }

        itemListPanel.revalidate();
        itemListPanel.repaint();
    }

    //Build one item card panel.
    private JPanel buildItemCard(Item item)
    {
        Color typeColor = typeColor(item);

        JPanel card = new JPanel(new BorderLayout(6, 0));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(typeColor, 1), new EmptyBorder(6, 8, 6, 8)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        // Left: type badge + item name
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setBackground(CARD_BG);

        JLabel badge = new JLabel(typeBadge(item));
        badge.setFont(new Font("Arial", Font.BOLD, 9));
        badge.setForeground(typeColor);

        JLabel name = new JLabel(item.getItemName() + (item.isEquipped() ? " [E]" : ""));
        name.setFont(new Font("Arial", Font.BOLD, 12));
        name.setForeground(item.isEquipped() ? new Color(220, 200, 80) : new Color(210, 190, 150));

        left.add(badge);
        left.add(name);
        card.add(left, BorderLayout.CENTER);

        // Right: Use button
        String btnText = (item instanceof KeyItem) ? "Read" : "Use";
        JButton useBtn = new JButton(btnText);
        useBtn.setFont(new Font("Arial", Font.BOLD, 11));
        useBtn.setBackground(new Color(45, 35, 15));
        useBtn.setForeground(typeColor);
        useBtn.setFocusPainted(false);
        useBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(typeColor), BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        useBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Wire to GameEngine — polymorphic dispatch inside
        int itemId = item.getItemId();
        useBtn.addActionListener(e -> {
            String result = engine.useItem(itemId);
            eventLog.onEvent(result);
            refresh();
        });

        card.add(useBtn, BorderLayout.EAST);
        return card;
    }

    private JPanel buildLegend()
    {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        legend.setBackground(new Color(20, 15, 8));
        legend.add(dot(WEAPON_C, "Weapon"));
        legend.add(dot(RELIC_C,  "Relic"));
        legend.add(dot(CONS_C,   "Consumable"));
        legend.add(dot(KEY_C,    "Key"));
        return legend;
    }

    private JLabel dot(Color c, String text)
    {
        JLabel l = new JLabel("■ " + text);
        l.setFont(new Font("Arial", Font.PLAIN, 10));
        l.setForeground(c);
        return l;
    }

    private Color typeColor(Item item)
    {
        if (item instanceof Weapon)
            return WEAPON_C;
        if (item instanceof Relic)
            return RELIC_C;
        if (item instanceof Consumable)
            return CONS_C;
        if (item instanceof KeyItem)
            return KEY_C;
        return new Color(150, 140, 120);
    }

    private String typeBadge(Item item)
    {
        if (item instanceof Weapon)
            return "WEAPON";
        if (item instanceof Relic)
            return "RELIC";
        if (item instanceof Consumable)
            return "CONSUMABLE";
        if (item instanceof KeyItem)
            return "KEY ITEM";
        return item.getItemType();
    }
}