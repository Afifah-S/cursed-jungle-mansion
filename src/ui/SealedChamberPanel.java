package ui;

import engine.GameEngine;
import model.Item;
import model.Relic;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

public class SealedChamberPanel extends JPanel
{
    private BufferedImage bgImage;
    private final GameEngine engine;
    private final GameFrame gameFrame;
    private final EventLogPanel eventLog;

    private Item selectedRelic = null;

    private final Color[] slotColors = {
            new Color(40, 35, 30),
            new Color(40, 35, 30),
            new Color(40, 35, 30)
    };

    private BufferedImage jadeImg, boneImg, crystalImg;
    private final Rectangle[] slotRects = new Rectangle[3];
    private JPanel relicInventoryPanel;

    private static final Color SLOT_EMPTY = new Color(35, 30, 25);
    private static final Color SLOT_OK = new Color(20, 80, 20);
    private static final Color SLOT_FAIL = new Color(120, 20, 20);
    private static final Color GOLD = new Color(200, 170, 60);
    private static final Color HINT_C = new Color(160, 140, 100);

    public SealedChamberPanel(GameEngine engine, GameFrame gameFrame, EventLogPanel eventLog)
    {
        this.engine = engine;
        this.gameFrame = gameFrame;
        this.eventLog = eventLog;
        setLayout(new BorderLayout());
        setOpaque(false);
        loadRelicImages();
        loadBackgroundImage();
        buildUI();
        addMouseListener(new MouseAdapter()
        {
            @Override public void mouseClicked(MouseEvent e)
            {
                handleSlotClick(e.getX(), e.getY());
            }
        });
        addMouseMotionListener(new MouseMotionAdapter()
        {
            @Override public void mouseMoved(MouseEvent e)
            {
                repaint();
            }
        });
    }

    //Image loading
    private void loadRelicImages()
    {
        jadeImg = loadImg("relic_jade.png");
        boneImg = loadImg("relic_bone.png");
        crystalImg = loadImg("relic_skull.png");
    }

