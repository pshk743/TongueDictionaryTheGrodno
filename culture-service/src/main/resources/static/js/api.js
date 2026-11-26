
class ApiService {
    constructor(baseUrl) {
        this.baseUrl = baseUrl;
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const headers = { 'Content-Type': 'application/json', ...options.headers };
        const method = (options.method || 'GET').toUpperCase();

        try {
            if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
                const csrf = await this.getCsrfToken();
                headers[csrf.headerName] = csrf.token;
            }
            const response = await fetch(url, { ...options, headers, credentials: 'same-origin' });
            if (!response.ok) {
                const errorText = await response.text().catch(() => response.statusText);
                throw new Error(`HTTP ${response.status}: ${errorText}`);
            }
            
            if (response.status === 204) return null;
            return await response.json();
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    async getCsrfToken() {
        const response = await fetch('/api/admin/csrf', { credentials: 'same-origin' });
        if (!response.ok) throw new Error(`CSRF token request failed: HTTP ${response.status}`);
        return response.json();
    }

    async logout() {
        const csrf = await this.getCsrfToken();
        const response = await fetch('/logout', {
            method: 'POST',
            credentials: 'same-origin',
            headers: { [csrf.headerName]: csrf.token }
        });
        if (!response.ok) throw new Error(`Logout failed: HTTP ${response.status}`);
    }

    getArticles(languageId, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles?languageId=${languageId}&page=${page}&size=${size}`);
    }

    searchArticles(languageId, query, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles/search?languageId=${languageId}&query=${encodeURIComponent(query)}&page=${page}&size=${size}`);
    }

    getArticlesByCategory(languageId, categoryId, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles/category/${categoryId}?languageId=${languageId}&page=${page}&size=${size}`);
    }

    getArticlesByTag(languageId, tagName, page = 0, size = CONFIG.ITEMS_PER_PAGE) {
        return this.request(`/articles/tag?languageId=${languageId}&tagName=${encodeURIComponent(tagName)}&page=${page}&size=${size}`);
    }

    getArticleByLanguageAndSlug(languageId, slug) {
        return this.request(`/articles/by-language/${encodeURIComponent(slug)}?languageId=${languageId}`);
    }

    adminGetArticles(page = 0, size = 20) {
        return this.request(`/admin/articles?page=${page}&size=${size}`);
    }

    adminGetArticle(id) {
        return this.request(`/admin/articles/${id}`);
    }

    adminCreateArticle(data) {
        return this.request('/admin/articles', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    adminUpdateArticle(id, data) {
        return this.request(`/admin/articles/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    adminDeleteArticle(id) {
        return this.request(`/admin/articles/${id}`, { method: 'DELETE' });
    }

    adminUpdateStatus(id, status) {
        return this.request(`/admin/articles/${id}/status?status=${encodeURIComponent(status)}`, {
            method: 'PATCH'
        });
    }

    getCategories(languageId) {
        return this.request(`/categories?languageId=${languageId}`);
    }

    getAllCategories(languageId) {
        return this.request(`/categories/all?languageId=${languageId}`);
    }

    getCategory(id) {
        return this.request(`/categories/${id}`);
    }

    createCategory(data) {
        return this.request('/categories', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateCategory(id, data) {
        return this.request(`/categories/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deleteCategory(id) {
        return this.request(`/categories/${id}`, { method: 'DELETE' });
    }

    getTags() {
        return this.request('/tags');
    }

    getTagsByLanguage(languageId) {
        return this.request(`/tags/language/${languageId}`);
    }

    createTag(data) {
        return this.request('/tags', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    deleteTag(id) {
        return this.request(`/tags/${id}`, { method: 'DELETE' });
    }

    getSectionTypes(languageId) {
        return this.request(`/section-types?languageId=${languageId}`);
    }

    getAllSectionTypes() {
        return this.request('/section-types/all');
    }

    createSectionType(data) {
        return this.request('/section-types', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateSectionType(id, data) {
        return this.request(`/section-types/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    deleteSectionType(id) {
        return this.request(`/section-types/${id}`, { method: 'DELETE' });
    }

    getCategorySectionTypes(categoryId) {
        return this.request(`/category-section-types?categoryId=${categoryId}`);
    }

    getCategorySectionTypeDTOs(categoryId) {
        return this.request(`/category-section-types/section-types?categoryId=${categoryId}`);
    }

    addCategorySectionType(data) {
        return this.request('/category-section-types', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    updateCategorySectionType(id, data) {
        return this.request(`/category-section-types/${id}`, {
            method: 'PUT',
            body: JSON.stringify(data)
        });
    }

    removeCategorySectionType(id) {
        return this.request(`/category-section-types/${id}`, { method: 'DELETE' });
    }

    getMediaTypes() {
        return this.request('/media-types');
    }

    getSectionAttributes(sectionTypeId) {
        return this.request(`/section-attributes?sectionTypeId=${sectionTypeId}`);
    }

    createSectionAttribute(data) {
        return this.request('/section-attributes', {
            method: 'POST',
            body: JSON.stringify(data)
        });
    }

    deleteSectionAttribute(id) {
        return this.request(`/section-attributes/${id}`, { method: 'DELETE' });
    }
}

const api = new ApiService(CONFIG.API_BASE_URL);
