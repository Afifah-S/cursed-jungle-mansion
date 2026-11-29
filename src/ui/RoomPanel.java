package ui;

import engine.GameEngine;
import model.Item;
import model.ItemOverlay;
import model.Room;
import util.ItemPositionConfig;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The main game view. Renders:
 *   1. Room background PNG (full panel)
 *   2. Item overlay PNGs at configured positions on top of background
 *   3. Hover glow effect when mouse is over an item
 *   4. Compass-style exit navigation buttons
 *   5. Room description text overlay
 *
 * Item pickup flow:
 *   - Player clicks on item image in room
 *   - RoomPanel detects click inside item's Rectangle bounds
 *   - Calls GameEngine.takeItem(itemId)
 *   - Sets ItemOverlay.visible = false → item no longer drawn
 *   - GameFrame.refreshAll() updates InventoryPanel to show new item
 */
public class RoomPanel extends JPanel
{
    private final GameEngine engine;
    private final GameFrame  gameFrame;

    // Room background
    private BufferedImage bgImage;

    // Item overlays: items sitting in the room
    // Each ItemOverlay holds the item + its position + its PNG image
    private List<ItemOverlay> itemOverlays = new ArrayList<>();

    // Exit buttons
    private final HashMap<String, JButton> exitButtons = new HashMap<>();

    // Description area
    private JTextArea descArea;

    // Canvas reference dimensions
    // All item positions are defined in this reference space.
    // Scaled to actual panel size at paint time.
    private static final int REF_W = 800;
    private static final int REF_H = 450;

    // Colors
    private static final Color BG = new Color(15, 12, 8);
    private static final Color OVERLAY  = new Color(0, 0, 0, 130);
    private static final Color EXIT_ON  = new Color(50, 38, 18);
    private static final Color EXIT_FG  = new Color(200, 170, 90);
    private static final Color EXIT_BDR = new Color(110, 85, 35);
    private static final Color EXIT_OFF = new Color(25, 20, 12);
    private static final Color GLOW_CLR = new Color(255, 220, 80, 80);
    private static final Color HINT_CLR = new Color(255, 255, 255, 160);

    // Canvas panel (inner)
    private JPanel canvas;

    public RoomPanel(GameEngine engine, GameFrame gameFrame)
    {
        this.engine    = engine;
        this.gameFrame = gameFrame;
        setLayout(new BorderLayout());
        setBackground(BG);
        buildUI();
    }

