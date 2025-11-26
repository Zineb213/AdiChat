import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class AdiTalkAuthManager {
    
    private static File getLocalUserFile() {
        return new File("local_users.txt");
    }

    public static boolean localUserExists(String user) {
        File f = getLocalUserFile();
        if (!f.exists()) return false;
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length > 0 && parts[0].equals(user)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    public static void saveLocalUser(String user, char[] pass) throws IOException {
        String hash = hashPassword(pass);
        File f = getLocalUserFile();
        try (FileWriter fw = new FileWriter(f, true); BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(user + ":" + hash);
            bw.newLine();
            bw.flush();
        }
    }

    public static boolean verifyLocalCredentials(String user, char[] pass) {
        File f = getLocalUserFile();
        if (!f.exists()) return false;
        String wanted = hashPassword(pass);
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = r.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2 && parts[0].equals(user) && parts[1].equals(wanted)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    private static String hashPassword(char[] pass) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = new String(pass).getBytes(StandardCharsets.UTF_8);
            byte[] digest = md.digest(bytes);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            return Integer.toString(Arrays.hashCode(pass));
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }
}

