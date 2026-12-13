

function toast(message, type = 'info', duration = 3500) {
    const icons = { success: '✓', error: '✕', info: 'ℹ', warn: '⚠' };
    const container = document.getElementById('toastContainer');
    if (!container) { console.warn(message); return; }

    const el = document.createElement('div');
    el.className = `toast toast-${type}`;
    el.innerHTML = `
        <span class="toast-icon">${icons[type] || 'ℹ'}</span>
        <span class="toast-text">${message}</span>
        <button class="toast-close" onclick="this.closest('.toast').remove()">✕</button>
    `;
    container.appendChild(el);

    setTimeout(() => {
        el.classList.add('toast-out');
        el.addEventListener('animationend', () => el.remove(), { once: true });
    }, duration);
}

function showConfirm(message, okLabel = 'Удалить') {
    return new Promise(resolve => {
        const overlay = document.getElementById('confirmDialog');
        document.getElementById('confirmMessage').textContent = message;
        document.getElementById('confirmOk').textContent = okLabel;
        overlay.style.display = 'flex';

        const ok     = document.getElementById('confirmOk');
        const cancel = document.getElementById('confirmCancel');

        function cleanup(result) {
            overlay.style.display = 'none';
            ok.replaceWith(ok.cloneNode(true));
            cancel.replaceWith(cancel.cloneNode(true));
            resolve(result);
        }

        document.getElementById('confirmOk').addEventListener('click',     () => cleanup(true),  { once: true });
        document.getElementById('confirmCancel').addEventListener('click',  () => cleanup(false), { once: true });
        overlay.addEventListener('click', e => { if (e.target === overlay) cleanup(false); }, { once: true });
    });
}

let currentArticle = null;
let categories = [];
let tags = [];           
let articleTags = [];    
let sectionTypes = [];        
let allSectionTypes = [];     
let mediaTypes = [];          
let adminLanguage = 'ru';
let categorySectionTypes = []; 
const categorySectionCache = {}; 

const TRANSLIT_MAP = {
    'а':'a','б':'b','в':'v','г':'g','д':'d','е':'e','ё':'yo','ж':'zh','з':'z',
    'и':'i','й':'j','к':'k','л':'l','м':'m','н':'n','о':'o','п':'p','р':'r',
    'с':'s','т':'t','у':'u','ф':'f','х':'kh','ц':'ts','ч':'ch','ш':'sh',
    'щ':'sch','ъ':'','ы':'y','ь':'','э':'e','ю':'yu','я':'ya','ў':'u','і':'i'
};

function generateSlugPreview(title) {
    if (!title) return '';
    return title.toLowerCase()
        .split('').map(c => TRANSLIT_MAP[c] !== undefined ? TRANSLIT_MAP[c] : (/[a-z0-9]/.test(c) ? c : (c === ' ' || c === '-' ? '-' : '')))
        .join('').replace(/-{2,}/g, '-').replace(/^-|-$/g, '');
}

document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
    setupArticleFilters();
    loadAdminLanguage();
    loadArticles();
    loadCategories();
    loadAllSectionTypes();
    loadMediaTypes();
});

function setupEventListeners() {
    
    document.getElementById('adminLanguage').addEventListener('change', (e) => {
        adminLanguage = e.target.value;
        localStorage.setItem('adminLanguage', adminLanguage);
        updateAdminTranslations();
        updateAllPlaceholders();
        if (!currentArticle && document.getElementById('articleModal').classList.contains('active')) {
            const articleLanguage = document.getElementById('articleLanguage');
            articleLanguage.value = getLanguageId(adminLanguage);
            articleLanguage.dispatchEvent(new Event('change'));
        }
    });

    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const section = item.dataset.section;
            switchSection(section);
        });
    });

    document.getElementById('createArticleBtn').addEventListener('click', openArticleModal);
    document.getElementById('articleLanguage').addEventListener('change', onArticleLanguageChange);
    document.getElementById('saveArticleBtn').addEventListener('click', saveArticle);
    document.getElementById('cancelBtn').addEventListener('click', closeArticleModal);
    document.querySelector('#articleModal .modal-close').addEventListener('click', closeArticleModal);

    document.getElementById('addSectionBtn').addEventListener('click', addSection);
    document.getElementById('addHeadingBtn').addEventListener('click', () => addHeading());
    document.getElementById('addContactBtn').addEventListener('click', addContact);
    document.getElementById('addMediaBtn').addEventListener('click', addMedia);

    document.getElementById('createCategoryBtn').addEventListener('click', () => openCategoryModal());

    document.getElementById('createSectionTypeBtn').addEventListener('click', () => openSectionTypeModal());
    document.getElementById('stLangFilter').addEventListener('change', renderSectionTypesList);

    document.getElementById('logoutBtn').addEventListener('click', async () => {
        try {
            await api.logout();
            window.location.replace('/');
        } catch (error) {
            toast('Не удалось выйти. Попробуйте ещё раз.', 'error');
        }
    });
}

function loadAdminLanguage() {
    adminLanguage = localStorage.getItem('adminLanguage') || 'ru';
    document.getElementById('adminLanguage').value = adminLanguage;
    updateAdminTranslations();
}

function updateAdminTranslations() {
    const trans = TRANSLATIONS[adminLanguage];

    const set = (id, val) => { const el = document.getElementById(id); if (el) el.textContent = val; };

    set('adminTitle',        trans.adminPanel);
    set('articlesTitle',     trans.articles);
    set('categoriesTitle',   trans.categories);
    set('sectionTypesTitle', trans.sections);

    set('createArticleBtn',  '+ ' + trans.newArticle);
    set('createCategoryBtn', '+ ' + trans.create + ' ' + trans.categories);

    set('logoutBtn',         trans.logout);
    set('cancelBtn',         trans.cancel);
    set('saveArticleBtn',    trans.save);

    set('langLabel',         trans.articleLanguage);
    set('statusLabel',       trans.status);
    set('titleLabel',        trans.title);
    set('categoriesLabel',   trans.categories);
    set('tagsLabel',         trans.tags);
    set('sectionsLabel',     trans.sections);
    set('contactsLabel',     trans.contacts);
    set('mediaLabel',        trans.media);

    set('addSectionBtn',     trans.addSection);
    set('addContactBtn',     trans.addContact);
    set('addMediaBtn',       trans.addMedia);

    const statusSelect = document.getElementById('articleStatus');
    if (statusSelect && statusSelect.options.length > 0) {
        statusSelect.options[0].textContent = trans.draft;
        statusSelect.options[1].textContent = trans.published;
        statusSelect.options[2].textContent = trans.archived;
    }

    const langSelect = document.getElementById('articleLanguage');
    if (langSelect && langSelect.options.length > 0) {
        langSelect.options[0].textContent = 'Русский';
        langSelect.options[1].textContent = 'Беларуская';
        langSelect.options[2].textContent = 'English';
        langSelect.options[3].textContent = '中文';
    }
}

function updateAllPlaceholders() {
    const trans = TRANSLATIONS[adminLanguage];
    
    const tagTextInput = document.getElementById('tagTextInput');
    if (tagTextInput) {
        tagTextInput.placeholder = trans.enterTagsComma || 'Добавить тег...';
    }
    
    document.querySelectorAll('.section-item').forEach(el => {
        const titleInput = el.querySelector('input[type="text"]');
        const textarea = el.querySelector('textarea');
        if (titleInput) titleInput.placeholder = trans.sectionTitle;
        if (textarea) textarea.placeholder = trans.sectionContent;
        
    });
    
    document.querySelectorAll('.media-item').forEach(el => {
        const inputs = el.querySelectorAll('input');
        if (inputs[0]) inputs[0].placeholder = trans.mediaDescription;
        if (inputs[1]) inputs[1].placeholder = 'URL';
        
    });
}

