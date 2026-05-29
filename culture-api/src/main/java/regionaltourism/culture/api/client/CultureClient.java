package regionaltourism.culture.api.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import regionaltourism.culture.api.dto.ArticleDTO;

@FeignClient(name = "culture-service", url = "${feign.culture.url:http://127.0.0.1:8086}")
public interface CultureClient {
    /**
     * Возвращает опубликованную статью городского словаря на выбранном языке.
     *
     * @param slug адресный идентификатор статьи
     * @param languageId идентификатор языка
     * @return статья с разделами, медиа и контактами
     */
    @GetMapping("/api/articles/by-language/{slug}")
    ArticleDTO article(@PathVariable("slug") String slug, @RequestParam("languageId") Integer languageId);
}
