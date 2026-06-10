package regionaltourism.culture.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import regionaltourism.culture.service.TranslationService;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
@Slf4j
public class TranslationServiceImpl implements TranslationService {
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json;
    private final URI endpoint;

    public TranslationServiceImpl(ObjectMapper json,
                                  @Value("${culture.translation.url:https://api.mymemory.translated.net/get}") URI endpoint) {
        this.json = json;
        this.endpoint = endpoint;
    }

    @Override
    public String translate(String text, String fromLang, String toLang) {
        if (text == null || text.isBlank() || fromLang.equals(toLang)) {
            return text;
        }
        String query = "q=" + URLEncoder.encode(text, StandardCharsets.UTF_8)
                + "&langpair=" + URLEncoder.encode(fromLang + "|" + toLang, StandardCharsets.UTF_8);
        URI url = URI.create(endpoint + "?" + query);
        HttpRequest request = HttpRequest.newBuilder(url)
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "GrodnoCultureService/1.0")
                .GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Translation service returned HTTP {}", response.statusCode());
                return text;
            }
            String translated = json.readTree(response.body()).path("responseData")
                    .path("translatedText").asText().trim();
            return translated.isBlank() ? text : translated;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return text;
        } catch (IOException | RuntimeException exception) {
            log.warn("Translation service request failed: {}", exception.getMessage());
            return text;
        }
    }

    @Override
    public String getLanguageCode(Integer languageId) {
        return switch (languageId) {
            case 2 -> "be";
            case 3 -> "en";
            case 4 -> "zh";
            default -> "ru";
        };
    }

    @Override
    public String getLanguageName(Integer languageId) {
        return switch (languageId) {
            case 2 -> "Беларуская";
            case 3 -> "English";
            case 4 -> "中文";
            default -> "Русский";
        };
    }
}
