package util;

import java.io.*;

//Persists user session data between game runs using Java serialization.

public class SessionManager
{
    private static final String SESSION_FILE = "session.dat";

    //Inner class: the object we serialize
    //UserSession holds last-login data.Must implement Serializable to be written as binary.
    public static class UserSession implements Serializable
    {
        // serialVersionUID ensures version compatibility
        private static final long serialVersionUID = 1L;

        public String lastUsername;
        public int    lastSaveSlot;
        public int    windowWidth;
        public int    windowHeight;
        public long   lastPlayedTimestamp;

        public UserSession(String username, int slot, int width, int height)
        {
            this.lastUsername        = username;
            this.lastSaveSlot        = slot;
            this.windowWidth         = width;
            this.windowHeight        = height;
            this.lastPlayedTimestamp = System.currentTimeMillis();
        }
    }

    //Write session to binary file
    //Serialize and write UserSession to session.dat
    public static void saveSession(UserSession session)
    {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SESSION_FILE)))
        {
            oos.writeObject(session);
            System.out.println("[Session] Saved.");
        }
        catch (IOException e)
        {
            System.err.println("[Session] Could not save: " + e.getMessage());
        }
    }

    //Read session from binary file
    //Read and deserialize UserSession from session.dat
    // @return UserSession or null if no file / file is corrupt
    public static UserSession loadSession()
    {
        File f = new File(SESSION_FILE);
        if (!f.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f)))
        {
            // Cast from Object → UserSession (casting, Unit 2 Java)
            return (UserSession) ois.readObject();
        }
        catch (IOException | ClassNotFoundException e)
        {
            System.err.println("[Session] Could not load: " + e.getMessage());
            return null;
        }
    }

    //Delete the session file (on logout or account switch).
    public static void clearSession()
    {
        File f = new File(SESSION_FILE);
        if (f.exists()) f.delete();
    }
}