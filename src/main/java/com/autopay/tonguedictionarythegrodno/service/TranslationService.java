package com.autopay.tonguedictionarythegrodno.service;

import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class TranslationService {

    public String translate(String text, String fromLang, String toLang) {
        if (text == null || text.isEmpty() || fromLang.equals(toLang)) {
            return text;
        }

        try {
            String translatedText = translateViaAPI(text, fromLang, toLang);
            if (translatedText != null && !translatedText.isEmpty() && !translatedText.equals(text)) {
                return translatedText;
            }
        } catch (Exception e) {
            System.err.println("Translation error for text '" + text + "': " + e.getMessage());
            e.printStackTrace();
        }

        // Return original text if translation fails
        return text;
    }

    private String translateViaAPI(String text, String fromLang, String toLang) throws Exception {
        // Try MyMemory API
        String url = String.format(
            "https://api.mymemory.translated.net/get?q=%s&langpair=%s|%s",
            URLEncoder.encode(text, StandardCharsets.UTF_8),
            fromLang,
            toLang
        );

        System.out.println("Translation API URL: " + url);

        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0");

        int responseCode = connection.getResponseCode();
        System.out.println("Translation API response code: " + responseCode);
        
        if (responseCode == 200) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)
            );
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            String jsonResponse = response.toString();
            System.out.println("Translation API response: " + jsonResponse);

            // Parse JSON response - MyMemory returns {"responseData":{"translatedText":"..."},...}
            String translatedText = extractTranslatedText(jsonResponse);
            if (translatedText != null && !translatedText.isEmpty() && !translatedText.equals(text)) {
                System.out.println("Translated '" + text + "' to '" + translatedText + "'");
                return translatedText;
            }
        } else {
            System.err.println("Translation API error: HTTP " + responseCode);
        }

        return text;
    }

    private String extractTranslatedText(String jsonResponse) {
        try {
            // Look for "translatedText":"..." in the response
            String searchKey = "\"translatedText\":\"";
            int startIndex = jsonResponse.indexOf(searchKey);
            
            if (startIndex != -1) {
                startIndex += searchKey.length();
                int endIndex = jsonResponse.indexOf("\"", startIndex);
                
                if (endIndex > startIndex) {
                    String result = jsonResponse.substring(startIndex, endIndex);
                    // Unescape JSON special characters
                    result = result.replace("\\\"", "\"")
                                   .replace("\\\\", "\\")
                                   .replace("\\n", "\n")
                                   .replace("\\r", "\r")
                                   .replace("\\t", "\t");
                    return result;
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing translation response: " + e.getMessage());
        }
        
        return null;
    }

    public String getLanguageCode(Integer languageId) {
        switch (languageId) {
            case 1: return "ru";
            case 2: return "be";
            case 3: return "en";
            case 4: return "zh";
            default: return "ru";
        }
    }

    public String getLanguageName(Integer languageId) {
        switch (languageId) {
            case 1: return "Русский";
            case 2: return "Беларуская";
            case 3: return "English";
            case 4: return "中文";
            default: return "Русский";
        }
    }
}
