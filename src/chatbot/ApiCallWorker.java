package chatbot;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class ApiCallWorker extends SwingWorker<String, Void> {
    private final String userMessage;
    private final String apiKey;
    private final ChatBotGUI gui;
    private final List<Map<String, String>> history;
    private final String customInstructions;
    private final String memory;

    public ApiCallWorker(String userMessage, String apiKey, ChatBotGUI gui,
                         List<Map<String, String>> history,
                         String customInstructions, String memory) {
        this.userMessage = userMessage;
        this.apiKey = apiKey;
        this.gui = gui;
        this.history = history;
        this.customInstructions = customInstructions;
        this.memory = memory;
    }

    public ApiCallWorker(String userMessage, String apiKey, ChatBotGUI gui) {
        this(userMessage, apiKey, gui, new ArrayList<>(), "", "");
    }

    @Override
    protected String doInBackground() throws Exception {
        return callOpenRouterAPI();
    }

    @Override
    protected void done() {
        try {
            String response = get();
            SwingUtilities.invokeLater(() -> {
                gui.addMessage(response, false);
                gui.setLoading(false);
            });
        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            String friendly = getFriendlyErrorMessage(cause);
            SwingUtilities.invokeLater(() -> {
                gui.addMessage(friendly, false);
                gui.setLoading(false);
            });
        }
    }

    private String callOpenRouterAPI() throws Exception {
        String urlString = "https://openrouter.ai/api/v1/chat/completions";
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();

        try {
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("HTTP-Referer", "http://localhost:8080");
            conn.setRequestProperty("X-Title", "Kabir AI Chatbot");
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(90000);

            List<Map<String, Object>> messages = new ArrayList<>();

            StringBuilder system = new StringBuilder();
            system.append("You are Kabir AI, a helpful and friendly AI assistant. ");
            if (customInstructions != null && !customInstructions.isBlank()) {
                system.append("User instructions: ").append(customInstructions).append(" ");
            }
            if (memory != null && !memory.isBlank()) {
                system.append("Remembered preferences: ").append(memory);
            }
            Map<String, Object> sys = new LinkedHashMap<>();
            sys.put("role", "system");
            sys.put("content", system.toString());
            messages.add(sys);

            if (history != null) {
                for (Map<String, String> h : history) {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("role", h.get("role"));
                    m.put("content", h.get("content"));
                    messages.add(m);
                }
            }

            Map<String, Object> user = new LinkedHashMap<>();
            user.put("role", "user");
            user.put("content", userMessage);
            messages.add(user);

            String model = "openai/gpt-4o-mini";

            StringBuilder json = new StringBuilder();
            json.append("{\"model\":\"").append(model).append("\",\"messages\":[");
            for (int i = 0; i < messages.size(); i++) {
                Map<String, Object> m = messages.get(i);
                if (i > 0) json.append(",");
                json.append("{\"role\":\"").append(m.get("role")).append("\",\"content\":\"")
                    .append(escapeJson(String.valueOf(m.get("content")))).append("\"}");
            }
            json.append("],\"temperature\":0.7,\"max_tokens\":2000}");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(json.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            InputStream stream = (code >= 200 && code < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            String body = readAll(stream);

            if (code != 200) {
                throw new IOException("HTTP " + code + ": " + body);
            }

            return parseResponse(body);
        } finally {
            conn.disconnect();
        }
    }

    private String getFriendlyErrorMessage(Throwable e) {
        String msg = e.getMessage() != null ? e.getMessage() : "";
        if (msg.contains("401")) return "Invalid API Key (401) - Check your OpenRouter key in Settings.";
        if (msg.contains("402")) return "Insufficient Credits (402) - Check https://openrouter.ai/credits";
        if (msg.contains("429")) return "Rate Limit (429) - Wait 30-60 seconds and try again.";
        if (msg.contains("404")) return "Model Not Found (404).";
        if (e instanceof SocketTimeoutException) return "Timeout - the server took too long. Try again.";
        if (e instanceof SocketException) return "Connection Issue - check your internet connection.";
        return "API Error: " + msg;
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    private static String escapeJson(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        return sb.toString();
    }

    private String parseResponse(String json) {
        try {
            String marker = "\"content\":\"";
            int idx = json.indexOf(marker);
            if (idx != -1) {
                int start = idx + marker.length();
                StringBuilder sb = new StringBuilder();
                boolean esc = false;
                for (int i = start; i < json.length(); i++) {
                    char c = json.charAt(i);
                    if (esc) {
                        switch (c) {
                            case 'n': sb.append('\n'); break;
                            case 'r': sb.append('\r'); break;
                            case 't': sb.append('\t'); break;
                            case '"': sb.append('"'); break;
                            case '\\': sb.append('\\'); break;
                            default: sb.append(c);
                        }
                        esc = false;
                    } else if (c == '\\') esc = true;
                    else if (c == '"') break;
                    else sb.append(c);
                }
                return sb.toString();
            }
            return "Could not parse AI response: " + json;
        } catch (Exception e) {
            return "Parse error: " + e.getMessage();
        }
    }
}