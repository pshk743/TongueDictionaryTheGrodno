// API Service
class ApiService {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const defaultOptions = {
            headers: {
                'Content-Type': 'application/json'
            }
        };

        try {
            const response = await fetch(url, { ...defaultOptions, ...options });
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    // Articles
    getArticles(languageId, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles?languageId=${languageId}&page=${page}&size=${size}`);
    }

    searchArticles(languageId, query, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles/search?languageId=${languageId}&query=${encodeURIComponent(query)}&page=${page}&size=${size}`);
    }

    getArticlesByCategory(languageId, categoryId, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles/category/${categoryId}?languageId=${languageId}&page=${page}&size=${size}`);
    }

    getArticleBySlug(slug) {
        return this.request(`/articles/${slug}`);
    }

    getArticleByLanguageAndSlug(languageId, slug) {
        return this.request(`/articles/by-language/${slug}?languageId=${languageId}`);
    }

    // Categories
    getCategories(languageId) {
        return this.request(`/categories?languageId=${languageId}`);
    }

    getAllCategories(languageId) {
        return this.request(`/categories/all?languageId=${languageId}`);
    }
}

// Initialize API service
const api = new ApiService(CONFIG.API_BASE_URL);
