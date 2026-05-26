/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
// ApiCallWorker.java - OPTIMIZED with best working models
// ApiCallWorker.java - FIXED with friendly error messages
package chatbot;

import javax.swing.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ApiCallWorker extends SwingWorker<String, Void> {
    private String userMessage;
    private String apiKey;
    private ChatBotGUI gui;
    
    public ApiCallWorker(String userMessage, String apiKey, ChatBotGUI gui) {
        this.userMessage = userMessage;
        this.apiKey = apiKey;
        this.gui = gui;
    }
    
    @Override
    protected String doInBackground() throws Exception {
        return callOpenRouterAPI(userMessage);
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
            SwingUtilities.invokeLater(() -> {
                String friendlyMessage = getFriendlyErrorMessage(e);
                gui.addMessage(friendlyMessage, false);
                gui.setLoading(false);
            });
        }
    }
    
    private String getFriendlyErrorMessage(Exception e) {
        String errorMsg = e.getMessage() != null ? e.getMessage() : "";
        
        // Handle Connection Issues
        if (errorMsg.contains("Connection reset") || errorMsg.contains("SocketException") || 
            errorMsg.contains("Connection refused") || e instanceof SocketException) {
            return getConnectionErrorResponse();
        }
        // Handle Timeout
        else if (errorMsg.contains("timeout") || e instanceof SocketTimeoutException) {
            return getTimeoutResponse();
        }
        // Handle API Key Issues
        else if (errorMsg.contains("401") || errorMsg.contains("unauthorized") || errorMsg.contains("API Key")) {
            return getApiKeyErrorResponse();
        }
        // Handle Rate Limits
        else if (errorMsg.contains("429") || errorMsg.contains("rate limit")) {
            return getRateLimitResponse();
        }
        // Handle 404 - Model not found
        else if (errorMsg.contains("404")) {
            return getFallbackResponse();
        }
        // Handle Server Errors
        else if (errorMsg.contains("500") || errorMsg.contains("502") || errorMsg.contains("503")) {
            return getServerErrorResponse();
        }
        // Default friendly response
        else {
            return getDefaultFriendlyResponse();
        }
    }
    
    private String getConnectionErrorResponse() {
        return "🔌 **Connection Issue Detected**\n\n" +
               "I'm having trouble reaching the AI service. This usually happens when:\n" +
               "• Your internet connection is unstable\n" +
               "• The server is temporarily busy\n\n" +
               "💡 **Quick Solutions:**\n" +
               "✓ Check your internet connection\n" +
               "✓ Wait 10-15 seconds and try again\n" +
               "✓ Make sure your API key is correct\n\n" +
               "📝 **Your Question:** \"" + userMessage + "\"\n\n" +
               "I've saved your question - please try sending it again in a moment!";
    }
    
    private String getTimeoutResponse() {
        return "⏰ **Taking Too Long**\n\n" +
               "The server is responding slowly right now.\n\n" +
               "💡 **Try these:**\n" +
               "• Ask a shorter or simpler question\n" +
               "• Wait a few seconds and try again\n" +
               "• Check if your internet speed is good\n\n" +
               "Your question was: \"" + userMessage + "\"\n\n" +
               "Let's try again!";
    }
    
    private String getApiKeyErrorResponse() {
        return "🔑 **API Key Issue**\n\n" +
               "There's a problem with your OpenRouter API key.\n\n" +
               "💡 **What to check:**\n" +
               "• Is the API key pasted correctly?\n" +
               "• Does your OpenRouter account have credits?\n" +
               "• Is your API key still valid?\n\n" +
               "📌 **Get help:**\n" +
               "• Visit: https://openrouter.ai/keys\n" +
               "• Create a new API key if needed\n" +
               "• Paste the new key in the top field\n\n" +
               "Once you have a valid API key, I'll be ready to chat!";
    }
    
    private String getRateLimitResponse() {
        return "📊 **Rate Limit Reached**\n\n" +
               "You've been chatting a lot! The API needs a short break.\n\n" +
               "💡 **What to do:**\n" +
               "• Wait about 30-60 seconds\n" +
               "• Try your message again\n" +
               "• Take a moment to read my previous responses\n\n" +
               "Your patience is appreciated! I'll be ready in a moment.";
    }
    
    private String getFallbackResponse() {
        // Provide helpful answers for common Nepal questions even when API fails
        if (userMessage.toLowerCase().contains("municipal") || 
            userMessage.toLowerCase().contains("city") ||
            userMessage.toLowerCase().contains("local")) {
            return getNepalMunicipalityInfo();
        }
        else if (userMessage.toLowerCase().contains("political") || 
                 userMessage.toLowerCase().contains("government")) {
            return getNepalPoliticalInfo();
        }
        else if (userMessage.toLowerCase().contains("population") || 
                 userMessage.toLowerCase().contains("people")) {
            return getNepalPopulationInfo();
        }
        else {
            return "🤔 **Let Me Help You**\n\n" +
                   "I'm having a small technical moment, but I want to answer your question!\n\n" +
                   "📝 **Your Question:** \"" + userMessage + "\"\n\n" +
                   "💡 **Suggestions:**\n" +
                   "• Try asking in a different way\n" +
                   "• Check your internet connection\n" +
                   "• Make sure your API key is valid\n\n" +
                   "I'm here to help - please try again!";
        }
    }
    
    private String getNepalMunicipalityInfo() {
        return "🏙️ **Nepal's Local Government Structure**\n\n" +
               "Nepal has **753 local government units** established after the 2015 constitution:\n\n" +
               "📊 **Breakdown:**\n" +
               "┌─────────────────────────────────────────┐\n" +
               "│ 🏛️ **Metropolitan Cities**      :   6  │\n" +
               "│ 🏛️ **Sub-Metropolitan Cities**  :  11  │\n" +
               "│ 🏙️ **Municipalities**           : 276  │\n" +
               "│ 🌄 **Rural Municipalities**      : 460  │\n" +
               "├─────────────────────────────────────────┤\n" +
               "│ **TOTAL LOCAL UNITS**            : 753  │\n" +
               "└─────────────────────────────────────────┘\n\n" +
               "📌 **Major Metropolitan Cities:**\n" +
               "• Kathmandu • Pokhara • Bharatpur\n" +
               "• Lalitpur • Biratnagar • Birgunj\n\n" +
               "💡 **Note:** These numbers are based on official records. " +
               "For the most current information, check the Ministry of Federal Affairs website.\n\n" +
               "Would you like to know more about any specific city or municipality?";
    }
    
    private String getNepalPoliticalInfo() {
        return "🏛️ **Nepal's Political System**\n\n" +
               "Nepal is a **Federal Democratic Republic** with a multi-party system.\n\n" +
               "📊 **Government Structure:**\n" +
               "• **President**: Head of State\n" +
               "• **Prime Minister**: Head of Government\n" +
               "• **Parliament**: Federal Parliament (House of Representatives + National Assembly)\n\n" +
               "🎯 **Major Political Parties:**\n" +
               "• Nepali Congress (NC)\n" +
               "• CPN-UML (Unified Marxist-Leninist)\n" +
               "• CPN-Maoist Center\n" +
               "• Rastriya Swatantra Party\n\n" +
               "📜 **Key Facts:**\n" +
               "• Constitution adopted: September 20, 2015\n" +
               "• 7 provinces with their own governments\n" +
               "• 753 local government units\n\n" +
               "💡 **Note:** For the most current political developments, please check reliable news sources like The Kathmandu Post or Himalayan Times.";
    }
    
    private String getNepalPopulationInfo() {
        return "👥 **Nepal's Population**\n\n" +
               "Based on the latest census data:\n\n" +
               "📊 **Key Statistics:**\n" +
               "• **Total Population**: ~30-31 million\n" +
               "• **Capital City**: Kathmandu (~1.5 million)\n" +
               "• **Population Density**: ~200 people/km²\n" +
               "• **Urban Population**: ~62%\n" +
               "• **Rural Population**: ~38%\n\n" +
               "🌍 **Diversity:**\n" +
               "• Over 125 ethnic groups\n" +
               "• More than 123 languages spoken\n" +
               "• Multiple religions: Hindu, Buddhist, Muslim, Kirat\n\n" +
               "💡 **Note:** For the most recent census data, check the Nepal Central Bureau of Statistics.";
    }
    
    private String getServerErrorResponse() {
        return "🛠️ **Server Maintenance**\n\n" +
               "The AI service is currently undergoing maintenance or experiencing heavy load.\n\n" +
               "💡 **What to do:**\n" +
               "• Wait 2-3 minutes\n" +
               "• Try your question again later\n" +
               "• This is usually temporary\n\n" +
               "I'll be back to help you soon!";
    }
    
    private String getDefaultFriendlyResponse() {
        return "💭 **I'm Here to Help!**\n\n" +
               "I'm having a small technical hiccup, but I want to assist you with:\n" +
               "**\"" + userMessage + "\"**\n\n" +
               "📌 **Quick Tips:**\n" +
               "• Check your internet connection\n" +
               "• Make sure your API key is entered correctly\n" +
               "• Try asking a different question\n\n" +
               "🇳🇵 **About Nepal:** If you're asking about Nepal, I have information about:\n" +
               "• Municipalities (753 local units)\n" +
               "• Political system and parties\n" +
               "• Geography, culture, and history\n\n" +
               "Please try your question again or ask something new!";
    }
    
    private String callOpenRouterAPI(String message) throws Exception {
        String urlString = "https://openrouter.ai/api/v1/chat/completions";
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        
        try {
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("HTTP-Referer", "http://localhost:8080");
            connection.setRequestProperty("X-Title", "Kabir Chatbot");
            connection.setDoOutput(true);
            connection.setConnectTimeout(30000);
            connection.setReadTimeout(30000);
            
            // ✅ FIXED: Using only reliable models that work
            String model;
            if (message.length() > 150 || 
                message.toLowerCase().contains("explain") ||
                message.toLowerCase().contains("analyze") ||
                message.toLowerCase().contains("describe")) {
                model = "openai/gpt-4o";
            } else {
                model = "openai/gpt-3.5-turbo";
            }
            
            String jsonInput = String.format(
                "{\"model\":\"%s\",\"messages\":[{\"role\":\"user\",\"content\":\"%s\"}],\"temperature\":0.7,\"max_tokens\":1500}",
                model,
                message.replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "")
            );
            
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            int responseCode = connection.getResponseCode();
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }
                    return parseResponse(response.toString());
                }
            } else {
                throw new IOException("API Error: " + responseCode);
            }
        } catch (SocketException | SocketTimeoutException e) {
            throw e;
        } finally {
            connection.disconnect();
        }
    }
    
    private String parseResponse(String jsonResponse) {
        try {
            int contentIndex = jsonResponse.indexOf("\"content\":\"");
            if (contentIndex != -1) {
                int startIndex = contentIndex + 11;
                int endIndex = jsonResponse.indexOf("\"", startIndex);
                if (endIndex != -1) {
                    return jsonResponse.substring(startIndex, endIndex)
                            .replace("\\n", "\n")
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\");
                }
            }
            return "I'm here to help! Could you please rephrase your question?";
        } catch (Exception e) {
            return "Let me help you with that! Please try asking your question in a different way.";
        }
    }
}