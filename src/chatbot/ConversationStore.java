package chatbot;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ConversationStore {
    private static final String FILE = "chat_history.dat";

    public static class Conversation {
        public String id;
        public String title;
        public long createdAt;
        public List<ChatMessage> messages = new ArrayList<>();

        public Conversation(String id, String title) {
            this.id = id;
            this.title = title;
            this.createdAt = System.currentTimeMillis();
        }
    }

    public static List<Conversation> loadAll() {
        List<Conversation> list = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) return list;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            Conversation current = null;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("CONV|")) {
                    String[] parts = line.split("\\|", 4);
                    if (parts.length >= 3) {
                        current = new Conversation(parts[1], parts[2]);
                        try { current.createdAt = Long.parseLong(parts[3]); } catch (Exception ignored) {}
                        list.add(current);
                    }
                } else if (line.startsWith("MSG|") && current != null) {
                    String[] parts = line.split("\\|", 3);
                    if (parts.length == 3) {
                        boolean isUser = "1".equals(parts[1]);
                        String content = new String(
                                Base64.getDecoder().decode(parts[2]), StandardCharsets.UTF_8);
                        current.messages.add(new ChatMessage(content, isUser));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveAll(List<Conversation> conversations) {
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(FILE), StandardCharsets.UTF_8))) {
            for (Conversation c : conversations) {
                bw.write("CONV|" + c.id + "|" + c.title.replace("|", " ") + "|" + c.createdAt);
                bw.newLine();
                for (ChatMessage m : c.messages) {
                    String b64 = Base64.getEncoder()
                            .encodeToString(m.getContent().getBytes(StandardCharsets.UTF_8));
                    bw.write("MSG|" + (m.isUser() ? "1" : "0") + "|" + b64);
                    bw.newLine();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}