function switchSection(section) {
    document.querySelectorAll('.admin-section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(item => item.classList.remove('active'));

    const sectionId = section.replace(/-([a-z])/g, (_, c) => c.toUpperCase()) + 'Section';
    const sectionEl = document.getElementById(sectionId);
    if (sectionEl) sectionEl.classList.add('active');

    const navEl = document.querySelector(`[data-section="${section}"]`);
    if (navEl) navEl.classList.add('active');

    if (section === 'articles') {
        loadArticles();
    } else if (section === 'categories') {
        loadCategories();
    } else if (section === 'section-types') {
        loadAllSectionTypes();
    }
}

let allArticlesCache = []; 
let adminCurrentPage = 0;
const ADMIN_PAGE_SIZE = 20;

async function loadArticles() {
    try {
        const data = await api.adminGetArticles(0, 500);
        allArticlesCache = data.content || [];
        adminCurrentPage = 0;
        populateFilterCategories();
        applyArticleFilters();
    } catch (error) {
        console.error('Error loading articles:', error);
    }
}

function populateFilterCategories() {
    const select = document.getElementById('filterCategory');
    if (!select) return;
    const seen = new Map();
    allArticlesCache.forEach(a => {
        (a.categories || []).forEach(c => {
            if (!seen.has(c.id)) seen.set(c.id, c.name);
        });
    });
    
    const current = select.value;
    select.innerHTML = '<option value="">Все категории</option>';
    [...seen.entries()]
        .sort((a, b) => a[1].localeCompare(b[1], undefined, { sensitivity: 'base' }))
        .forEach(([id, name]) => {
            const opt = document.createElement('option');
            opt.value = id;
            opt.textContent = name;
            select.appendChild(opt);
        });
    if (current) select.value = current;
}

function applyArticleFilters() {
    const search   = (document.getElementById('filterSearch')?.value || '').toLowerCase().trim();
    const lang     = document.getElementById('filterLang')?.value || '';
    const status   = document.getElementById('filterStatus')?.value || '';
    const category = document.getElementById('filterCategory')?.value || '';

    const clearBtn = document.getElementById('filterSearchClear');
    if (clearBtn) clearBtn.style.display = search ? 'flex' : 'none';

    let filtered = allArticlesCache;

    if (search) {
        filtered = filtered.filter(a => a.title.toLowerCase().includes(search));
    }
    if (lang) {
        filtered = filtered.filter(a => String(a.languageId) === lang);
    }
    if (status) {
        filtered = filtered.filter(a => a.status === status);
    }
    if (category) {
        filtered = filtered.filter(a =>
            (a.categories || []).some(c => String(c.id) === category)
        );
    }

    const countEl = document.getElementById('filterCount');
    if (countEl) {
        const total = allArticlesCache.length;
        countEl.textContent = filtered.length < total
            ? `Показано: ${filtered.length} из ${total}`
            : `Всего: ${total}`;
        countEl.style.display = 'inline';
    }

    renderArticlesTable(filtered);
}

function setupArticleFilters() {
    const searchInput = document.getElementById('filterSearch');
    const clearBtn    = document.getElementById('filterSearchClear');
    const resetBtn    = document.getElementById('filterReset');

    let searchTimeout;
    searchInput?.addEventListener('input', () => {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(applyArticleFilters, 200);
    });

    clearBtn?.addEventListener('click', () => {
        searchInput.value = '';
        applyArticleFilters();
        searchInput.focus();
    });

    document.getElementById('filterLang')?.addEventListener('change', applyArticleFilters);
    document.getElementById('filterStatus')?.addEventListener('change', applyArticleFilters);
    document.getElementById('filterCategory')?.addEventListener('change', applyArticleFilters);

    resetBtn?.addEventListener('click', () => {
        if (searchInput) searchInput.value = '';
        const filterLang = document.getElementById('filterLang');
        const filterStatus = document.getElementById('filterStatus');
        const filterCategory = document.getElementById('filterCategory');
        if (filterLang) filterLang.value = '';
        if (filterStatus) filterStatus.value = '';
        if (filterCategory) filterCategory.value = '';
        applyArticleFilters();
    });
}

function renderArticlesTable(articles) {
    const container = document.getElementById('articlesList');
    const trans = TRANSLATIONS[adminLanguage];
    
    if (articles.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noArticles}</p>`;
        return;
    }

    const langMap = { 1: 'РУ', 2: 'БЕ', 3: 'EN', 4: 'ZH' };

    let html = `
        <table>
            <thead>
                <tr>
                    <th>${trans.title}</th>
                    <th>${trans.language}</th>
                    <th>${trans.status}</th>
                    <th>${trans.createdDate}</th>
                    <th>Изменено</th>
                    <th>${trans.actions}</th>
                </tr>
            </thead>
            <tbody>
    `;

    articles.forEach(article => {
        const createdStr = article.createdAt
            ? new Date(article.createdAt).toLocaleDateString('ru-RU')
            : '—';
        const updatedStr = article.updatedAt
            ? new Date(article.updatedAt).toLocaleDateString('ru-RU')
            : '—';
        const isModified = article.updatedAt && article.updatedAt !== article.createdAt;

        html += `
            <tr id="article-row-${article.id}">
                <td>${article.title}</td>
                <td>${langMap[article.languageId] || '—'}</td>
                <td>${buildStatusBadge(article.id, article.status)}</td>
                <td class="col-date">${createdStr}</td>
                <td class="col-date${isModified ? ' col-date-modified' : ''}">${updatedStr}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-secondary btn-small" onclick="window.open('/preview.html?id=${article.id}', '_blank')">Просмотр</button>
                        <button class="btn btn-primary btn-small" onclick="editArticle(${article.id})">${trans.edit}</button>
                        <button class="btn btn-danger btn-small" onclick="deleteArticle(${article.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
    });

    html += `</tbody></table>`;
    container.innerHTML = html;
}

function buildStatusBadge(articleId, status) {
    const cfg = {
        draft:     { label: 'Черновик',     cls: 'status-draft'     },
        published: { label: 'Опубликовано', cls: 'status-published' },
        archived:  { label: 'Архив',        cls: 'status-archived'  }
    };
    const next = {
        draft:     [{ v: 'published', label: '✓ Опубликовать' }, { v: 'archived', label: '⊘ В архив' }],
        published: [{ v: 'draft',     label: '✎ В черновик'   }, { v: 'archived', label: '⊘ В архив' }],
        archived:  [{ v: 'draft',     label: '✎ В черновик'   }, { v: 'published', label: '✓ Опубликовать' }]
    };
    const { label, cls } = cfg[status] || cfg.draft;
    const options = (next[status] || [])
        .map(o => `<div class="status-menu-item" onclick="quickSetStatus(${articleId},'${o.v}',this)">${o.label}</div>`)
        .join('');
    return `
        <div class="status-badge-wrap">
            <span class="status-badge ${cls}" onclick="toggleStatusMenu(this)">${label} ▾</span>
            <div class="status-menu" style="display:none">${options}</div>
        </div>`;
}

function toggleStatusMenu(badge) {
    
    document.querySelectorAll('.status-menu').forEach(m => {
        if (m !== badge.nextElementSibling) m.style.display = 'none';
    });
    const menu = badge.nextElementSibling;
    menu.style.display = menu.style.display === 'none' ? 'block' : 'none';
    if (menu.style.display === 'block') {
        
        setTimeout(() => {
            document.addEventListener('click', function closeMenu(e) {
                if (!menu.contains(e.target) && e.target !== badge) {
                    menu.style.display = 'none';
                }
                document.removeEventListener('click', closeMenu);
            });
        }, 0);
    }
}

async function quickSetStatus(articleId, newStatus, itemEl) {
    const wrap = itemEl.closest('.status-badge-wrap');
    const menu = wrap.querySelector('.status-menu');
    menu.style.display = 'none';

    const badge = wrap.querySelector('.status-badge');
    const cfg = {
        draft:     { label: 'Черновик',     cls: 'status-draft'     },
        published: { label: 'Опубликовано', cls: 'status-published' },
        archived:  { label: 'Архив',        cls: 'status-archived'  }
    };
    badge.className = `status-badge ${cfg[newStatus].cls}`;
    badge.textContent = cfg[newStatus].label + ' ▾';

    const next = {
        draft:     [{ v: 'published', label: '✓ Опубликовать' }, { v: 'archived', label: '⊘ В архив' }],
        published: [{ v: 'draft',     label: '✎ В черновик'   }, { v: 'archived', label: '⊘ В архив' }],
        archived:  [{ v: 'draft',     label: '✎ В черновик'   }, { v: 'published', label: '✓ Опубликовать' }]
    };
    menu.innerHTML = (next[newStatus] || [])
        .map(o => `<div class="status-menu-item" onclick="quickSetStatus(${articleId},'${o.v}',this)">${o.label}</div>`)
        .join('');

    try {
        await api.adminUpdateStatus(articleId, newStatus);
    } catch (e) {
        console.error('Status update failed:', e);
        
        loadArticles();
    }
}

function openArticleModal() {
    const trans = TRANSLATIONS[adminLanguage];
    currentArticle = null;
    document.getElementById('modalTitle').textContent = trans.newArticle;
    document.getElementById('articleForm').reset();
    document.getElementById('sectionsContainer').innerHTML = '';
    document.getElementById('contactsContainer').innerHTML = '';
    document.getElementById('mediaContainer').innerHTML = '';
    const languageId = getLanguageId(adminLanguage);
    document.getElementById('articleLanguage').value = languageId;
    document.getElementById('articleLanguage').disabled = false;

    if (window._tagInput) window._tagInput.setTags([]);

    Object.keys(categorySectionCache).forEach(k => delete categorySectionCache[k]);
    document.getElementById('articleModal').classList.add('active');

    loadArticleFormData(languageId).then(() => {
        addContact();
        addMedia();
        attachCategoryChangeListener();
        updateAllPlaceholders();
    });
}

async function onArticleLanguageChange(event) {
    if (currentArticle) return;
    const languageId = Number(event.target.value);
    document.getElementById('articleCategory').value = '';
    document.getElementById('sectionsContainer').innerHTML = '';
    if (window._tagInput) window._tagInput.setTags([]);
    Object.keys(categorySectionCache).forEach(key => delete categorySectionCache[key]);
    await loadArticleFormData(languageId);
    attachCategoryChangeListener();
}

function attachCategoryChangeListener() {
    const select = document.getElementById('articleCategory');
    if (!select) return;
    select.removeEventListener('change', onCategorySelectChange);
    select.addEventListener('change', onCategorySelectChange);
}

