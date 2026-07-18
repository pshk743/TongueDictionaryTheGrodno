
let currentLanguageId = getLanguageId(getCurrentLanguage());

document.addEventListener('DOMContentLoaded', () => {
    
    const urlParams = new URLSearchParams(window.location.search);
    const urlLang = urlParams.get('lang');
    if (urlLang && CONFIG.LANGUAGES[urlLang]) {
        setCurrentLanguage(urlLang);
        currentLanguageId = getLanguageId(urlLang);
        sessionStorage.setItem('grodno_lang_selected', '1');
    }

    const savedLanguage = getCurrentLanguage(); 
    const isArticlePage = /^\/article\/.+$/.test(window.location.pathname);
    
    const langSelectedThisSession = sessionStorage.getItem('grodno_lang_selected');

    if (isArticlePage) {
        
        initializeApp(savedLanguage, true);
    } else if (langSelectedThisSession) {
        
        initializeApp(savedLanguage, false);
    } else {
        
        ui.showLanguageModal();
    }
    setupEventListeners();
});

function handleInitialUrl() {
    const path = window.location.pathname;
    const match = path.match(/^\/article\/(.+)$/);
    if (match) {
        const slug = decodeURIComponent(match[1]);
        loadArticleDetail(slug, false); 
    }
}

function setupEventListeners() {
    
    document.querySelectorAll('.lang-btn').forEach(btn => {
        btn.addEventListener('click', (e) => {
            const lang = e.target.dataset.lang;
            setCurrentLanguage(lang);
            currentLanguageId = getLanguageId(lang);
            
            sessionStorage.setItem('grodno_lang_selected', '1');
            ui.hideLanguageModal();
            initializeApp(lang);
        });
    });

    document.getElementById('langToggle').addEventListener('click', () => {
        ui.showLanguageModal();
    });

    const searchInput = document.getElementById('searchInput');
    let searchTimeout;
    searchInput.addEventListener('input', (e) => {
        clearTimeout(searchTimeout);
        const query = e.target.value.trim();

        if (query.length === 0) {
            ui.currentCategory = null;
            ui.currentPage = 0;
            ui.searchQuery = null;
            ui.currentTag = null;
            
            history.pushState({}, '', '/');
            loadArticles();
        } else if (query.length > 2) {
            searchTimeout = setTimeout(() => {
                ui.currentCategory = null;
                ui.currentPage = 0;
                ui.searchQuery = query;
                ui.currentTag = null;
                loadArticles();
            }, 300);
        }
    });

    window.addEventListener('popstate', (e) => {
        const path = window.location.pathname;
        const match = path.match(/^\/article\/(.+)$/);
        if (match) {
            const slug = decodeURIComponent(match[1]);
            loadArticleDetail(slug, false); 
        } else {
            loadArticles();
        }
    });
}

function initializeApp(lang, directArticle = false) {
    currentLanguageId = getLanguageId(lang);
    ui.showMainApp();
    ui.updateLanguageToggle(lang);
    ui.currentPage = 0;
    ui.currentCategory = null;
    ui.searchQuery = null;

    loadCategories();

    if (directArticle) {
        
        handleInitialUrl();
    } else {
        ui.showArticlesList();
        loadArticles();
    }
}

async function loadCategories() {
    try {
        let categories = await api.getCategories(currentLanguageId);
        if (!categories || categories.length === 0) {
            categories = await api.getCategories(1);
        }

        const articlesData = await api.getArticles(currentLanguageId, 0, 200);
        const usedCategoryIds = new Set();
        (articlesData.content || []).forEach(article => {
            (article.categories || []).forEach(c => usedCategoryIds.add(c.id));
        });

        const filtered = filterCategoriesWithArticles(categories, usedCategoryIds);
        ui.renderCategories(filtered);
    } catch (error) {
        console.error('Error loading categories:', error);
    }
}

function filterCategoriesWithArticles(categories, usedIds) {
    const result = [];
    categories.forEach(cat => {
        
        const filteredChildren = cat.children && cat.children.length > 0
            ? filterCategoriesWithArticles(cat.children, usedIds)
            : [];

        const hasOwnArticles      = usedIds.has(cat.id);
        const hasChildrenArticles = filteredChildren.length > 0;

        if (hasOwnArticles || hasChildrenArticles) {
            result.push({ ...cat, children: filteredChildren });
        }
    });
    return result;
}

async function loadArticles() {
    ui.showLoading();

    try {
        let data;

        if (ui.searchQuery) {
            data = await api.searchArticles(currentLanguageId, ui.searchQuery, ui.currentPage);
        } else if (ui.currentTag) {
            data = await api.getArticlesByTag(currentLanguageId, ui.currentTag, ui.currentPage);
        } else if (ui.currentCategory) {
            data = await api.getArticlesByCategory(currentLanguageId, ui.currentCategory, ui.currentPage);
        } else {
            data = await api.getArticles(currentLanguageId, ui.currentPage);
        }

        ui.renderArticles(data.content, data.totalPages);
        ui.showArticlesList();
    } catch (error) {
        console.error('Error loading articles:', error);
        document.getElementById('articlesList').innerHTML = `<p class="loading">Ошибка при загрузке статей</p>`;
    }
}

function filterByTag(tagName) {
    ui.currentTag = tagName;
    ui.currentCategory = null;
    ui.currentPage = 0;
    ui.searchQuery = null;
    document.getElementById('searchInput').value = '';
    
    document.querySelectorAll('.category-item').forEach(el => el.classList.remove('active'));
    if (!tagName) {
        
        const allBtn = document.querySelector('.category-item[data-category-id="all"]');
        if (allBtn) allBtn.classList.add('active');
    }
    ui.showArticlesList();
    loadArticles();
}

async function loadArticleDetail(slug, pushToHistory = true) {
    ui.showLoading();

    try {
        const article = await api.getArticleByLanguageAndSlug(currentLanguageId, slug);

        if (pushToHistory) {
            history.pushState({ slug }, article.title, `/article/${encodeURIComponent(slug)}`);
        }
        
        document.title = article.title + ' — Словарь Гродно';

        ui.renderArticleDetail(article, () => {
            
            history.pushState({}, 'Словарь Гродно', '/');
            document.title = 'Лингвоурбановедческий словарь Гродно';
            loadArticles();
        });
        ui.showArticleDetail();
    } catch (error) {
        console.error('Error loading article:', error);
        document.getElementById('articleDetail').innerHTML = `<p class="loading">Ошибка при загрузке статьи</p>`;
    }
}
