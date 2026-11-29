package ui;

import engine.GameEngine;
import model.Player;
import model.Item;
import model.Relic;
import util.FileExporter;
import util.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;

/**
 * Main game window. Contains all panels and handles all cross-panel communication.
 *   - Item selection system (click item in room → context panel appears)
 *   - SealedChamberPanel shown when player is in room 9
 *   - onItemPickedUp() callback from RoomPanel
 *   - onGameWon() / onGameOver() called from GameEngine
 *   - Journal popup dialog
 *   - New Game reset with run history
 */
public class GameFrame extends JFrame
{
    //Game objects
    private final Player player;
    private final GameEngine engine;

    // UI panels
    private RoomPanel roomPanel;
    private StatsPanel statsPanel;
    private InventoryPanel inventoryPanel;
    private EventLogPanel eventLogPanel;
    private LeaderboardPanel leaderboardPanel;
    private SealedChamberPanel chamberPanel;
    private JTabbedPane tabPane;

    // Center card layout: switches between room and chamber
    private JPanel centerCards;
    private CardLayout cardLayout;
    private static final String CARD_ROOM = "ROOM";
    private static final String CARD_CHAMBER = "CHAMBER";

    // Item context panel (shown when item selected in room)
    private JPanel itemContextPanel;
    private JLabel itemContextName;
    private JLabel itemContextDesc;
    private JButton itemContextUse;
    private JButton itemContextDismiss;
    private Item contextItem = null;

    // Colors
    private static final Color BG = new Color(12, 10, 6);
    private static final Color GOLD = new Color(180, 145, 55);

    public GameFrame(Player player)
    {
        this.player = player;
        this.engine = new GameEngine(player);
        initUI();
        startGame();
    }

    // UI Construction
    private void initUI()
    {
        setTitle("Cursed Jungle Mansion  —  " + player.getPlayerName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1060, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter()
        {
            @Override public void windowClosing(WindowEvent e)
            {
                int c = JOptionPane.showConfirmDialog(GameFrame.this,
                        "Save before quitting?", "Exit", JOptionPane.YES_NO_CANCEL_OPTION);
                if (c == JOptionPane.YES_OPTION)
                {
                    performSave(1); System.exit(0);
                }
                else if (c == JOptionPane.NO_OPTION)
                {
                    System.exit(0);
                }
            }
        });

        setJMenuBar(buildMenuBar());

        // Build panels
        eventLogPanel = new EventLogPanel();
        statsPanel = new StatsPanel(player);
        inventoryPanel = new InventoryPanel(engine, eventLogPanel);
        roomPanel = new RoomPanel(engine, this);
        chamberPanel = new SealedChamberPanel(engine, this, eventLogPanel);
        leaderboardPanel = new LeaderboardPanel();

        // CardLayout switches between room view and chamber puzzle
        cardLayout = new CardLayout();
        centerCards = new JPanel(cardLayout);
        centerCards.setBackground(BG);
        centerCards.add(roomPanel, CARD_ROOM);
        centerCards.add(chamberPanel, CARD_CHAMBER);

        // Item context panel (hidden by default)
        buildItemContextPanel();

        // Center area: room/chamber cards + item context + sidebar
        JPanel centerArea = new JPanel(new BorderLayout(6, 4));
        centerArea.setBackground(BG);
        centerArea.setBorder(new EmptyBorder(6, 6, 0, 6));
        centerArea.add(centerCards, BorderLayout.CENTER);
        centerArea.add(itemContextPanel,  BorderLayout.SOUTH);

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout(0, 6));
        sidebar.setBackground(BG);
        sidebar.setPreferredSize(new Dimension(245, 0));
        statsPanel.setPreferredSize(new Dimension(245, 210));
        sidebar.add(statsPanel, BorderLayout.NORTH);
        sidebar.add(inventoryPanel, BorderLayout.CENTER);

        // Right split
        JPanel right = new JPanel(new BorderLayout(6, 0));
        right.setBackground(BG);
        right.add(centerArea, BorderLayout.CENTER);
        right.add(sidebar, BorderLayout.EAST);

        eventLogPanel.setPreferredSize(new Dimension(0, 150));