async function onCategorySelectChange(e) {
    const categoryId = parseInt(e.target.value);
    const container = document.getElementById('sectionsContainer');

    Object.keys(categorySectionCache).forEach(prevId => {
        const idsToRemove = categorySectionCache[prevId] || [];
        idsToRemove.forEach(typeId => {
            const el = container.querySelector(`.section-item[data-section-type-id="${typeId}"][data-added-by-category-id="${prevId}"]`);
            if (el) removeBlock(el);
        });
        delete categorySectionCache[prevId];
    });

    if (!categoryId) return;

    const loadingEl = document.createElement('div');
    loadingEl.className = 'cst-loading-hint';
    loadingEl.textContent = '⏳ Загружаем секции категории...';
    container.appendChild(loadingEl);

    try {
        const sectionTypesForCat = await api.getCategorySectionTypeDTOs(categoryId);
        loadingEl.remove();
        if (!sectionTypesForCat || sectionTypesForCat.length === 0) return;

        const existingTypeIds = new Set(
            Array.from(container.querySelectorAll('.section-item'))
                .map(el => parseInt(el.dataset.sectionTypeId)).filter(Boolean)
        );

        const addedIds = [];
        sectionTypesForCat.forEach(st => {
            if (!existingTypeIds.has(st.id)) {
                addSection(null, st.id, categoryId);
                addedIds.push(st.id);
            }
        });
        categorySectionCache[categoryId] = addedIds;
    } catch (err) {
        loadingEl.remove();
        console.error('Error loading section types for category:', err);
    }
}

function closeArticleModal() {
    document.getElementById('articleModal').classList.remove('active');
}

