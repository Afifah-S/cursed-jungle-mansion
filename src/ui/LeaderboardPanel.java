package ui;

import dao.LeaderboardDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

//Shows top 10 players in a styled JTable.Auto-refreshes every 30 seconds using java.util.Timer + SwingWorker.

public class LeaderboardPanel extends JPanel
{
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private Timer autoRefreshTimer;
    private final LeaderboardDAO dao = new LeaderboardDAO();

    private static final String[] COLUMNS = {"Rank", "Username", "Player Name", "Score", "Level", "Relics", "Escaped?"};

    // Colors
    private static final Color BG = new Color(15, 12, 8);
    private static final Color HDR_BG = new Color(40, 30, 12);
    private static final Color HDR_FG = new Color(200, 170, 80);
    private static final Color ROW_ODD = new Color(22, 17, 10);
    private static final Color ROW_EVEN = new Color(28, 22, 13);
    private static final Color FG = new Color(190, 175, 140);
    private static final Color GOLD = new Color(220, 185, 60);
    private static final Color SILVER = new Color(180, 180, 180);
    private static final Color BRONZE = new Color(180, 120, 60);

    public LeaderboardPanel()
    {
        setLayout(new BorderLayout(0, 8));
        setBackground(BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));
        buildUI();
        loadData();
        startAutoRefresh();
    }

    private void buildUI()
    {
        // Title
        JLabel title = new JLabel("Hall of Fame", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 16));
        title.setForeground(GOLD);
        title.setBorder(new EmptyBorder(0, 0, 6, 0));
        add(title, BorderLayout.NORTH);

        // Non-editable table model
        tableModel = new DefaultTableModel(COLUMNS, 0)
        {
            @Override public boolean isCellEditable(int r, int c)
            {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setForeground(FG);
        table.setBackground(ROW_ODD);
        table.setGridColor(new Color(40, 32, 15));
        table.setRowHeight(26);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(65, 50, 18));
        table.setSelectionForeground(GOLD);
        table.setAutoCreateRowSorter(true);   // click headers to sort

        // Custom header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setBackground(HDR_BG);
        header.setForeground(HDR_FG);
        header.setBorder(BorderFactory.createLineBorder(new Color(75, 55, 18)));
        header.setReorderingAllowed(false);

        // Custom cell renderer — alternating rows + medal colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer()
        {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col)
            {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);

                setBackground(sel ? t.getSelectionBackground() : (row % 2 == 0 ? ROW_ODD : ROW_EVEN));
                setForeground(sel ? GOLD : FG);

                // Rank column: gold / silver / bronze
                if (!sel && col == 0)
                {
                    String rank = val != null ? val.toString() : "";
                    switch (rank)
                    {
                        case "1": setForeground(GOLD);
                        break;
                        case "2": setForeground(SILVER);
                        break;
                        case "3": setForeground(BRONZE);
                        break;
                    }
                }
                // Escaped? column: green YES / red NO
                if (!sel && col == 6)
                {
                    String v = val != null ? val.toString() : "";
                    setForeground("YES".equals(v) ? new Color(80, 200, 80) : new Color(160, 60, 60));
                }

                setBorder(new EmptyBorder(0, 8, 0, 8));
                setOpaque(true);
                return this;
            }
        });

        // Column widths
        int[] widths = {50, 110, 130, 75, 60, 65, 75};
        for (int i = 0; i < widths.length; i++)
        {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 50, 18)));
        scroll.getViewport().setBackground(ROW_ODD);
        add(scroll, BorderLayout.CENTER);

        // Bottom bar: status + refresh button
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);

        statusLabel = new JLabel("Loading...", SwingConstants.LEFT);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        statusLabel.setForeground(new Color(100, 85, 55));
        bottom.add(statusLabel, BorderLayout.WEST);

        JButton refreshBtn = new JButton("↻ Refresh");
        refreshBtn.setFont(new Font("Arial", Font.PLAIN, 11));
        refreshBtn.setBackground(new Color(35, 28, 12));
        refreshBtn.setForeground(new Color(160, 135, 60));
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(75, 58, 20)), BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        refreshBtn.addActionListener(e -> loadData());
        bottom.add(refreshBtn, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);
    }

    //Load leaderboard from the MySQL VIEW in a background thread.
    public void loadData()
    {
        statusLabel.setText("Refreshing...");

        new SwingWorker<List<String[]>, Void>()
        {
            @Override
            protected List<String[]> doInBackground() throws Exception
            {
                return dao.getTopPlayers();// reads leaderboard_view
            }

            @Override
            protected void done()
            {
                try
                {
                    List<String[]> rows = get();
                    tableModel.setRowCount(0);// clear old data
                    for (String[] row : rows)
                    {
                        tableModel.addRow(row);// add fresh rows
                    }
                    statusLabel.setText("Updated just now  |  " + rows.size() + " players");
                }
                catch (Exception e)
                {
                    statusLabel.setText("Could not load leaderboard.");
                }
            }
        }.execute();
    }

    //Auto-refresh every 30 seconds.
    private void startAutoRefresh()
    {
        autoRefreshTimer = new Timer(true);   // daemon — stops when app exits
        autoRefreshTimer.scheduleAtFixedRate(new TimerTask()
        {
            @Override
            public void run()
            {
                // Timer runs on its own thread — must use invokeLater for UI
                SwingUtilities.invokeLater(() -> loadData());
            }
        }, 30_000, 30_000);   // first run after 30s, then every 30s
    }

    //Stop the timer — call from GameFrame when tab is hidden.
    public void stopRefresh()
    {
        if (autoRefreshTimer != null) autoRefreshTimer.cancel();
    }
}