    private BufferedImage loadImg(String name)
    {
        try
        {
            File f = new File("assets/icons/" + name);
            return f.exists() ? ImageIO.read(f) : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private void loadBackgroundImage()
    {
        try
        {
            if (engine.getCurrentRoom() != null)
            {
                String fn = engine.getCurrentRoom().getBgImage();
                if (fn != null && !fn.isBlank())
                {
                    File f = new File("assets/rooms/" + fn);
                    if (f.exists()) bgImage = ImageIO.read(f);
                }
            }
        }
        catch (Exception e)
        {
            bgImage = null;
        }
    }

    public void refreshBackground()
    {
        loadBackgroundImage();
        repaint();
    }

    //UI
    private void buildUI()
    {
        // North: title + hint
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(8, 0, 6, 0));

        JLabel title = new JLabel("THE SEALED CHAMBER — Place the Relics", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 15));
        title.setForeground(GOLD);

        JLabel hint = new JLabel("Select a relic from your inventory, then click a slot to place it",
                SwingConstants.CENTER);
        hint.setFont(new Font("Georgia", Font.ITALIC, 11));
        hint.setForeground(HINT_C);

        topPanel.add(title);
        topPanel.add(hint);
        add(topPanel, BorderLayout.NORTH);

        // South: relic inventory buttons
        relicInventoryPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        relicInventoryPanel.setOpaque(false);
        relicInventoryPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0, 0, 0, 60)),
                new EmptyBorder(8, 10, 8, 10)));
        add(relicInventoryPanel, BorderLayout.SOUTH);

        refreshInventory();
    }

    public void refreshInventory()
    {
        relicInventoryPanel.removeAll();

        JLabel label = new JLabel("Your Relics:  ");
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(HINT_C);
        relicInventoryPanel.add(label);

        List<Item> inventory = engine.getPlayer().getInventory();
        boolean anyRelic = false;

        for (Item item : inventory)
        {
            if (!(item instanceof Relic)) continue;
            anyRelic = true;

            boolean isSel = selectedRelic != null && selectedRelic.getItemId() == item.getItemId();

            JButton btn = new JButton(item.getItemName());
            btn.setFont(new Font("Arial", Font.BOLD, 11));
            btn.setForeground(GOLD);
            btn.setPreferredSize(new Dimension(155, 35));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(isSel ? GOLD : new Color(70, 55, 25), isSel ? 2 : 1),
                    BorderFactory.createEmptyBorder(5, 12, 5, 12)));

            final Item captured = item;
            btn.addActionListener(e -> {
                selectedRelic = (selectedRelic != null && selectedRelic.getItemId() == captured.getItemId())
                        ? null : captured;
                refreshInventory();
                repaint();
            });
            relicInventoryPanel.add(btn);
        }

        if (!anyRelic)
        {
            JLabel none = new JLabel("No relics in inventory yet.");
            none.setFont(new Font("Arial", Font.ITALIC, 12));
            relicInventoryPanel.add(none);
        }

        relicInventoryPanel.revalidate();
        relicInventoryPanel.repaint();
    }

    // Slot click
    private void handleSlotClick(int mx, int my)
    {
        for (int i = 0; i < 3; i++)
        {
            if (slotRects[i] == null || !slotRects[i].contains(mx, my)) continue;

            if (selectedRelic == null)
            {
                eventLog.onEvent("Select a relic from your inventory first.");
                return;
            }
            if (engine.getGameState().getRelicInSlot(i) != 0)
            {
                eventLog.onEvent("This slot already has a relic in it.");
                return;
            }

            String result = engine.placeRelicInSlot(i, selectedRelic.getItemId());
            eventLog.onEvent(result);

            if (result.contains("Correct"))
            {
                slotColors[i] = SLOT_OK;
            }
            else if (result.contains("curse"))
            {
                slotColors[i] = SLOT_FAIL;
                final int si = i;
                Timer t = new Timer(800, ev -> {
                    slotColors[si] = SLOT_EMPTY;
                    repaint();
                });
                t.setRepeats(false);
                t.start();
            }

            selectedRelic = null;
            refreshInventory();
            repaint();

            if (engine.isGameWon())  gameFrame.onGameWon();
            if (engine.isGameOver()) gameFrame.onGameOver();
            return;
        }
    }

    //Graphics + Paint
    @Override
    protected void paintComponent(Graphics g)
    {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int panelW = getWidth();
        int panelH = getHeight();

        int drawX = 0, drawY = 0;
        int drawW = panelW, drawH = panelH;

        if (bgImage != null)
        {
            int imgW = bgImage.getWidth();
            int imgH = bgImage.getHeight();

            double scale = Math.min((double) panelW / imgW, (double) panelH / imgH);
            drawW = (int) Math.round(imgW * scale);
            drawH = (int) Math.round(imgH * scale);

            // center the image
            drawX = (panelW - drawW) / 2;
            drawY = (panelH - drawH) / 2;

            g2d.drawImage(bgImage, drawX, drawY, drawW, drawH, null);
        }

        // Centers of the three oval recesses
        double[] px = {
                0.425, // west altar
                0.530, // central altar
                0.645 // east altar
        };

        // vertical center of the oval recesses
        double py = 0.590;

        // relic size
        double pw = 0.070;
        double ph = 0.130;

        // derive actual slot rects in panel coordinates
        int[] slotCenterX = new int[3];
        int slotCenterY;

        slotCenterY = drawY + (int) Math.round(drawH * py);

        int slotW = (int) Math.round(drawW * pw);
        int slotH = (int) Math.round(drawH * ph);

        for (int i = 0; i < 3; i++)
        {
            slotCenterX[i] = drawX + (int) Math.round(drawW * px[i]);
            int sx = slotCenterX[i] - slotW / 2;
            int sy = slotCenterY- slotH / 2;

            slotRects[i] = new Rectangle(sx, sy, slotW, slotH);
        }

        // draw relics, labels, hover, status using slotRects
        String[][] labelLines = {
                {"WEST",    "ALTAR"},
                {"CENTRAL", "ALTAR"},
                {"EAST",    "ALTAR"}
        };
        String[] expects = {"Jade Serpent", "Bone Mask", "Crystal Skull"};

        g2d.setFont(new Font("Georgia", Font.BOLD, 12));
        FontMetrics labelFm = g2d.getFontMetrics();
        int lineH = labelFm.getHeight();

        int labelTopY = slotCenterY - slotH / 2 - lineH * 2 - 4; // above slots
        int statusY   = slotCenterY + slotH / 2 + 34; // below slots

        for (int i = 0; i < 3; i++)
        {
            Rectangle r = slotRects[i];
            int sx = r.x;
            int sy = r.y;

            int placed = engine.getGameState().getRelicInSlot(i);

            if (placed != 0)
            {
                Color glowC = slotColors[i].equals(SLOT_OK)
                        ? new Color(255, 220, 80, 50)
                        : new Color(180, 40, 40, 55);
                g2d.setColor(glowC);
                g2d.fillOval(sx - 6, sy - 6, slotW + 12, slotH + 12);

                BufferedImage img = getRelicImage(placed);
                if (img != null)
                {
                    g2d.drawImage(img, sx + 4, sy + 8, slotW - 8, slotH - 16, null);
                }

                g2d.setFont(new Font("Arial", Font.BOLD, 20));
                g2d.setColor(new Color(80, 255, 120));
                g2d.drawString("✓", sx + slotW / 2 - 7, sy + slotH + 18);
            }
            else
            {
                if (engine.getGameState().isRelicOrderRevealed() || engine.getGameState().isJournalRead())
                {
                    g2d.setFont(new Font("Arial", Font.ITALIC, 9));
                    g2d.setColor(new Color(190, 170, 120, 140));
                    FontMetrics hFm = g2d.getFontMetrics();
                    int tx = sx + (slotW - hFm.stringWidth(expects[i])) / 2;
                    g2d.drawString(expects[i], tx, sy + slotH + 14);
                }
            }

            // two-line labels
            g2d.setFont(new Font("Georgia", Font.BOLD, 12));
            g2d.setColor(GOLD);
            FontMetrics lFm = g2d.getFontMetrics();

            String line1 = labelLines[i][0];
            String line2 = labelLines[i][1];

            int lx1 = sx + (slotW - lFm.stringWidth(line1)) / 2;
            int lx2 = sx + (slotW - lFm.stringWidth(line2)) / 2;

            g2d.drawString(line1, lx1, labelTopY + lineH);
            g2d.drawString(line2, lx2, labelTopY + lineH * 2);

            // hover highlight
            Point mouse = getMousePosition();
            if (selectedRelic != null && r.contains(mouse != null ? mouse : new Point(-1, -1)))
            {
                g2d.setColor(new Color(255, 220, 100, 70));
                g2d.setStroke(new BasicStroke(2.5f));
                g2d.drawRoundRect(sx - 4, sy - 4, slotW + 8, slotH + 8, 18, 18);
                g2d.setStroke(new BasicStroke(1f));
            }
        }

        // status line
        int correct = engine.getGameState().getCorrectPlacements();
        String status = correct == 3
                ? "All relics placed correctly!  The door is opening..."
                : "Correctly placed:  " + correct + " / 3";

        g2d.setFont(new Font("Georgia", Font.BOLD, 13));
        FontMetrics sFm = g2d.getFontMetrics();
        int sw = sFm.stringWidth(status) + 24;
        int sh = sFm.getHeight() + 8;
        int sx2 = (panelW - sw) / 2;

        g2d.setColor(new Color(10, 8, 5, 210));
        g2d.fillRoundRect(sx2, statusY - sFm.getAscent() - 4, sw, sh, 10, 10);

        g2d.setColor(correct == 3
                ? new Color(60, 180, 60, 180)
                : new Color(100, 80, 30, 180));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(sx2, statusY - sFm.getAscent() - 4, sw, sh, 10, 10);

        g2d.setColor(correct == 3
                ? new Color(80, 220, 80)
                : new Color(200, 175, 110));
        g2d.drawString(status, sx2 + 12, statusY);

        g2d.dispose();
    }

    private BufferedImage getRelicImage(int itemId)
    {
        switch (itemId)
        {
            case 7:  return jadeImg;
            case 8:  return boneImg;
            case 9:  return crystalImg;
            default: return null;
        }
    }
}