    // UI Construction
    private void buildUI()
    {
        // North: room name header
        JLabel roomHeader = new JLabel("", SwingConstants.CENTER);
        roomHeader.setName("roomHeader");
        roomHeader.setFont(new Font("Georgia", Font.BOLD, 15));
        roomHeader.setForeground(new Color(200, 170, 90));
        roomHeader.setBackground(new Color(12, 9, 5));
        roomHeader.setOpaque(true);
        roomHeader.setBorder(new EmptyBorder(7, 10, 7, 10));
        add(roomHeader, BorderLayout.NORTH);

        // Center: canvas — paints background + item overlays
        canvas = new JPanel()
        {
            @Override
            protected void paintComponent(Graphics g)
            {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                drawBackground(g2d);
                drawItemOverlays(g2d);

                g2d.dispose();
            }
        };
        canvas.setOpaque(false);
        canvas.setBackground(BG);
        canvas.setLayout(new BorderLayout());
        canvas.setPreferredSize(new Dimension(500, 300));

        // Mouse listeners on the canvas for item click/hover
        canvas.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent e)
            {handleItemClick(e.getX(), e.getY());
            }
        });

        canvas.addMouseMotionListener(new MouseMotionAdapter()
        {
            @Override
            public void mouseMoved(MouseEvent e)
            {handleItemHover(e.getX(), e.getY());
            }
        });

        // Description text overlay at bottom of canvas
        descArea = new JTextArea();
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(new Font("Georgia", Font.ITALIC, 13));
        descArea.setForeground(new Color(215, 200, 170));
        descArea.setOpaque(false);
        descArea.setBorder(new EmptyBorder(6, 12, 6, 12));

        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(null);
        descScroll.setOpaque(false);
        descScroll.getViewport().setOpaque(false);
        descScroll.setPreferredSize(new Dimension(0, 50));
        canvas.add(descScroll, BorderLayout.SOUTH);

        add(canvas, BorderLayout.CENTER);

        // South: compass + item label hint
        JPanel south = new JPanel(new BorderLayout(0, 4));
        south.setBackground(BG);
        south.setBorder(new EmptyBorder(6, 8, 8, 8));
        south.add(buildCompass(), BorderLayout.CENTER);

        add(south, BorderLayout.SOUTH);
    }

    //Drawings
    /**
     * Draw the room background PNG scaled to fill the canvas.
     * Falls back to atmospheric Graphics2D shapes if no image.
     */
    private void drawBackground(Graphics2D g2d)
    {
        int w = canvas.getWidth();
        int h = canvas.getHeight();

        if (bgImage != null)
        {
            g2d.drawImage(bgImage, 0, 0, w, h, null);
            // Dark overlay so text/items are readable over the image
            g2d.setColor(OVERLAY);
            g2d.fillRect(0, 0, w, h);
        }
        else
        {
            g2d.setColor(new Color(18, 14, 8));
            g2d.fillRect(0, 0, w, h);
            drawAtmosphereFallback(g2d, w, h);
        }
    }

    /**
     * Draw all visible item overlay PNGs on top of the background.
     * For each visible ItemOverlay:
     *   1. Scale its reference-space bounds to panel pixel space
     *   2. If hovered: draw a gold glow halo behind the item
     *   3. Draw the item PNG inside the scaled bounds
     *   4. If hovered: draw a white "click to pick up" hint label
     */
    private void drawItemOverlays(Graphics2D g2d)
    {
        int w = canvas.getWidth();
        int h = canvas.getHeight();

        for (ItemOverlay overlay : itemOverlays)
        {
            if (!overlay.isVisible()) continue;

            Rectangle r = overlay.getDrawRect(w, h);

            // Draw glow halo when hovered
            if (overlay.isHovered())
            {
                // Soft gold glow behind item
                g2d.setColor(GLOW_CLR);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
                int pad = 12;
                g2d.fillOval(r.x - pad, r.y - pad, r.width + pad * 2, r.height + pad * 2);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }

            // Draw item PNG
            if (overlay.getImage() != null)
            {
                g2d.drawImage(overlay.getImage(), r.x, r.y, r.width, r.height, null);
            }
            else
            {
                // Fallback if PNG not loaded: draw colored circle
                g2d.setColor(new Color(200, 170, 60, 180));
                g2d.fillOval(r.x, r.y, r.width, r.height);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 10));
                g2d.drawString("?", r.x + r.width / 2 - 3, r.y + r.height / 2 + 4);
            }

            // Draw hover hint label
            if (overlay.isHovered())
            {
                String label = overlay.getItem().getItemName();
                g2d.setFont(new Font("Georgia", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int lw = fm.stringWidth(label) + 10;
                int lh = fm.getHeight() + 4;
                int lx = r.x + r.width / 2 - lw / 2;
                int ly = r.y - lh - 4;

                // Clamp label inside canvas
                lx = Math.max(4, Math.min(lx, w - lw - 4));
                ly = Math.max(4, ly);

                // Background pill
                g2d.setColor(new Color(20, 15, 8, 210));
                g2d.fillRoundRect(lx, ly, lw, lh, 6, 6);
                g2d.setColor(new Color(180, 150, 60));
                g2d.drawRoundRect(lx, ly, lw, lh, 6, 6);

                // Label text
                g2d.setColor(HINT_CLR);
                g2d.drawString(label, lx + 5, ly + fm.getAscent() + 2);

                // "Click to pick up" sub-hint
                g2d.setFont(new Font("Arial", Font.ITALIC, 10));
                g2d.setColor(new Color(160, 140, 100, 200));
                g2d.drawString("click to pick up", r.x + r.width / 2 - 38, r.y + r.height + 14);
            }
        }
    }

    //Atmospheric fallback when no background image is loaded.
    private void drawAtmosphereFallback(Graphics2D g2d, int w, int h)
    {
        g2d.setColor(new Color(18, 36, 10, 100));
        g2d.fillOval(-40, -30, 220, 140);
        g2d.fillOval(w - 160, -20, 210, 130);
        g2d.fillOval(w / 2 - 100, -40, 220, 120);
        g2d.setColor(new Color(22, 45, 12, 90));
        g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2d.drawLine(80, 0, 70, h);
        g2d.drawLine(w - 80, 0, w - 70, h);
        g2d.drawLine(w / 2, 0, w / 2 + 10, h / 2);
        g2d.setColor(new Color(30, 22, 10, 50));
        g2d.fillOval(w / 2 - 120, h - 40, 240, 50);
    }

    //Mouse Interactions
    /**
     * Called when player clicks on the canvas.
     * Checks if click is inside any visible item's bounds.
     * If yes, calls GameEngine.takeItem() and hides the overlay.
     */
    private void handleItemClick(int mouseX, int mouseY)
    {
        int w = canvas.getWidth();
        int h = canvas.getHeight();

        for (ItemOverlay overlay : itemOverlays)
        {
            if (!overlay.isVisible())
                continue;

            Rectangle bounds = overlay.getScaledBounds(w, h);
            if (bounds.contains(mouseX, mouseY))
            {
                // Player clicked this item — pick it up
                int itemId = overlay.getItem().getItemId();
                String result = engine.takeItem(itemId);

                // Hide the overlay immediately
                overlay.setVisible(false);
                overlay.setHovered(false);

                // Tell GameFrame to refresh inventory + stats
                gameFrame.onItemPickedUp(result);

                canvas.repaint();
                break;
            }
        }
    }

    /**
     * Called when mouse moves over the canvas.
     * Updates hovered state on item overlays for glow effect.
     */
    private void handleItemHover(int mouseX, int mouseY)
    {
        int w = canvas.getWidth();
        int h = canvas.getHeight();
        boolean anyHovered = false;

        for (ItemOverlay overlay : itemOverlays)
        {
            if (!overlay.isVisible())
                continue;
            Rectangle bounds = overlay.getScaledBounds(w, h);
            boolean over = bounds.contains(mouseX, mouseY);
            overlay.setHovered(over);
            if (over)
                anyHovered = true;
        }

        // Change cursor to hand when over an item
        canvas.setCursor(anyHovered ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        canvas.repaint();
    }

    //Compass
    //North / South / East / West / Look buttons in a 3x3 grid.
    private JPanel buildCompass()
    {
        JPanel compass = new JPanel(new GridBagLayout());
        compass.setBackground(BG);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);

        String[] dirs = {"NORTH", "WEST", "EAST", "SOUTH"};
        String[] labels = {"▲ N", "◀ W", "E ▶", "▼ S"};
        int[] gx = {1, 0, 2, 1};
        int[] gy = {0, 1, 1, 2};

        for (int i = 0; i < dirs.length; i++)
        {
            String dir  = dirs[i];
            JButton btn = makeExitButton(labels[i], dir);
            exitButtons.put(dir, btn);
            g.gridx = gx[i];
            g.gridy = gy[i];
            compass.add(btn, g);
        }

        g.gridx = 1;
        g.gridy = 1;
        JButton look = new JButton("Look");
        styleBtn(look, new Color(38, 32, 18), new Color(160, 140, 80), new Color(78, 62, 28));
        look.addActionListener(e -> gameFrame.handleLook());
        compass.add(look, g);

        return compass;
    }

    private JButton makeExitButton(String label, String dir)
    {
        JButton btn = new JButton(label);
        styleBtn(btn, EXIT_ON, EXIT_FG, EXIT_BDR);
        btn.setEnabled(false);
        btn.addActionListener(e -> gameFrame.handleMove(dir));
        return btn;
    }

    private void styleBtn(JButton b, Color bg, Color fg, Color bdr)
    {
        b.setFont(new Font("Arial", Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(65, 32));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bdr),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Called by GameFrame after every player action.
     * Reloads background image, rebuilds item overlays,
     * updates exit buttons and description.
     */
    public void refresh()
    {
        Room room = engine.getCurrentRoom();
        if (room == null)
            return;

        // Update room name header
        Component north = ((BorderLayout) getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (north instanceof JLabel)
        {
            ((JLabel) north).setText(room.getRoomName() + "   |   Floor " + room.getFloorNumber());
        }

        // Load background PNG
        loadBgImage(room.getBgImage());

        // Update description
        descArea.setText(room.getDescription());

        // Enable/disable exit buttons
        for (Map.Entry<String, JButton> entry : exitButtons.entrySet())
        {
            boolean has = room.getExit(entry.getKey()) != null;
            JButton btn = entry.getValue();
            btn.setEnabled(has);
            btn.setBackground(has ? EXIT_ON  : EXIT_OFF);
            btn.setForeground(has ? EXIT_FG  : new Color(55, 45, 30));
        }

        // Rebuild item overlays for this room
        buildItemOverlays(room);

        canvas.repaint();
        repaint();
    }

    /**
     * Build ItemOverlay objects for all items currently in this room.
     * Loads the item PNG from assets/icons/ for each item.
     * Positions come from ItemPositionConfig.
     * Items already picked up by this player are not shown because GameEngine only returns items not in player inventory.
     */
    private void buildItemOverlays(Room room)
    {
        itemOverlays.clear();

        // Get configured positions for this room
        Map<Integer, List<int[]>> allPositions = ItemPositionConfig.getRoomItemPositions();
        List<int[]> positions = allPositions.get(room.getRoomId());

        if (positions == null || positions.isEmpty())
            return;

        // Match positions to actual items in the room
        for (int[] pos : positions)
        {
            int itemId = pos[0];
            int x = pos[1], y = pos[2], w = pos[3], h = pos[4];

            // Find this item in the room's item list
            Item matchedItem = null;
            for (Item item : room.getItemsInRoom())
            {
                if (item.getItemId() == itemId)
                {
                    matchedItem = item;
                    break;
                }
            }

            // Only create overlay if item is still in the room
            if (matchedItem != null)
            {
                ItemOverlay overlay = new ItemOverlay(matchedItem, x, y, w, h);
                overlay.setImage(loadItemImage(matchedItem.getIconFile()));
                itemOverlays.add(overlay);
            }
        }
    }

    //Load background PNG from assets/rooms/. Falls back to null (atmosphere drawing) if not found.
    private void loadBgImage(String filename)
    {
        if (filename == null || filename.isBlank())
        {
            bgImage = null;
            return;
        }
        try
        {
            File f = new File("assets/rooms/" + filename);
            bgImage = f.exists() ? ImageIO.read(f) : null;
        }
        catch (Exception e)
        {
            bgImage = null;
        }
    }

    /**
     * Load item icon PNG from assets/icons/.
     * Returns null if file not found — fallback drawn in drawItemOverlays().
     */
    private BufferedImage loadItemImage(String iconFile)
    {
        if (iconFile == null || iconFile.isBlank()) return null;
        try
        {
            File f = new File("assets/icons/" + iconFile);
            return f.exists() ? ImageIO.read(f) : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    public void clearSelection()
    {
        for (ItemOverlay overlay : itemOverlays)
        {
            overlay.setHovered(false);
        }
        canvas.repaint();
    }
}