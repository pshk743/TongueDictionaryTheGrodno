// Main App Logic
let currentLanguageId = getLanguageId(getCurrentLanguage());

// Initialize app
document.addEventListener('DOMContentLoaded', () => {
    const savedLanguage = getCurrentLanguage();

    if (savedLanguage) {
        initializeApp(savedLanguage);
    } else {
        ui.showLanguageModal();
    }

    setupEventListeners();
});

function setupEventListeners() {
    // Language selection
    document.querySelectorAll('.lang-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const lang = e.target.dataset.lang;
            setCurrentLanguage(lang);
            currentLanguageId = getLanguageId(lang);
            ui.hideLanguageModal();
            initializeApp(lang);
        });
    });

    // Language toggle in header
    document.getElementById('langToggle').addEventListener('click', () => {
        ui.showLanguageModal();
    });

    // Search
    const searchInput = document.getElementById('searchInput');
    let searchTimeout;
    searchInput.addEventListener('input', (e) => {
        clearTimeout(searchTimeout);
        const query = e.target.value.trim();

        if (query.length === 0) {
            ui.currentCategory = null;
            ui.currentPage = 0;
            ui.searchQuery = null;
            loadArticles();
        } else if (query.length > 2) {
            searchTimeout = setTimeout(() => {
                ui.currentCategory = null;
                ui.currentPage = 0;
                ui.searchQuery = query;
                loadArticles();
            }, 300);
        }
    });
}

function initializeApp(lang) {
    ui.showMainApp();
    ui.updateLanguageToggle(lang);
    ui.showArticlesList();
    ui.currentPage = 0;
    ui.currentCategory = null;
    ui.searchQuery = null;

    loadCategories();
    loadArticles();
}

async function loadCategories() {
    try {
        const categories = await api.getCategories(currentLanguageId);
        ui.renderCategories(categories);
    } catch (error) {
        console.error('Error loading categories:', error);
    }
}

async function loadArticles() {
    ui.showLoading();

    try {
        let data;

        if (ui.searchQuery) {
            console.log('Searching for:', ui.searchQuery);
            data = await api.searchArticles(currentLanguageId, ui.searchQuery, ui.currentPage);
        } else if (ui.currentCategory) {
            console.log('Loading category:', ui.currentCategory);
            data = await api.getArticlesByCategory(currentLanguageId, ui.currentCategory, ui.currentPage);
        } else {
            console.log('Loading all articles for language:', currentLanguageId);
            data = await api.getArticles(currentLanguageId, ui.currentPage);
        }

        console.log('Articles loaded:', data);
        ui.renderArticles(data.content, data.totalPages);
        ui.showArticlesList();
    } catch (error) {
        console.error('Error loading articles:', error);
        document.getElementById('articlesList').innerHTML = `<p class="loading">Ошибка при загрузке статей</p>`;
    }
}

async function loadArticleDetail(slug) {
    ui.showLoading();

    try {
        const article = await api.getArticleByLanguageAndSlug(currentLanguageId, slug);
        ui.renderArticleDetail(article);
        ui.showArticleDetail();
    } catch (error) {
        console.error('Error loading article:', error);
        document.getElementById('articleDetail').innerHTML = `<p class="loading">Ошибка при загрузке статьи</p>`;
    }
}
