package ui;

import dao.PlayerDAO;
import model.Player;
import util.SessionManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

//First screen shown when the game launches.Two tabs: Login and Register.

public class LoginFrame extends JFrame
{
    //Swing Components
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JTextField playerNameField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel statusLabel;

    //DAO
    private final PlayerDAO playerDAO = new PlayerDAO();

    //Color palette
    private static final Color BG = new Color(25, 20, 15);
    private static final Color CARD_BG = new Color(35, 28, 20);
    private static final Color GOLD = new Color(180, 145, 60);
    private static final Color MUTED = new Color(130, 110, 80);
    private static final Color INPUT_BG = new Color(50, 40, 28);
    private static final Color INPUT_FG = new Color(220, 200, 160);
    private static final Color BTN_BG = new Color(80, 55, 20);
    private static final Color ERR_CLR = new Color(200, 80, 80);
    private static final Color OK_CLR = new Color(80, 180, 80);

    public LoginFrame()
    {
        initUI();
        prefillFromSession();
    }

    //UI Construction
    private void initUI()
    {
        setTitle("Cursed Jungle Mansion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 440);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new BorderLayout(0, 10));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(20, 30, 20, 30));

        //Title
        JPanel titlePanel = new JPanel(new GridLayout(3, 1, 0, 2));
        titlePanel.setBackground(BG);

        JLabel title = new JLabel("CURSED JUNGLE MANSION", SwingConstants.CENTER);
        title.setFont(new Font("Georgia", Font.BOLD, 20));
        title.setForeground(GOLD);

        JLabel subtitle = new JLabel("A Graphical Adventure Game", SwingConstants.CENTER);
        subtitle.setFont(new Font("Georgia", Font.ITALIC, 12));
        subtitle.setForeground(MUTED);

        JLabel divider = new JLabel("─────────────────────────", SwingConstants.CENTER);
        divider.setForeground(new Color(70, 55, 25));

        titlePanel.add(title);
        titlePanel.add(subtitle);
        titlePanel.add(divider);

        //Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD_BG);
        tabs.setForeground(GOLD);
        tabs.setFont(new Font("Arial", Font.PLAIN, 13));
        tabs.addTab("  Login  ",   buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());

        //Status label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(ERR_CLR);

        main.add(titlePanel, BorderLayout.NORTH);
        main.add(tabs, BorderLayout.CENTER);
        main.add(statusLabel, BorderLayout.SOUTH);

        setContentPane(main);
        setVisible(true);
    }

    //Login tab
    private JPanel buildLoginPanel()
    {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 0;
        panel.add(label("Username:"), g);
        g.gridx = 1;
        g.weightx = 1;
        usernameField = textField();
        panel.add(usernameField, g);

        g.gridx = 0;
        g.gridy = 1;
        g.weightx = 0;
        panel.add(label("Password:"), g);
        g.gridx = 1;
        g.weightx = 1;
        passwordField = new JPasswordField();
        styleField(passwordField);
        panel.add(passwordField, g);

        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 2;
        g.insets = new Insets(16, 8, 8, 8);
        loginButton = button("Enter the Mansion");
        loginButton.addActionListener(e -> handleLogin());
        panel.add(loginButton, g);

        // Enter key triggers login
        KeyAdapter enter = new KeyAdapter()
        {
            @Override public void keyPressed(KeyEvent e)
            {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);

        return panel;
    }

    //Register tab
    private JPanel buildRegisterPanel()
    {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        regUsernameField = textField();
        regPasswordField = new JPasswordField();
        styleField(regPasswordField);
        playerNameField = textField();

        g.gridx = 0;
        g.gridy = 0;
        g.weightx = 0;
        panel.add(label("Username:"), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(regUsernameField, g);

        g.gridx = 0;
        g.gridy = 1;
        g.weightx = 0;
        panel.add(label("Password:"), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(regPasswordField, g);

        g.gridx = 0;
        g.gridy = 2;
        g.weightx = 0;
        panel.add(label("Player name:"), g);
        g.gridx = 1;
        g.weightx = 1;
        panel.add(playerNameField, g);

        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 2;
        g.insets = new Insets(16, 8, 8, 8);
        registerButton = button("Create Account");
        registerButton.addActionListener(e -> handleRegister());
        panel.add(registerButton, g);

        return panel;
    }

    //Event handlers
    private void handleLogin()
    {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty())
        {
            setStatus("Please enter username and password.", true);
            return;
        }

        loginButton.setEnabled(false);
        setStatus("Connecting to the mansion...", false);

        // SwingWorker — DB call on background thread
        new SwingWorker<Player, Void>()
        {
            @Override protected Player doInBackground() throws Exception
            {
                return playerDAO.login(user, pass);
            }
            @Override protected void done()
            {
                try
                {
                    Player p = get();
                    if (p == null)
                    {
                        setStatus("Invalid username or password.", true);
                        loginButton.setEnabled(true);
                    }
                    else
                    {
                        // Save session for next launch
                        SessionManager.saveSession(new SessionManager.UserSession(user, 1, 1050, 720));
                        // Launch game on EDT
                        SwingUtilities.invokeLater(() ->
                        {
                            dispose();
                            new GameFrame(p);
                        });
                    }
                }
                catch (Exception ex)
                {
                    setStatus("Error: " + ex.getMessage(), true);
                    loginButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void handleRegister()
    {
        String user   = regUsernameField.getText().trim();
        String pass   = new String(regPasswordField.getPassword());
        String pName  = playerNameField.getText().trim();

        if (user.isEmpty() || pass.isEmpty() || pName.isEmpty())
        {
            setStatus("All fields are required.", true);
            return;
        }
        if (pass.length() < 4)
        {
            setStatus("Password must be at least 4 characters.", true);
            return;
        }

        registerButton.setEnabled(false);
        setStatus("Creating account...", false);

        new SwingWorker<Player, Void>()
        {
            @Override protected Player doInBackground() throws Exception
            {
                return playerDAO.register(user, pass, pName);
            }
            @Override protected void done()
            {
                try
                {
                    Player p = get();
                    SwingUtilities.invokeLater(() -> {
                        dispose();
                        new GameFrame(p);
                    });
                }
                catch (Exception ex)
                {
                    setStatus("Registration failed: " + ex.getMessage(), true);
                    registerButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void prefillFromSession()
    {
        SwingUtilities.invokeLater(() -> {usernameField.requestFocusInWindow();});
    }
    //Style helpers
    private JLabel label(String text)
    {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        l.setForeground(MUTED);
        return l;
    }

    private JTextField textField()
    {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    private void styleField(JTextField f)
    {
        f.setFont(new Font("Arial", Font.PLAIN, 13));
        f.setBackground(INPUT_BG);
        f.setForeground(INPUT_FG);
        f.setCaretColor(GOLD);
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(100, 80, 50)), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    private JButton button(String text)
    {
        JButton b = new JButton(text);
        b.setFont(new Font("Georgia", Font.BOLD, 13));
        b.setBackground(BTN_BG);
        b.setForeground(new Color(220, 190, 120));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(130, 100, 40)), BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void setStatus(String msg, boolean isError)
    {
        statusLabel.setText(msg);
        statusLabel.setForeground(isError ? ERR_CLR : OK_CLR);
    }
}