async function editArticle(id) {
    try {
        const trans = TRANSLATIONS[adminLanguage];
        currentArticle = await api.adminGetArticle(id);
        console.log('Loaded article:', currentArticle);
        
        document.getElementById('modalTitle').textContent = trans.editArticle;
        document.getElementById('articleLanguage').value = currentArticle.languageId;
        document.getElementById('articleLanguage').disabled = true;
        document.getElementById('articleTitle').value = currentArticle.title || '';
        document.getElementById('articleStatus').value = currentArticle.status || 'draft';

        await loadArticleFormData(currentArticle.languageId);

        const catSelect = document.getElementById('articleCategory');
        if (catSelect) {
            const firstCat = currentArticle.categories && currentArticle.categories.length > 0
                ? currentArticle.categories[0].id : '';
            catSelect.value = firstCat || '';
        }

        if (window._tagInput) {
            window._tagInput.setTags(
                currentArticle.tags && currentArticle.tags.length > 0
                    ? currentArticle.tags.map(t => t.name)
                    : []
            );
        }

        document.getElementById('sectionsContainer').innerHTML = '';
        if (currentArticle.sections && currentArticle.sections.length > 0) {
            currentArticle.sections
                .sort((a, b) => (a.orderNum || 0) - (b.orderNum || 0))
                .forEach(section => {
                    if (section.title === '__heading__') {
                        addHeading(section.content || '');
                    } else {
                        addSection(section);
                    }
                });
        } else {
            addSection();
        }

        document.getElementById('contactsContainer').innerHTML = '';
        if (currentArticle.contacts && currentArticle.contacts.length > 0) {
            currentArticle.contacts.forEach(contact => {
                console.log('Adding contact:', contact);
                addContact(contact);
            });
        } else {
            addContact();
        }

        document.getElementById('mediaContainer').innerHTML = '';
        if (currentArticle.media && currentArticle.media.length > 0) {
            currentArticle.media.forEach(media => {
                console.log('Adding media:', media);
                addMedia(media);
            });
        } else {
            addMedia();
        }

        document.getElementById('articleModal').classList.add('active');
        updateAllPlaceholders();
    } catch (error) {
        console.error('Error loading article:', error);
        const trans = TRANSLATIONS[adminLanguage];
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

async function saveArticle() {
    const trans = TRANSLATIONS[adminLanguage];
    
    const title = document.getElementById('articleTitle').value.trim();

    if (!title) {
        toast(trans.errorSaving + ': ' + trans.title + ' обязателен', 'warn');
        return;
    }

    const articleData = {
        languageId: parseInt(document.getElementById('articleLanguage').value),
        title: title,
        status: document.getElementById('articleStatus').value,
        categories: (() => {
            const val = document.getElementById('articleCategory').value;
            return val ? [{ id: parseInt(val) }] : [];
        })(),
        tags: window._tagInput ? window._tagInput.getTags().map(name => ({ name })) : [],
        sections: Array.from(document.querySelectorAll('#sectionsContainer > *')).flatMap((el, idx) => {
            
            if (el.classList.contains('section-insert-zone')) return [];
            
            if (el.dataset.isHeading) {
                const input = el.querySelector('.section-heading-input');
                return [{
                    sectionTypeId: null,   
                    title: '__heading__',
                    content: input ? input.value.trim() : '',
                    orderNum: idx
                }];
            }
            
            const select = el.querySelector('select');
            const rte    = el.querySelector('.rich-editor-content');
            let content  = rte ? rte.innerHTML.trim() : '';
            if (content === '<br>' || content === '<br/>') content = '';
            const tmp = document.createElement('div');
            tmp.innerHTML = content;
            const firstH = tmp.querySelector('h2,h3,h4');
            return [{
                sectionTypeId: parseInt(select.value),
                title:    firstH ? firstH.textContent.trim() : '',
                content:  content,
                orderNum: idx
            }];
        }).filter(s => s.sectionTypeId > 0 || s.title === '__heading__'),
        contacts: Array.from(document.querySelectorAll('.contact-item')).map((el, idx) => {
            const typeSelect = el.querySelector('.contact-type-select');
            const valueInput = el.querySelector('.contact-value-input');
            return {
                type:     typeSelect ? typeSelect.value : '',
                value:    valueInput ? valueInput.value.trim() : '',
                orderNum: idx
            };
        }).filter(c => c.value),
        media: Array.from(document.querySelectorAll('.media-item')).map(el => {
            const select = el.querySelector('select');
            const inputs = el.querySelectorAll('input');
            return {
                mediaType: select ? select.value : 'link',
                description: inputs[0] ? inputs[0].value : '',
                url: inputs[1] ? inputs[1].value : ''
            };
        }).filter(m => m.url)
    };

    console.log('Saving article:', articleData);

    try {
        let savedArticle;
        if (currentArticle) {
            savedArticle = await api.adminUpdateArticle(currentArticle.id, articleData);
        } else {
            savedArticle = await api.adminCreateArticle(articleData);
        }

        closeArticleModal();
        loadArticles();
        toast(trans.successSaved, 'success');
    } catch (error) {
        console.error('Error saving article:', error);
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

async function deleteArticle(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!await showConfirm(trans.confirmDelete)) return;

    try {
        await api.adminDeleteArticle(id);
        loadArticles();
        toast(trans.deleted, 'success');
    } catch (error) {
        console.error('Error deleting article:', error);
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

function addSection(section = null, preselectedTypeId = null, addedByCategoryId = null) {
    const trans = TRANSLATIONS[adminLanguage];
    const container = document.getElementById('sectionsContainer');
    const div = document.createElement('div');
    div.className = 'section-item';

    const selectedId = section ? section.sectionTypeId : preselectedTypeId;
    if (selectedId) div.dataset.sectionTypeId = selectedId;
    if (addedByCategoryId) div.dataset.addedByCategoryId = addedByCategoryId;

    const sectionTypeOptions = [...sectionTypes]
        .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
        .map(st => `<option value="${st.id}" ${selectedId && selectedId === st.id ? 'selected' : ''}>${st.name}</option>`)
        .join('');

    const autoBadge = addedByCategoryId
        ? `<span class="section-auto-badge" title="Добавлено автоматически из категории">авто</span>`
        : '';

    const existingContent = (section && section.content) ? section.content : '';

    div.innerHTML = `
        <div class="section-item-header">
            <span class="drag-handle" title="Перетащить">⠿</span>
            <div style="display:flex;align-items:center;gap:8px;flex:1">
                <select>${sectionTypeOptions}</select>
                ${autoBadge}
            </div>
            <button type="button" class="btn-remove" onclick="removeBlock(this.closest('.section-item'))" title="Удалить">✕</button>
        </div>
        ${buildRteToolbar()}
        <div class="rich-editor-content" contenteditable="true"
            data-placeholder="Введите содержимое секции...">${existingContent}</div>
    `;

    container.appendChild(makeInsertZone());
    container.appendChild(div);

    const editorEl = div.querySelector('.rich-editor-content');
    if (editorEl) rteAttachPasteHandler(editorEl);
}

function addHeading(existingTitle = '') {
    const container = document.getElementById('sectionsContainer');
    const div = document.createElement('div');
    div.className = 'section-heading-block';
    div.dataset.isHeading = 'true';
    div.innerHTML = `
        <div class="section-heading-inner">
            <span class="drag-handle" title="Перетащить">⠿</span>
            <span class="section-heading-icon">▶</span>
            <input type="text" class="section-heading-input"
                placeholder="Название раздела..."
                value="${existingTitle}">
            <button type="button" onclick="removeBlock(this.closest('.section-heading-block'))"
                style="background:none;border:none;color:#aaa;cursor:pointer;font-size:16px;padding:0 4px">✕</button>
        </div>
    `;
    container.appendChild(makeInsertZone());
    container.appendChild(div);
}

function removeBlock(el) {
    if (!el) return;
    const prev = el.previousElementSibling;
    if (prev && prev.classList.contains('section-insert-zone')) prev.remove();
    el.remove();
}

function makeInsertZone() {
    const zone = document.createElement('div');
    zone.className = 'section-insert-zone';
    zone.innerHTML = `
        <div class="section-insert-zone-btns">
            <button type="button" onclick="insertSectionBefore(this)">+ Секция</button>
            <button type="button" onclick="insertHeadingBefore(this)">+ Заголовок</button>
        </div>`;
    return zone;
}

function insertSectionBefore(btn) {
    const zone = btn.closest('.section-insert-zone');
    const container = document.getElementById('sectionsContainer');
    const trans = TRANSLATIONS[adminLanguage];

    const newZone = makeInsertZone();
    const div = document.createElement('div');
    div.className = 'section-item';

    const sectionTypeOptions = [...sectionTypes]
        .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
        .map(st => `<option value="${st.id}">${st.name}</option>`)
        .join('');

    div.innerHTML = `
        <div class="section-item-header">
            <span class="drag-handle" title="Перетащить">⠿</span>
            <div style="display:flex;align-items:center;gap:8px;flex:1">
                <select>${sectionTypeOptions}</select>
            </div>
            <button type="button" class="btn-remove" onclick="removeBlock(this.closest('.section-item'))" title="Удалить">✕</button>
        </div>
        ${buildRteToolbar()}
        <div class="rich-editor-content" contenteditable="true"
            data-placeholder="Введите содержимое секции..."></div>
    `;

    zone.after(newZone);
    newZone.after(div);

    const editorEl = div.querySelector('.rich-editor-content');
    if (editorEl) rteAttachPasteHandler(editorEl);
}

function insertHeadingBefore(btn) {
    const zone = btn.closest('.section-insert-zone');

    const newZone = makeInsertZone();
    const div = document.createElement('div');
    div.className = 'section-heading-block';
    div.dataset.isHeading = 'true';
    div.innerHTML = `
        <div class="section-heading-inner">
            <span class="drag-handle" title="Перетащить">⠿</span>
            <span class="section-heading-icon">▶</span>
            <input type="text" class="section-heading-input"
                placeholder="Название раздела...">
            <button type="button" onclick="removeBlock(this.closest('.section-heading-block'))"
                style="background:none;border:none;color:#aaa;cursor:pointer;font-size:16px;padding:0 4px">✕</button>
        </div>
    `;

    zone.after(newZone);
    newZone.after(div);
}

(function initSectionsDnD() {
    const containerId = 'sectionsContainer';
    let dragEl = null;

    function getContainer() {
        return document.getElementById(containerId);
    }

    function isBlock(el) {
        return el.classList.contains('section-item') || el.classList.contains('section-heading-block');
    }

    function makeDraggable(el) {
        if (el.dataset.dndInit) return;
        el.dataset.dndInit = '1';
        el.setAttribute('draggable', 'false');

        const handle = el.querySelector('.drag-handle');
        if (!handle) return;

        handle.addEventListener('mousedown', () => {
            el.setAttribute('draggable', 'true');
        });
        handle.addEventListener('mouseup', () => {
            el.setAttribute('draggable', 'false');
        });

        el.addEventListener('dragstart', (e) => {
            dragEl = el;
            e.dataTransfer.effectAllowed = 'move';
            requestAnimationFrame(() => el.classList.add('sections-dragging'));
        });

        el.addEventListener('dragend', () => {
            el.setAttribute('draggable', 'false');
            el.classList.remove('sections-dragging');
            clearDropIndicators();
            rebuildInsertZones();
            dragEl = null;
        });
    }

    function clearDropIndicators() {
        const c = getContainer();
        if (!c) return;
        c.querySelectorAll('.drag-over-top, .drag-over-bottom').forEach(el => {
            el.classList.remove('drag-over-top', 'drag-over-bottom');
        });
    }

    function getDropTarget(e) {
        const c = getContainer();
        if (!c) return null;
        for (const child of c.children) {
            if (!isBlock(child)) continue; 
            if (child === dragEl) continue;
            const rect = child.getBoundingClientRect();
            if (e.clientY >= rect.top && e.clientY <= rect.bottom) {
                return child;
            }
        }
        return null;
    }

    const observer = new MutationObserver(() => {
        const c = getContainer();
        if (!c) return;
        c.querySelectorAll('.section-item, .section-heading-block').forEach(makeDraggable);
    });

    document.addEventListener('DOMContentLoaded', () => {
        const c = getContainer();
        if (c) {
            observer.observe(c, { childList: true });

            c.addEventListener('dragover', (e) => {
                if (!dragEl) return;
                e.preventDefault();
                e.dataTransfer.dropEffect = 'move';
                clearDropIndicators();
                const target = getDropTarget(e);
                if (!target) return;
                const rect = target.getBoundingClientRect();
                const mid  = rect.top + rect.height / 2;
                target.classList.add(e.clientY < mid ? 'drag-over-top' : 'drag-over-bottom');
            });

            c.addEventListener('dragleave', (e) => {
                if (!c.contains(e.relatedTarget)) clearDropIndicators();
            });

            c.addEventListener('drop', (e) => {
                if (!dragEl) return;
                e.preventDefault();
                clearDropIndicators();
                const target = getDropTarget(e);
                if (!target || target === dragEl) return;
                const rect = target.getBoundingClientRect();
                const mid  = rect.top + rect.height / 2;
                if (e.clientY < mid) {
                    c.insertBefore(dragEl, target);
                } else {
                    c.insertBefore(dragEl, target.nextSibling);
                }
                
            });
        }
    });
})();

function rebuildInsertZones() {
    const c = document.getElementById('sectionsContainer');
    if (!c) return;
    
    c.querySelectorAll('.section-insert-zone').forEach(z => z.remove());
    
    c.querySelectorAll('.section-item, .section-heading-block').forEach(block => {
        c.insertBefore(makeInsertZone(), block);
    });
}

function buildRteToolbar() {
    return `
    <div class="rich-editor-toolbar">
        <button type="button" title="Жирный"        onmousedown="rteMouseDown(event,this,'bold')"><b>B</b></button>
        <button type="button" title="Курсив"         onmousedown="rteMouseDown(event,this,'italic')"><i>I</i></button>
        <button type="button" title="Подчёркнутый"  onmousedown="rteMouseDown(event,this,'underline')"><u>U</u></button>
        <span class="rte-sep"></span>
        <button type="button" title="Заголовок H2"  onmousedown="rteMouseDown(event,this,'formatBlock','h2')">H2</button>
        <button type="button" title="Заголовок H3"  onmousedown="rteMouseDown(event,this,'formatBlock','h3')">H3</button>
        <button type="button" title="Заголовок H4"  onmousedown="rteMouseDown(event,this,'formatBlock','h4')">H4</button>
        <button type="button" title="Обычный абзац" onmousedown="rteMouseDown(event,this,'formatBlock','p')">¶</button>
        <span class="rte-sep"></span>
        <button type="button" title="Маркированный список" onmousedown="rteMouseDown(event,this,'insertUnorderedList')">• —</button>
        <button type="button" title="Нумерованный список"  onmousedown="rteMouseDown(event,this,'insertOrderedList')">1.</button>
        <span class="rte-sep"></span>
        <span class="rte-fontsize-wrap" title="Размер текста (px)">
            <input type="number" class="rte-fontsize-input" value="14" min="8" max="72" step="1"
                placeholder="px"
                onkeydown="if(event.key==='Enter'){event.preventDefault();rteFontSizePx(this)}"
                onfocus="rteSaveSel(this)">
            <button type="button" class="rte-fontsize-apply" onmousedown="rteFontSizeApply(event,this)" title="Применить размер">✓</button>
        </span>
        <input type="color" class="rte-color" title="Цвет текста"
            value="#333333"
            onmousedown="rteSaveSel(this)"
            onchange="rteColor(this)"
            style="width:24px;height:24px;padding:1px;border:1px solid var(--border-color);border-radius:3px;cursor:pointer;flex-shrink:0">
        <span class="rte-sep"></span>
        <button type="button" title="Ссылка"                onmousedown="rteMouseDown(event,this,'_link')">🔗</button>
        <button type="button" title="Убрать форматирование" onmousedown="rteMouseDown(event,this,'removeFormat')">✕</button>
    </div>`;
}

function toggleSectionMode(checkbox) {
    const sectionItem = checkbox.closest('.section-item');
    const textMode   = sectionItem.querySelector('.section-text-mode');
    const fieldsMode = sectionItem.querySelector('.section-fields-mode');
    if (checkbox.checked) {
        textMode.style.display   = 'none';
        fieldsMode.style.display = 'block';
        
        const list = fieldsMode.querySelector('.section-fields-list');
        if (list.children.length === 0) {
            addSectionField(fieldsMode.querySelector('button'));
        }
    } else {
        textMode.style.display   = 'block';
        fieldsMode.style.display = 'none';
    }
}

function addSectionField(btn, field = null) {
    
    const list = btn.closest('.section-fields-mode').querySelector('.section-fields-list');
    const row = document.createElement('div');
    row.style.cssText = 'display:grid;grid-template-columns:1fr 2fr auto;gap:6px;margin-bottom:6px;align-items:center';
    row.innerHTML = `
        <input type="text" placeholder="Название поля" value="${field && field.key ? field.key : ''}"
            style="padding:7px 9px;border:1px solid var(--border-color);border-radius:4px;font-size:13px">
        <input type="text" placeholder="Значение" value="${field && field.value ? field.value : ''}"
            style="padding:7px 9px;border:1px solid var(--border-color);border-radius:4px;font-size:13px">
        <button type="button" onclick="this.parentElement.remove()"
            style="background:var(--danger-color);color:#fff;border:none;border-radius:4px;padding:5px 8px;cursor:pointer;font-size:13px">✕</button>
    `;
    list.appendChild(row);
}

function rteGetEditor(el) {
    const toolbar = el.closest('.rich-editor-toolbar');
    if (!toolbar) return null;
    
    let next = toolbar.nextElementSibling;
    while (next) {
        if (next.classList.contains('rich-editor-content')) return next;
        next = next.nextElementSibling;
    }
    return null;
}

const _savedRanges = new WeakMap();
let _lastEditor = null;

function rteSaveSelection() {
    
    const editor = this instanceof HTMLElement ? this : _lastEditor;
    if (!editor) return;
    const sel = window.getSelection();
    if (sel && sel.rangeCount > 0) {
        _savedRanges.set(editor, sel.getRangeAt(0).cloneRange());
        _lastEditor = editor;
    }
}

function rteRestoreSelection(editor) {
    const range = editor ? _savedRanges.get(editor) : null;
    if (!range) return false;
    const sel = window.getSelection();
    sel.removeAllRanges();
    sel.addRange(range);
    return !sel.isCollapsed;
}

function rteSaveSel(el) {
    const editor = rteGetEditor(el);
    if (!editor) return;
    const sel = window.getSelection();
    if (sel && sel.rangeCount > 0) {
        _savedRanges.set(editor, sel.getRangeAt(0).cloneRange());
        _lastEditor = editor;
    }
}

function rteMouseDown(event, btn, command, value) {
    event.preventDefault(); 
    const editor = rteGetEditor(btn);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    if (command === '_link') {
        rteInsertLink(btn);
        return;
    }
    document.execCommand(command, false, value || null);
    updateRteToolbar(btn.closest('.rich-editor-toolbar'));
}

function rteFontSizeApply(event, btn) {
    event.preventDefault();
    const wrap  = btn.closest('.rte-fontsize-wrap');
    const input = wrap ? wrap.querySelector('.rte-fontsize-input') : null;
    if (!input) return;
    const editor = rteGetEditor(btn);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    const px = parseInt(input.value);
    if (!px || px < 8 || px > 72) return;
    const sel = window.getSelection();
    if (!sel || sel.rangeCount === 0) return;
    if (!sel.isCollapsed) {
        const range = sel.getRangeAt(0);
        
        const frag = range.extractContents();
        frag.querySelectorAll('span[style*="font-size"]').forEach(s => {
            s.style.fontSize = '';
            if (!s.getAttribute('style')) s.replaceWith(...s.childNodes);
        });
        const wrapper = document.createElement('span');
        wrapper.style.fontSize = px + 'px';
        wrapper.appendChild(frag);
        range.insertNode(wrapper);
        range.selectNodeContents(wrapper);
        sel.removeAllRanges();
        sel.addRange(range);
    } else {
        
        editor.dataset.nextFontSize = px;
    }
}

function rteCmd(btn, command, value = null) {
    const editor = rteGetEditor(btn);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    document.execCommand(command, false, value);
    updateRteToolbar(btn.closest('.rich-editor-toolbar'));
}

function rteInsertLink(btn) {
    const editor = rteGetEditor(btn);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    const url = prompt('Введите URL ссылки:', 'https://');
    if (url && url !== 'https://') {
        document.execCommand('createLink', false, url);
        editor.querySelectorAll('a:not([target])').forEach(a => {
            a.target = '_blank';
            a.rel = 'noopener noreferrer';
        });
    }
}

function rteFontSizePx(input) {
    const px = parseInt(input.value);
    if (!px || px < 8 || px > 72) return;
    const editor = rteGetEditor(input);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    const sel = window.getSelection();
    if (!sel || sel.rangeCount === 0) return;

    if (!sel.isCollapsed) {
        const range = sel.getRangeAt(0);
        const frag = range.extractContents();
        frag.querySelectorAll('span[style*="font-size"]').forEach(s => {
            s.style.fontSize = '';
            if (!s.getAttribute('style')) s.replaceWith(...s.childNodes);
        });
        const wrapper = document.createElement('span');
        wrapper.style.fontSize = px + 'px';
        wrapper.appendChild(frag);
        range.insertNode(wrapper);
        range.selectNodeContents(wrapper);
        sel.removeAllRanges();
        sel.addRange(range);
    } else {
        editor.dataset.nextFontSize = px;
    }
}

function rteColor(input) {
    const editor = rteGetEditor(input);
    if (!editor) return;
    editor.focus();
    rteRestoreSelection(editor);
    const sel = window.getSelection();
    if (sel && !sel.isCollapsed) {
        document.execCommand('foreColor', false, input.value);
    }
    editor.dataset.nextColor = input.value;
}

function updateRteToolbar(toolbar) {
    if (!toolbar) return;
    const cmds = ['bold', 'italic', 'underline', 'insertUnorderedList', 'insertOrderedList'];
    cmds.forEach(cmd => {
        const btn = toolbar.querySelector(`[onclick*="${cmd}"]`);
        if (btn) btn.classList.toggle('rte-active', document.queryCommandState(cmd));
    });
}

function rteAttachPasteHandler(editor) {
    editor.addEventListener('paste', (e) => {
        e.preventDefault();
        
        const text = (e.clipboardData || window.clipboardData).getData('text/plain');
        if (!text) return;
        
        document.execCommand('insertText', false, text);
    });

    const saveForEditor = () => {
        const sel = window.getSelection();
        if (sel && sel.rangeCount > 0) {
            _savedRanges.set(editor, sel.getRangeAt(0).cloneRange());
            _lastEditor = editor;
        }
    };
    editor.addEventListener('mouseup', saveForEditor);
    editor.addEventListener('keyup',   saveForEditor);
    editor.addEventListener('focus',   saveForEditor);
}

const CONTACT_TYPES = [
    { value: 'website',   label: '🌐 Сайт',        placeholder: 'https://example.com' },
    { value: 'phone',     label: '📞 Телефон',      placeholder: '+375 (29) 000-00-00' },
    { value: 'email',     label: '✉️ Email',         placeholder: 'info@example.com' },
    { value: 'address',   label: '📍 Адрес',        placeholder: 'г. Гродно, ул. ...' },
    { value: 'vk',        label: '💬 ВКонтакте',    placeholder: 'https://vk.com/...' },
    { value: 'telegram',  label: '✈️ Telegram',      placeholder: 'https://t.me/...' },
    { value: 'instagram', label: '📸 Instagram',    placeholder: 'https://instagram.com/...' },
    { value: 'youtube',   label: '▶️ YouTube',       placeholder: 'https://youtube.com/...' },
    { value: 'other',     label: '🔗 Другое',        placeholder: 'Значение' },
];

function addContact(contact = null) {
    const container = document.getElementById('contactsContainer');
    const div = document.createElement('div');
    div.className = 'contact-item';

    const selectedType = (contact && contact.type)  ? contact.type  : 'website';
    const contactValue = (contact && contact.value) ? contact.value : '';

    const typeOptions = CONTACT_TYPES.map(ct =>
        `<option value="${ct.value}" ${selectedType === ct.value ? 'selected' : ''}>${ct.label}</option>`
    ).join('');

    const currentType = CONTACT_TYPES.find(ct => ct.value === selectedType) || CONTACT_TYPES[0];

    div.innerHTML = `
        <select class="contact-type-select" onchange="onContactTypeChange(this)">
            ${typeOptions}
        </select>
        <input type="text" class="contact-value-input"
            placeholder="${currentType.placeholder}"
            value="${contactValue}">
        <button type="button" onclick="this.parentElement.remove()">✕</button>
    `;

    container.appendChild(div);
}

function onContactTypeChange(select) {
    const ct = CONTACT_TYPES.find(t => t.value === select.value);
    if (ct) {
        const input = select.parentElement.querySelector('.contact-value-input');
        if (input) input.placeholder = ct.placeholder;
    }
}

function addMedia(media = null) {
    const trans = TRANSLATIONS[adminLanguage];
    const container = document.getElementById('mediaContainer');
    const div = document.createElement('div');
    div.className = 'media-item';

    const mediaType = (media && media.mediaType) ? media.mediaType : (mediaTypes.length > 0 ? mediaTypes[0].code : 'youtube');
    const mediaDescription = (media && media.description) ? media.description : '';
    const mediaUrl = (media && media.url) ? media.url : '';

    const typeList = mediaTypes.length > 0
        ? mediaTypes
        : [
            { code: 'youtube', name: 'YouTube' },
            { code: 'link',    name: trans.link    || 'Link' },
            { code: 'image',   name: trans.image   || 'Image' },
            { code: 'video',   name: trans.video   || 'Video' }
          ];

    const mediaTypeOptions = typeList.map(mt =>
        `<option value="${mt.code}" ${mediaType === mt.code ? 'selected' : ''}>${mt.name}</option>`
    ).join('');

    div.innerHTML = `
        <select>${mediaTypeOptions}</select>
        <input type="text" placeholder="${trans.mediaDescription}" value="${mediaDescription}">
        <input type="text" placeholder="URL" value="${mediaUrl}">
        <button type="button" class="btn-remove" onclick="this.parentElement.remove()" title="Удалить">✕</button>
    `;

    container.appendChild(div);
}

async function loadCategories() {
    try {
        categories = await api.getAllCategories(1);
        renderCategoriesCheckbox();
        renderCategoriesList();
    } catch (error) {
        console.error('Error loading categories:', error);
    }
}

function renderCategoriesCheckbox() {
    const select = document.getElementById('articleCategory');
    if (!select) return;

    const savedValue = select.value;
    select.innerHTML = '<option value="">— Без категории —</option>';

    const sorted = [...categories]
        .filter(cat => !cat.parentId)
        .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));

    const addOptions = (list, level = 0) => {
        list.forEach(cat => {
            const opt = document.createElement('option');
            opt.value = cat.id;
            opt.textContent = '\u00a0\u00a0\u00a0\u00a0'.repeat(level) + cat.name;
            select.appendChild(opt);
            if (cat.children && cat.children.length > 0) {
                const sortedChildren = [...cat.children].sort((a, b) =>
                    a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
                addOptions(sortedChildren, level + 1);
            }
        });
    };

    addOptions(sorted);

    if (savedValue) select.value = savedValue;
}

async function loadTags() {
    try {
        tags = await api.getTags();
        renderTagsList();
    } catch (error) {
        console.error('Error loading tags:', error);
    }
}

async function loadAllSectionTypes() {
    try {
        allSectionTypes = await api.getAllSectionTypes();
        sectionTypes = allSectionTypes; 
        renderSectionTypesList();
        populateCstSectionTypeSelect();
    } catch (error) {
        console.error('Error loading section types:', error);
    }
}

async function loadMediaTypes() {
    try {
        mediaTypes = await api.getMediaTypes();
    } catch (error) {
        console.error('Error loading media types:', error);
        mediaTypes = []; 
    }
}

async function loadArticleFormData(languageId) {
    try {
        const [cats, filteredSectionTypes, filteredTags] = await Promise.all([
            api.getAllCategories(languageId),
            api.getSectionTypes(languageId),
            api.getTagsByLanguage(languageId)
        ]);
        if (Number(document.getElementById('articleLanguage').value) !== Number(languageId)) return;
        categories = cats;
        sectionTypes = filteredSectionTypes;
        
        articleTags = filteredTags || [];
        renderCategoriesCheckbox();
        
        initTagInput();
    } catch (error) {
        console.error('Error loading article form data for language', languageId, error);
    }
}

function initTagInput() {
    if (window._tagInput) {
        window._tagInput.destroy();
    }
    window._tagInput = new TagInput({
        wrapper:     document.getElementById('tagInputWrapper'),
        chipsEl:     document.getElementById('tagChips'),
        input:       document.getElementById('articleTags'),
        suggestions: document.getElementById('tagSuggestions'),
        pool:        articleTags.map(t => t.name)
    });
}

class TagInput {
    constructor({ wrapper, chipsEl, input, suggestions, pool = [] }) {
        this.wrapper     = wrapper;
        this.chipsEl     = chipsEl;
        this.input       = input;
        this.suggestions = suggestions;
        this.pool        = pool;   
        this.selected    = [];     
        this.activeIdx   = -1;

        this._onInput    = this._onInput.bind(this);
        this._onKeyDown  = this._onKeyDown.bind(this);
        this._onBlur     = this._onBlur.bind(this);
        this._onWrapClick = this._onWrapClick.bind(this);

        input.addEventListener('input',   this._onInput);
        input.addEventListener('keydown', this._onKeyDown);
        input.addEventListener('blur',    this._onBlur);
        wrapper.addEventListener('click', this._onWrapClick);
    }

    destroy() {
        this.input.removeEventListener('input',   this._onInput);
        this.input.removeEventListener('keydown', this._onKeyDown);
        this.input.removeEventListener('blur',    this._onBlur);
        this.wrapper.removeEventListener('click', this._onWrapClick);
        this.hideSuggestions();
    }

    getTags() { return [...this.selected]; }

    setTags(names) {
        this.selected = [];
        this.chipsEl.innerHTML = '';
        names.forEach(n => this._addTag(n));
    }

    _addTag(name) {
        name = name.trim();
        if (!name || this.selected.includes(name)) return;
        this.selected.push(name);

        const chip = document.createElement('span');
        chip.className = 'tag-chip';
        chip.innerHTML = `${name}<button type="button" class="tag-chip-remove" title="Удалить">✕</button>`;
        chip.querySelector('.tag-chip-remove').addEventListener('click', (e) => {
            e.stopPropagation();
            this.selected = this.selected.filter(t => t !== name);
            chip.remove();
        });
        this.chipsEl.appendChild(chip);
    }

    _onWrapClick(e) {
        if (!e.target.classList.contains('tag-chip-remove')) {
            this.input.focus();
        }
    }

    _onInput() {
        const val = this.input.value;
        
        if (val.endsWith(',') || val.endsWith(';')) {
            const name = val.slice(0, -1).trim();
            if (name) this._addTag(name);
            this.input.value = '';
            this.hideSuggestions();
            return;
        }
        this._showSuggestions(val.trim());
    }

    _onKeyDown(e) {
        const val = this.input.value.trim();
        const items = this.suggestions.querySelectorAll('.tag-suggestion-item');

        if (e.key === 'Enter' || e.key === 'Tab') {
            e.preventDefault();
            if (this.activeIdx >= 0 && items[this.activeIdx]) {
                this._selectSuggestion(items[this.activeIdx].dataset.value);
            } else if (val) {
                this._addTag(val);
                this.input.value = '';
                this.hideSuggestions();
            }
        } else if (e.key === 'ArrowDown') {
            e.preventDefault();
            this.activeIdx = Math.min(this.activeIdx + 1, items.length - 1);
            this._highlightSuggestion(items);
        } else if (e.key === 'ArrowUp') {
            e.preventDefault();
            this.activeIdx = Math.max(this.activeIdx - 1, -1);
            this._highlightSuggestion(items);
        } else if (e.key === 'Backspace' && !val && this.selected.length > 0) {
            
            const last = this.selected[this.selected.length - 1];
            this.selected.pop();
            const chips = this.chipsEl.querySelectorAll('.tag-chip');
            if (chips.length) chips[chips.length - 1].remove();
        } else if (e.key === 'Escape') {
            this.hideSuggestions();
        }
    }

    _onBlur() {
        
        setTimeout(() => {
            const val = this.input.value.trim();
            if (val) {
                this._addTag(val);
                this.input.value = '';
            }
            this.hideSuggestions();
        }, 150);
    }

    _showSuggestions(query) {
        if (!query) { this.hideSuggestions(); return; }

        const lower = query.toLowerCase();
        const matches = this.pool
            .filter(t => t.toLowerCase().includes(lower) && !this.selected.includes(t))
            .slice(0, 8);

        const exactMatch = this.pool.some(t => t.toLowerCase() === lower);
        const showNew    = !exactMatch && !this.selected.includes(query);

        if (matches.length === 0 && !showNew) { this.hideSuggestions(); return; }

        this.activeIdx = -1;
        this.suggestions.innerHTML = '';

        matches.forEach(t => {
            const item = document.createElement('div');
            item.className = 'tag-suggestion-item';
            item.dataset.value = t;
            
            const escaped = t.replace(/[&<>"]/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
            const lowerEscaped = escaped.toLowerCase();
            const idx = lowerEscaped.indexOf(lower);
            item.innerHTML = idx >= 0
                ? escaped.slice(0, idx)
                  + `<mark>${escaped.slice(idx, idx + lower.length)}</mark>`
                  + escaped.slice(idx + lower.length)
                : escaped;
            item.addEventListener('mousedown', (e) => {
                e.preventDefault();
                this._selectSuggestion(t);
            });
            this.suggestions.appendChild(item);
        });

        if (showNew) {
            const item = document.createElement('div');
            item.className = 'tag-suggestion-item';
            item.dataset.value = query;
            item.innerHTML = `<span>${query}</span> <span class="tag-suggestion-new">+ новый тег</span>`;
            item.addEventListener('mousedown', (e) => {
                e.preventDefault();
                this._selectSuggestion(query);
            });
            this.suggestions.appendChild(item);
        }

        this.suggestions.style.display = 'block';
    }

    _selectSuggestion(value) {
        this._addTag(value);
        this.input.value = '';
        this.hideSuggestions();
        this.input.focus();
    }

    _highlightSuggestion(items) {
        items.forEach((el, i) => el.classList.toggle('active', i === this.activeIdx));
        if (this.activeIdx >= 0 && items[this.activeIdx]) {
            items[this.activeIdx].scrollIntoView({ block: 'nearest' });
        }
    }

    hideSuggestions() {
        this.suggestions.style.display = 'none';
        this.activeIdx = -1;
    }
}

async function loadSectionTypesForCategories(categoryIds) {
    if (!categoryIds || categoryIds.length === 0) return [];
    try {
        const results = await Promise.all(
            categoryIds.map(id => api.getCategorySectionTypeDTOs(id))
        );
        const merged = {};
        results.flat().forEach(st => { merged[st.id] = st; });
        return Object.values(merged);
    } catch (error) {
        console.error('Error loading category section types:', error);
        return [];
    }
}

function renderCategoriesList() {
    const container = document.getElementById('categoriesList');
    const trans = TRANSLATIONS[adminLanguage];

    if (!categories || categories.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noResults}</p>`;
        return;
    }

    let html = `
        <table>
            <thead>
                <tr>
                    <th>Название</th>
                    <th>Описание</th>
                    <th>${trans.actions}</th>
                </tr>
            </thead>
            <tbody>
    `;

    const renderRow = (cat, level = 0) => {
        const pad = '&nbsp;&nbsp;&nbsp;&nbsp;'.repeat(level);
        const arrow = level > 0 ? '↳ ' : '';
        const safeName = cat.name.replace(/'/g, "\\'");
        html += `
            <tr>
                <td>${pad}${arrow}<strong>${cat.name}</strong></td>
                <td style="font-size:13px;color:#666">${cat.description || '—'}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-secondary btn-small"
                            onclick="openCategoryModal(null, ${cat.id})"
                            title="Добавить подкатегорию">+ Подкат.</button>
                        <button class="btn btn-secondary btn-small"
                            onclick="openCategorySectionTypesModal(${cat.id}, '${safeName}')">Секции</button>
                        <button class="btn btn-primary btn-small"
                            onclick="openCategoryModal(${cat.id})">Изменить</button>
                        <button class="btn btn-danger btn-small"
                            onclick="deleteCategory(${cat.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
        if (cat.children && cat.children.length > 0) {
            [...cat.children]
                .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
                .forEach(child => renderRow(child, level + 1));
        }
    };

    [...categories]
        .filter(cat => !cat.parentId)
        .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
        .forEach(cat => renderRow(cat));

    html += `</tbody></table>`;
    container.innerHTML = `<div class="articles-table">${html}</div>`;
}

let currentCategoryId   = null;
let currentCategoryParentId = null;

function openCategoryModal(id = null, parentId = null) {
    currentCategoryId       = id;
    currentCategoryParentId = parentId;

    document.getElementById('categoryForm').reset();

    if (id) {
        
        document.getElementById('categoryModalTitle').textContent = 'Редактировать категорию';
        api.getCategory(id).then(cat => {
            document.getElementById('categoryLanguage').value    = cat.languageId || 1;
            document.getElementById('categoryName').value        = cat.name || '';
            document.getElementById('categoryDescription').value = cat.description || '';
            populateCategoryParentSelect(id, cat.parentId);
            document.getElementById('categoryModal').classList.add('active');
        }).catch(err => toast('Ошибка загрузки: ' + err.message, 'error'));
    } else {
        
        document.getElementById('categoryModalTitle').textContent =
            parentId ? 'Новая подкатегория' : 'Новая категория';
        populateCategoryParentSelect(null, parentId);
        document.getElementById('categoryModal').classList.add('active');
    }
}

function closeCategoryModal() {
    document.getElementById('categoryModal').classList.remove('active');
    currentCategoryId       = null;
    currentCategoryParentId = null;
}

function populateCategoryParentSelect(excludeId, selectedParentId = null) {
    const select = document.getElementById('categoryParent');
    select.innerHTML = '<option value="">— Нет (корневая) —</option>';

    const addOptions = (list, level = 0) => {
        [...list]
            .sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
            .forEach(cat => {
                if (cat.id === excludeId) return;
                const opt = document.createElement('option');
                opt.value = cat.id;
                opt.textContent = '\u00a0\u00a0\u00a0\u00a0'.repeat(level) + cat.name;
                if (cat.id === selectedParentId) opt.selected = true;
                select.appendChild(opt);
                if (cat.children && cat.children.length > 0) {
                    addOptions(cat.children, level + 1);
                }
            });
    };

    addOptions(categories.filter(cat => !cat.parentId));
}

async function saveCategoryModal() {
    const name = document.getElementById('categoryName').value.trim();
    if (!name) { toast('Название обязательно', 'warn'); return; }

    const languageId = parseInt(document.getElementById('categoryLanguage').value) || 1;
    
    const code = generateSlugPreview(name) || ('cat_' + Date.now());

    const allCatsFlat = flattenCategories(categories);
    const dupName = allCatsFlat.find(c =>
        c.name.toLowerCase() === name.toLowerCase() &&
        c.languageId === languageId &&
        c.id !== currentCategoryId
    );
    if (dupName) {
        toast(`Категория с названием "${name}" уже существует`, 'warn');
        return;
    }

    const parentVal = document.getElementById('categoryParent').value;
    const data = {
        name,
        code,
        description: document.getElementById('categoryDescription').value.trim(),
        languageId,
        parentId: parentVal ? parseInt(parentVal) : null
    };

    const trans = TRANSLATIONS[adminLanguage];
    try {
        if (currentCategoryId) {
            await api.updateCategory(currentCategoryId, data);
        } else {
            await api.createCategory(data);
        }
        closeCategoryModal();
        categories = await api.getAllCategories(1);
        renderCategoriesCheckbox();
        renderCategoriesList();
    } catch (error) {
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

function flattenCategories(list) {
    const result = [];
    const walk = (cats) => {
        cats.forEach(c => {
            result.push(c);
            if (c.children && c.children.length > 0) walk(c.children);
        });
    };
    walk(list);
    return result;
}

async function deleteCategory(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!await showConfirm('Удалить категорию? Все подкатегории тоже будут удалены.')) return;
    try {
        await api.deleteCategory(id);
        categories = await api.getAllCategories(1);
        renderCategoriesCheckbox();
        renderCategoriesList();
    } catch (error) {
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

function renderTagsList() {
    const container = document.getElementById('tagsList');
    const trans = TRANSLATIONS[adminLanguage];
    
    if (!tags || tags.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noResults}</p>`;
        return;
    }

    const sorted = [...tags].sort((a, b) =>
        a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));

    let html = `
        <table>
            <thead>
                <tr>
                    <th>${trans.title}</th>
                    <th>${trans.actions}</th>
                </tr>
            </thead>
            <tbody>
    `;

    sorted.forEach(tag => {
        html += `
            <tr>
                <td>${tag.name}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-danger btn-small" onclick="deleteTag(${tag.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
    });

    html += `</tbody></table>`;
    container.innerHTML = html;
}

function openTagModal() {
    const trans = TRANSLATIONS[adminLanguage];
    const tagName = prompt(trans.title + ':');
    if (!tagName) return;

    const tagData = {
        name: tagName
    };

    saveTagData(tagData);
}

async function saveTagData(tagData) {
    const trans = TRANSLATIONS[adminLanguage];
    try {
        await api.createTag(tagData);
        loadTags();
        toast(trans.successSaved, 'success');
    } catch (error) {
        console.error('Error saving tag:', error);
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

async function deleteTag(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!await showConfirm(trans.confirmDelete)) return;

    try {
        await api.deleteTag(id);
        loadTags();
        toast(trans.deleted, 'success');
    } catch (error) {
        console.error('Error deleting tag:', error);
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

function renderSectionTypesList() {
    const container = document.getElementById('sectionTypesList');
    const trans = TRANSLATIONS[adminLanguage];
    const filterLang = parseInt(document.getElementById('stLangFilter')?.value || '0');

    if (!allSectionTypes || allSectionTypes.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noResults}</p>`;
        return;
    }

    const langMap  = { 1: '🇷🇺 Русский', 2: '🇧🇾 Беларуская', 3: '🇬🇧 English', 4: '🇨🇳 中文' };
    const langOrder = [1, 2, 3, 4];

    let filtered = filterLang > 0
        ? allSectionTypes.filter(st => st.languageId === filterLang)
        : allSectionTypes;

    const byLang = {};
    filtered.forEach(st => {
        if (!byLang[st.languageId]) byLang[st.languageId] = [];
        byLang[st.languageId].push(st);
    });

    let html = '';

    langOrder.forEach(langId => {
        const group = byLang[langId];
        if (!group || group.length === 0) return;

        const sorted = [...group].sort((a, b) =>
            a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));

        const chips = sorted.map(st => `
            <span class="st-chip">
                <span class="st-chip-name">${st.name}</span>
                <span class="st-chip-actions">
                    <button class="st-chip-btn edit" title="Изменить" onclick="openSectionTypeModal(${st.id})">✎</button>
                    <button class="st-chip-btn del"  title="Удалить"  onclick="deleteSectionType(${st.id})">✕</button>
                </span>
            </span>
        `).join('');

        html += `
            <div class="st-group">
                <div class="st-group-header">
                    ${langMap[langId] || langId}
                    <span class="st-count">${sorted.length}</span>
                </div>
                <div class="st-chips">
                    ${chips}
                    <button class="st-chip-add" onclick="openSectionTypeModalForLang(${langId})">+ Добавить</button>
                </div>
            </div>
        `;
    });

    container.innerHTML = html || `<p class="loading">${trans.noResults}</p>`;
}

let currentSectionTypeId = null;

function openSectionTypeModal(id = null) {
    currentSectionTypeId = id;
    document.getElementById('sectionTypeForm').reset();

    if (id) {
        document.getElementById('sectionTypeModalTitle').textContent = 'Редактировать тип секции';
        const st = allSectionTypes.find(s => s.id === id);
        if (st) {
            document.getElementById('sectionTypeLanguage').value = st.languageId || 1;
            document.getElementById('sectionTypeName').value     = st.name || '';
        }
    } else {
        document.getElementById('sectionTypeModalTitle').textContent = 'Новый тип секции';
    }

    document.getElementById('sectionTypeModal').classList.add('active');
}

function openSectionTypeModalForLang(langId) {
    openSectionTypeModal(null);
    document.getElementById('sectionTypeLanguage').value = langId;
}

function closeSectionTypeModal() {
    document.getElementById('sectionTypeModal').classList.remove('active');
    currentSectionTypeId = null;
}

async function saveSectionTypeModal() {
    const name = document.getElementById('sectionTypeName').value.trim();
    const languageId = parseInt(document.getElementById('sectionTypeLanguage').value);

    if (!name) { toast('Название обязательно', 'warn'); return; }

    const code = (generateSlugPreview(name) || ('st_' + Date.now())).replace(/-/g, '_')
        + '_' + ['ru','be','en','zh'][languageId - 1];

    const dupName = allSectionTypes.find(st =>
        st.name.toLowerCase() === name.toLowerCase() &&
        st.languageId === languageId &&
        st.id !== currentSectionTypeId
    );
    if (dupName) {
        toast(`Тип секции с названием "${name}" уже существует для этого языка`, 'warn');
        return;
    }

    const data = { name, code, languageId };

    try {
        if (currentSectionTypeId) {
            await api.updateSectionType(currentSectionTypeId, data);
        } else {
            await api.createSectionType(data);
        }
        closeSectionTypeModal();
        allSectionTypes = await api.getAllSectionTypes();
        sectionTypes = allSectionTypes;
        renderSectionTypesList();
        populateCstSectionTypeSelect();
    } catch (error) {
        toast('Ошибка: ' + error.message, 'error');
    }
}

async function deleteSectionType(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!await showConfirm('Удалить тип секции? Это может затронуть статьи, использующие этот тип.')) return;
    try {
        await api.deleteSectionType(id);
        allSectionTypes = await api.getAllSectionTypes();
        sectionTypes = allSectionTypes;
        renderSectionTypesList();
        populateCstSectionTypeSelect();
    } catch (error) {
        toast(trans.errorSaving + ': ' + error.message, 'error');
    }
}

let currentCategoryForSectionTypes = null;

async function openCategorySectionTypesModal(categoryId, categoryName) {
    currentCategoryForSectionTypes = categoryId;
    const modal = document.getElementById('categorySectionTypesModal');
    document.getElementById('cstModalTitle').textContent = `Типы секций: ${categoryName}`;
    populateCstSectionTypeSelect();
    modal.classList.add('active');
    await loadCategorySectionTypes(categoryId);
}

function closeCategorySectionTypesModal() {
    document.getElementById('categorySectionTypesModal').classList.remove('active');
    currentCategoryForSectionTypes = null;
}

async function loadCategorySectionTypes(categoryId) {
    try {
        const data = await api.getCategorySectionTypes(categoryId);
        renderCategorySectionTypesList(data);
    } catch (error) {
        console.error('Error loading category section types:', error);
    }
}

function renderCategorySectionTypesList(items) {
    const container = document.getElementById('cstList');
    if (!items || items.length === 0) {
        container.innerHTML = '<p class="loading">Нет привязанных типов секций</p>';
        return;
    }

    const sorted = [...items].sort((a, b) => (a.orderNum ?? 0) - (b.orderNum ?? 0));

    const list = document.createElement('ul');
    list.id = 'cstDragList';
    list.style.cssText = 'list-style:none;padding:0;margin:0;';

    sorted.forEach(item => {
        const li = document.createElement('li');
        li.dataset.cstId = item.id;
        li.draggable = true;
        li.style.cssText = `
            display:flex;align-items:center;gap:12px;
            padding:10px 14px;margin-bottom:6px;
            background:#fff;border:1px solid var(--border-color);
            border-radius:6px;cursor:grab;user-select:none;
            transition:box-shadow 0.15s;
        `;
        li.innerHTML = `
            <span style="color:#aaa;font-size:18px;cursor:grab">⠿</span>
            <span style="flex:1;font-size:14px">${item.sectionTypeName}</span>
            <span style="font-size:12px;color:${item.isRequired ? 'var(--danger-color)' : '#aaa'}">
                ${item.isRequired ? '● обязательный' : '○ необязательный'}
            </span>
            <button class="btn btn-danger btn-small" onclick="removeCategorySectionType(${item.id})">✕</button>
        `;

        li.addEventListener('dragstart', onCstDragStart);
        li.addEventListener('dragover',  onCstDragOver);
        li.addEventListener('drop',      onCstDrop);
        li.addEventListener('dragend',   onCstDragEnd);

        list.appendChild(li);
    });

    container.innerHTML = '';
    container.appendChild(list);
}

let cstDragSrc = null;

function onCstDragStart(e) {
    cstDragSrc = this;
    this.style.opacity = '0.4';
    e.dataTransfer.effectAllowed = 'move';
}

function onCstDragOver(e) {
    e.preventDefault();
    e.dataTransfer.dropEffect = 'move';
    
    document.querySelectorAll('#cstDragList li').forEach(li => {
        li.style.boxShadow = '';
    });
    if (this !== cstDragSrc) {
        this.style.boxShadow = '0 -2px 0 0 var(--secondary-color)';
    }
    return false;
}

function onCstDrop(e) {
    e.stopPropagation();
    if (cstDragSrc === this) return;

    const list = document.getElementById('cstDragList');
    const items = Array.from(list.children);
    const srcIdx  = items.indexOf(cstDragSrc);
    const destIdx = items.indexOf(this);

    if (srcIdx < destIdx) {
        list.insertBefore(cstDragSrc, this.nextSibling);
    } else {
        list.insertBefore(cstDragSrc, this);
    }

    saveCstOrder();
    return false;
}

function onCstDragEnd() {
    this.style.opacity = '';
    document.querySelectorAll('#cstDragList li').forEach(li => {
        li.style.boxShadow = '';
    });
    cstDragSrc = null;
}

async function saveCstOrder() {
    const list = document.getElementById('cstDragList');
    if (!list) return;
    const items = Array.from(list.children);
    try {
        await Promise.all(items.map((li, idx) => {
            const id = parseInt(li.dataset.cstId);
            return api.updateCategorySectionType(id, { orderNum: idx });
        }));
    } catch (err) {
        console.error('Error saving CST order:', err);
    }
}

async function addCategorySectionType() {
    const select = document.getElementById('cstSectionTypeSelect');
    const isRequired = document.getElementById('cstIsRequired').checked;

    if (!select.value) {
        toast('Выберите тип секции', 'warn');
        return;
    }

    const list = document.getElementById('cstDragList');
    const nextOrder = list ? list.children.length : 0;

    try {
        await api.addCategorySectionType({
            categoryId: currentCategoryForSectionTypes,
            sectionTypeId: parseInt(select.value),
            orderNum: nextOrder,
            isRequired: isRequired
        });
        await loadCategorySectionTypes(currentCategoryForSectionTypes);
        select.value = '';
        document.getElementById('cstIsRequired').checked = false;
    } catch (error) {
        console.error('Error adding category section type:', error);
        toast('Ошибка: ' + error.message, 'error');
    }
}

async function removeCategorySectionType(id) {
    if (!await showConfirm('Удалить привязку?', 'Удалить')) return;
    try {
        await api.removeCategorySectionType(id);
        await loadCategorySectionTypes(currentCategoryForSectionTypes);
    } catch (error) {
        console.error('Error removing category section type:', error);
        toast('Ошибка: ' + error.message, 'error');
    }
}

function populateCstSectionTypeSelect() {
    const select = document.getElementById('cstSectionTypeSelect');
    if (!select) return;
    const sorted = [...allSectionTypes].sort((a, b) =>
        a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
    select.innerHTML = '<option value="">-- Выберите тип секции --</option>' +
        sorted.map(st => `<option value="${st.id}">${st.name}</option>`).join('');
}