        JPanel gameTab = new JPanel(new BorderLayout(0, 4));
        gameTab.setBackground(BG);
        gameTab.add(right, BorderLayout.CENTER);
        gameTab.add(eventLogPanel, BorderLayout.SOUTH);

        tabPane = new JTabbedPane(JTabbedPane.BOTTOM);
        tabPane.setBackground(BG);
        tabPane.setForeground(GOLD);
        tabPane.setFont(new Font("Arial", Font.PLAIN, 12));
        tabPane.addTab("  Game  ", gameTab);
        tabPane.addTab("  Leaderboard  ", leaderboardPanel);
        tabPane.addChangeListener(e -> {
            if (tabPane.getSelectedIndex() == 1)
                leaderboardPanel.loadData();
        });

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        content.add(tabPane, BorderLayout.CENTER);
        setContentPane(content);
        setupKeyboardControls();
        setVisible(true);
    }

    // Item context panel
    /**
     * Small panel shown at the bottom of the room view when an item is selected.
     * Shows name, description, Use and Dismiss buttons.
     * Hidden by default.
     */
    private void buildItemContextPanel()
    {
        itemContextPanel = new JPanel(new BorderLayout(8, 0));
        itemContextPanel.setBackground(new Color(22, 18, 10));
        itemContextPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(80, 62, 22)),
                new EmptyBorder(8, 12, 8, 12)));
        itemContextPanel.setVisible(false);

        // Left: name + description
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setBackground(new Color(22, 18, 10));

        itemContextName = new JLabel("Item Name");
        itemContextName.setFont(new Font("Georgia", Font.BOLD, 13));
        itemContextName.setForeground(GOLD);

        itemContextDesc = new JLabel("Description");
        itemContextDesc.setFont(new Font("Arial", Font.ITALIC, 11));
        itemContextDesc.setForeground(new Color(160, 140, 100));

        textPanel.add(itemContextName);
        textPanel.add(itemContextDesc);
        itemContextPanel.add(textPanel, BorderLayout.CENTER);

        // Right: buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btnPanel.setBackground(new Color(22, 18, 10));

        itemContextUse = ctxButton("Pick Up", new Color(50, 120, 50), new Color(100, 200, 100));
        itemContextUse.addActionListener(e -> pickUpSelectedItem());

        itemContextDismiss = ctxButton("Dismiss", new Color(60, 40, 15), new Color(160, 130, 70));
        itemContextDismiss.addActionListener(e -> dismissItemContext());

        btnPanel.add(itemContextUse);
        btnPanel.add(itemContextDismiss);
        itemContextPanel.add(btnPanel, BorderLayout.EAST);
    }

    /**
     * Show item context panel with the selected item's details.
     * Called by RoomPanel when a player clicks on an item in the room.
     */
    public void showItemContext(Item item)
    {
        contextItem = item;
        itemContextName.setText(item.getItemName() + "  [" + item.getItemType() + "]");
        itemContextDesc.setText(item.getDescription());
        itemContextPanel.setVisible(true);
        itemContextPanel.revalidate();
        itemContextPanel.repaint();
    }

    //Pick up the currently context-selected item.
    private void pickUpSelectedItem()
    {
        if (contextItem == null) return;
        String result = engine.takeItem(contextItem.getItemId());
        eventLogPanel.onEvent(result);
        dismissItemContext();
        refreshAll();

        // If journal — show popup
        if (result.startsWith("JOURNAL_READ:"))
        {
            showJournalPopup(result.substring("JOURNAL_READ:".length()));
        }
    }

    //Hide the item context panel.
    public void dismissItemContext()
    {
        contextItem = null;
        itemContextPanel.setVisible(false);
        roomPanel.clearSelection();
        repaint();
    }

    // Callbacks from RoomPanel / GameEngine

    /**
     * Called by RoomPanel when an item overlay is clicked.
     * Instead of immediately picking up, shows context panel first.
     */
    public void onItemOverlayClicked(Item item)
    {
        showItemContext(item);
    }

    //Called after item is picked up (from context panel button).
    public void onItemPickedUp(String result)
    {
        eventLogPanel.onEvent(result);
        dismissItemContext();
        refreshAll();
        if (result.startsWith("JOURNAL_READ:"))
        {
            showJournalPopup(result.substring("JOURNAL_READ:".length()));
        }
    }

    //Called by GameEngine when game is won.
    public void onGameWon()
    {
        refreshAll();
        showWinDialog();
    }

    //Called by GameEngine when player dies.
    public void onGameOver()
    {
        refreshAll();
        showGameOverDialog();
    }

    // Public handlers called by RoomPanel
    public void handleMove(String direction)
    {
        if (engine.isGameOver() || engine.isGameWon())
            return;
        dismissItemContext();
        String result = engine.move(direction);
        eventLogPanel.onEvent(result);
        refreshAll();

        // Switch to chamber puzzle panel when entering room 9
        if (engine.getCurrentRoom() != null && engine.getCurrentRoom().getRoomId() == 9)
        {
            chamberPanel.refreshBackground();
            chamberPanel.refreshInventory();

            cardLayout.show(centerCards, CARD_CHAMBER);
        }
        else
        {
            cardLayout.show(centerCards, CARD_ROOM);
        }

        if (engine.isGameWon())  showWinDialog();
        if (engine.isGameOver()) showGameOverDialog();
    }

    public void handleLook()
    {
        eventLogPanel.onEvent(engine.look());
    }

    // Journal popup
    //Shows a scrollable popup dialog with the journal text.
    private void showJournalPopup(String text)
    {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFont(new Font("Georgia", Font.PLAIN, 13));
        area.setBackground(new Color(20, 16, 10));
        area.setForeground(new Color(200, 180, 140));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setMargin(new Insets(10, 14, 10, 14));
        area.setPreferredSize(new Dimension(420, 260));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(100, 80, 40)));

        JOptionPane.showMessageDialog(this, scroll, "Hunter's Journal", JOptionPane.INFORMATION_MESSAGE);
    }

    // Use item from inventory
    //Called by InventoryPanel Use button. Applies item effect and checks for journal popup.
    public void handleUseItem(int itemId)
    {
        String result = engine.useItem(itemId);

        if (result.startsWith("JOURNAL_READ:"))
        {
            showJournalPopup(result.substring("JOURNAL_READ:".length()));
            eventLogPanel.onEvent("You read the Hunter's Journal.");
        }
        else
        {
            eventLogPanel.onEvent(result);
        }

        refreshAll();

        if (engine.isGameWon())
            showWinDialog();
        if (engine.isGameOver())
            showGameOverDialog();
    }

    // Keyboard navigation
    private void setupKeyboardControls()
    {
        JRootPane rootPane = getRootPane();

        InputMap inputMap = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = rootPane.getActionMap();

        // UP ARROW → NORTH
        inputMap.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0),
                "moveNorth"
        );
        actionMap.put(
                "moveNorth",
                new AbstractAction()
                {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        handleMove("NORTH");
                    }
                }
        );
        // DOWN ARROW → SOUTH
        inputMap.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),
                "moveSouth"
        );

        actionMap.put(
                "moveSouth",
                new AbstractAction()
                {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        handleMove("SOUTH");
                    }
                }
        );
        // LEFT ARROW → WEST
        inputMap.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),
                "moveWest"
        );
        actionMap.put(
                "moveWest",
                new AbstractAction()
                {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        handleMove("WEST");
                    }
                }
        );
        // RIGHT ARROW → EAST
        inputMap.put(
                KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0),
                "moveEast"
        );
        actionMap.put(
                "moveEast",
                new AbstractAction()
                {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        handleMove("EAST");
                    }
                }
        );
    }

    //Menu Bar
    private JMenuBar buildMenuBar()
    {
        JMenuBar bar = new JMenuBar();
        bar.setBackground(new Color(20, 15, 8));
        bar.setBorder(BorderFactory.createLineBorder(new Color(55, 42, 14)));

        JMenu gameMenu = menuHead("Game");

        JMenuItem save1 = menuItem("Save Game — Slot 1");
        JMenuItem save2 = menuItem("Save Game — Slot 2");
        JMenuItem save3 = menuItem("Save Game — Slot 3");
        JMenuItem load1 = menuItem("Load Game — Slot 1");
        JMenuItem load2 = menuItem("Load Game — Slot 2");
        JMenuItem load3 = menuItem("Load Game — Slot 3");
        JMenuItem export  = menuItem("Export game log...");
        JMenuItem newGame = menuItem("New Game (reset progress)");
        JMenuItem quit = menuItem("Quit");

        save1.addActionListener(e -> performSave(1));
        save2.addActionListener(e -> performSave(2));
        save3.addActionListener(e -> performSave(3));
        load1.addActionListener(e -> performLoad(1));
        load2.addActionListener(e -> performLoad(2));
        load3.addActionListener(e -> performLoad(3));
        export.addActionListener(e -> performExport());
        newGame.addActionListener(e -> handleNewGame());
        quit.addActionListener(e -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));

        save1.setAccelerator(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, java.awt.event.InputEvent.CTRL_DOWN_MASK));

        gameMenu.add(save1);
        gameMenu.add(save2);
        gameMenu.add(save3);
        gameMenu.addSeparator();
        gameMenu.add(load1);
        gameMenu.add(load2);
        gameMenu.add(load3);
        gameMenu.addSeparator();
        gameMenu.add(export);
        gameMenu.addSeparator();
        gameMenu.add(newGame);
        gameMenu.addSeparator();
        gameMenu.add(quit);

        JMenu helpMenu = menuHead("Help");
        JMenuItem controls = menuItem("Controls & Puzzle Guide");
        controls.addActionListener(e -> showControls());
        helpMenu.add(controls);

        bar.add(gameMenu);
        bar.add(helpMenu);
        return bar;
    }

    //Game startup
    private void startGame()
    {
        engine.setEventListener(eventLogPanel);
        try
        {
            engine.initGame();
            refreshAll();
            if (player.isGameComplete()) showReturnPlayerDialog();
        }
        catch (Exception e)
        {
            eventLogPanel.onEvent("Error starting game: " + e.getMessage());
        }
    }

    private void showReturnPlayerDialog()
    {
        String historyText = "";
        try
        {
            java.util.List<String[]> h = new dao.PlayerDAO().getRunHistory(player.getPlayerId());
            if (!h.isEmpty())
            {
                StringBuilder sb = new StringBuilder("\nPrevious runs:\n");
                for (String[] r : h)
                    sb.append("  ").append(r[0]).append(" — Score: ").append(r[1]).append(" | ").append(r[3]).append("\n");
                historyText = sb.toString();
            }
        }
        catch (Exception ignored) {}

        int choice = JOptionPane.showOptionDialog(this,
                "Welcome back, " + player.getPlayerName() + "!\n" +
                        "You have already escaped the mansion!\n" +
                        "Score: " + player.getScore() + historyText +
                        "\nWhat would you like to do?", "Welcome Back!",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"Start New Game", "Continue Exploring"},
                "Start New Game");

        if (choice == JOptionPane.YES_OPTION)
            performNewGame();
    }

    private void handleNewGame()
    {
        int confirm = JOptionPane.showConfirmDialog(this,
                "This will save your run to history and reset ALL progress.\n\n" +
                        "Current Score: " + player.getScore() +
                        "  |  Relics: " + player.getRelicsFound() + "/3\n\nAre you sure?",
                "New Game", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION)
            performNewGame();
    }

    private void performNewGame()
    {
        new SwingWorker<Void, Void>()
        {
            @Override protected Void doInBackground() throws Exception
            {
                new dao.PlayerDAO().resetForNewGame(player);
                return null;
            }
            @Override protected void done()
            {
                try
                {
                    get();
                    engine.initGame();
                    cardLayout.show(centerCards, CARD_ROOM);
                    refreshAll();
                    eventLogPanel.appendSystem("New game started! You wake in The Foyer...");
                }
                catch (Exception e)
                {
                    JOptionPane.showMessageDialog(GameFrame.this, "Reset failed:\n" + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    // Save / Load
    private void performSave(int slot)
    {
        new SwingWorker<Void, Void>()
        {
            @Override protected Void doInBackground() throws Exception
            {
                engine.saveGame(slot); return null;
            }
            @Override protected void done()
            {
                try
                {
                    get();
                    eventLogPanel.appendSystem("Game saved successfully to Slot " + slot + ".");                }
                catch (Exception e)
                {
                    JOptionPane.showMessageDialog(GameFrame.this,
                            "Save failed:\n" + e.getMessage(),
                            "Save Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void performLoad(int slot)
    {
        new SwingWorker<Void, Void>()
        {
            @Override protected Void doInBackground() throws Exception
            {
                engine.loadGame(slot); return null;
            }
            @Override protected void done()
            {
                try
                {
                    get();
                    SwingUtilities.invokeLater(() -> {
                        cardLayout.show(centerCards, CARD_ROOM);
                        refreshAll();
                    });
                    eventLogPanel.appendSystem("Game loaded successfully from Slot " + slot + ".");                }
                catch (Exception e)
                {
                    JOptionPane.showMessageDialog(GameFrame.this,
                            "Load failed:\n" + e.getMessage(),
                            "Load Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void performExport()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("cursed_mansion_log.txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            try
            {
                FileExporter.exportLog(eventLogPanel.getLogText(), chooser.getSelectedFile(), player);
                eventLogPanel.appendSystem("Log exported.");
            }
            catch (Exception e)
            {
                JOptionPane.showMessageDialog(this, "Export failed:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Refresh
    private void refreshAll()
    {
        String roomName = engine.getCurrentRoom() != null ? engine.getCurrentRoom().getRoomName() : "Unknown";
        roomPanel.refresh();
        statsPanel.refresh(roomName);
        inventoryPanel.refresh();

        // Refresh chamber panel if visible
        if (engine.getCurrentRoom() != null && engine.getCurrentRoom().getRoomId() == 9)
        {
            chamberPanel.refreshInventory();
        }
        repaint();
    }

    //Dialogs
    private void showWinDialog()
    {
        JOptionPane.showMessageDialog(this,
                "Congratulations, " + player.getPlayerName() + "!\n\n" +
                        "You escaped the Cursed Jungle Mansion!\n" +
                        "Final Score: " + player.getScore(),
                "You Escaped!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showGameOverDialog()
    {
        JOptionPane.showMessageDialog(this,
                "You have succumbed to the curse.\n\n" +
                        "Final Score: " + player.getScore(),
                "Game Over", JOptionPane.ERROR_MESSAGE);
    }

    private void showControls()
    {
        JOptionPane.showMessageDialog(this,
                "NAVIGATION\n" +
                        "  Click ▲N / ▼S / ◀W / E▶ buttons to move between rooms\n" +
                        "  OR use the Arrow Keys: ↑ ↓ ← →\n" +
                        "  Click 'Look' to re-read the current room\n\n" +
                        "ITEMS\n" +
                        "  Click an item in the room → context panel appears\n" +
                        "  Click 'Pick Up' to add it to inventory\n" +
                        "  Click 'Use' in Inventory to use an item\n\n" +
                        "PUZZLE GUIDE\n" +
                        "  Knife     → Use in Trophy Room to cut ballroom vines\n" +
                        "  Machete   → Use in Ballroom to defeat the creature\n" +
                        "  Antidote  → Use when poisoned by the library water\n" +
                        "  Lens      → Use in Observatory to learn relic order\n" +
                        "  Journal   → Read for a clue about relic placement\n" +
                        "  3 Relics  → Place in correct order in Sealed Chamber\n\n" +
                        "CORRECT RELIC ORDER (Sealed Chamber)\n" +
                        "  LEFT = Jade Serpent   CENTER = Bone Mask   RIGHT = Crystal Skull\n\n" +
                        "SAVE  →  Game menu or Ctrl+S",
                "Controls & Puzzle Guide", JOptionPane.INFORMATION_MESSAGE);
    }

    //Style Helpers
    private JMenu menuHead(String t)
    {
        JMenu m = new JMenu(t);
        m.setFont(new Font("Arial", Font.PLAIN, 13));
        m.setForeground(GOLD); return m;
    }

    private JMenuItem menuItem(String t)
    {
        JMenuItem i = new JMenuItem(t);
        i.setFont(new Font("Arial", Font.PLAIN, 12));
        i.setBackground(new Color(25, 20, 10));
        i.setForeground(new Color(185, 160, 95)); return i;
    }

    private JButton ctxButton(String text, Color bg, Color fg)
    {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(fg.darker()),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}