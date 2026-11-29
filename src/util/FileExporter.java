package util;

import model.Player;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//Exports the game event log to a .txt file.

public class FileExporter
{
    public static void exportLog(String logText, File outputFile, Player player) throws IOException
    {
        // try-with-resources — BufferedWriter closes automatically
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile)))
        {
            writer.write("==============================================");
            writer.newLine();
            writer.write("  CURSED JUNGLE MANSION — Game Log");
            writer.newLine();
            writer.write("==============================================");
            writer.newLine();
            writer.write("Player  : " + player.getPlayerName());
            writer.newLine();
            writer.write("Score   : " + player.getScore());
            writer.newLine();
            writer.write("Relics  : " + player.getRelicsFound() + "/3");
            writer.newLine();
            writer.write("Escaped : " + (player.isGameComplete() ? "YES" : "NO"));
            writer.newLine();
            writer.write("Exported: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
            writer.newLine();
            writer.write("==============================================");
            writer.newLine();
            writer.newLine();
            writer.write(logText);
            writer.newLine();
            writer.write("==============================================");
            writer.newLine();
            writer.write("  End of Log");
            writer.newLine();
            writer.write("==============================================");
        }
        // BufferedWriter is automatically closed here (try-with-resources)
    }
}