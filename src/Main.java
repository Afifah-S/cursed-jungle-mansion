import dao.DBConnection;
import ui.LoginFrame;
import javax.swing.*;

public class Main
{
  public static void main(String[] args)
  {
    try
    {
      DBConnection.getConnection();
      System.out.println("[Main] Database connection: OK");
    }
    catch (Exception e)
    {
      JOptionPane.showMessageDialog(
              null,
              "Cannot connect to MySQL database.\n\n" +
                      "Please check:\n" +
                      "  1. MySQL Server is running\n" +
                      "     (Windows: Services → MySQL80 → Start)\n" +
                      "  2. Password in DBConnection.java is correct\n" +
                      "  3. schema.sql was run in MySQL Workbench\n" +
                      "  4. mysql-connector-j.jar is added as a Library\n\n" +
                      "Error details:\n" + e.getMessage(),
              "Database Connection Failed",
              JOptionPane.ERROR_MESSAGE);
      System.exit(1);
    }

    //Set system Look and Feel
    try
    {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    }
    catch (Exception e)
    {
      System.err.println("[Main] Could not set system L&F.");
    }

    //Step 3: Register shutdown hook
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      DBConnection.closeConnection();
      System.out.println("[Main] Shutdown complete.");
    }));

    //Step 4: Launch the Login screen on the EDT
    // invokeLater schedules this on the Event Dispatch Thread.
    SwingUtilities.invokeLater(() -> {
      new LoginFrame();
    });
  }
}