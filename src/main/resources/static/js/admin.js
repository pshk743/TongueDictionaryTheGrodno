// Admin Panel Logic
let currentArticle = null;
let categories = [];
let tags = [];
let sectionTypes = [];
let adminLanguage = 'ru';

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    setupEventListeners();
    loadAdminLanguage();
    loadArticles();
    loadCategories();
    loadTags();
    loadSectionTypes();
});

function setupEventListeners() {
    // Language selector
    document.getElementById('adminLanguage').addEventListener('change', (e) => {
        adminLanguage = e.target.value;
        localStorage.setItem('adminLanguage', adminLanguage);
        updateAdminTranslations();
        updateAllPlaceholders();
    });

    // Navigation
    document.querySelectorAll('.nav-item').forEach(item => {
        item.addEventListener('click', (e) => {
            e.preventDefault();
            const section = item.dataset.section;
            switchSection(section);
        });
    });

    // Article buttons
    document.getElementById('createArticleBtn').addEventListener('click', openArticleModal);
    document.getElementById('saveArticleBtn').addEventListener('click', saveArticle);
    document.getElementById('cancelBtn').addEventListener('click', closeArticleModal);
    document.querySelector('.modal-close').addEventListener('click', closeArticleModal);

    // Section buttons
    document.getElementById('addSectionBtn').addEventListener('click', addSection);
    document.getElementById('addContactBtn').addEventListener('click', addContact);
    document.getElementById('addMediaBtn').addEventListener('click', addMedia);

    // Category buttons
    document.getElementById('createCategoryBtn').addEventListener('click', openCategoryModal);

    // Tag buttons
    document.getElementById('createTagBtn').addEventListener('click', openTagModal);

    // Logout
    document.getElementById('logoutBtn').addEventListener('click', () => {
        window.location.href = '/';
    });
}

function loadAdminLanguage() {
    adminLanguage = localStorage.getItem('adminLanguage') || 'ru';
    document.getElementById('adminLanguage').value = adminLanguage;
    updateAdminTranslations();
}

function updateAdminTranslations() {
    const trans = TRANSLATIONS[adminLanguage];
    
    document.getElementById('adminTitle').textContent = trans.adminPanel;
    document.getElementById('articlesTitle').textContent = trans.articles;
    document.getElementById('categoriesTitle').textContent = trans.categories;
    document.getElementById('tagsTitle').textContent = trans.tags;
    document.getElementById('sectionTypesTitle').textContent = trans.sections;
    
    document.getElementById('createArticleBtn').textContent = '+ ' + trans.newArticle;
    document.getElementById('createCategoryBtn').textContent = '+ ' + trans.create + ' ' + trans.categories;
    document.getElementById('createTagBtn').textContent = '+ ' + trans.create + ' ' + trans.tags;
    
    document.getElementById('logoutBtn').textContent = trans.logout;
    document.getElementById('cancelBtn').textContent = trans.cancel;
    document.getElementById('saveArticleBtn').textContent = trans.save;
    
    document.getElementById('langLabel').textContent = trans.language;
    document.getElementById('statusLabel').textContent = trans.status;
    document.getElementById('titleLabel').textContent = trans.title;
    document.getElementById('slugLabel').textContent = trans.slug;
    document.getElementById('categoriesLabel').textContent = trans.categories;
    document.getElementById('tagsLabel').textContent = trans.tags;
    document.getElementById('sectionsLabel').textContent = trans.sections;
    document.getElementById('contactsLabel').textContent = trans.contacts;
    document.getElementById('mediaLabel').textContent = trans.media;
    
    document.getElementById('addSectionBtn').textContent = trans.addSection;
    document.getElementById('addContactBtn').textContent = trans.addContact;
    document.getElementById('addMediaBtn').textContent = trans.addMedia;
    
    // Update status options
    const statusSelect = document.getElementById('articleStatus');
    if (statusSelect.options.length > 0) {
        statusSelect.options[0].textContent = trans.draft;
        statusSelect.options[1].textContent = trans.published;
        statusSelect.options[2].textContent = trans.archived;
    }
    
    // Update language options
    const langSelect = document.getElementById('articleLanguage');
    if (langSelect.options.length > 0) {
        langSelect.options[0].textContent = 'Русский';
        langSelect.options[1].textContent = 'Беларуская';
        langSelect.options[2].textContent = 'English';
        langSelect.options[3].textContent = '中文';
    }
}

function updateAllPlaceholders() {
    const trans = TRANSLATIONS[adminLanguage];
    
    // Update article tags input
    const tagsInput = document.getElementById('articleTags');
    if (tagsInput) {
        tagsInput.placeholder = trans.enterTagsComma;
    }
    
    // Update all section items
    document.querySelectorAll('.section-item').forEach(el => {
        const titleInput = el.querySelector('input[type="text"]');
        const textarea = el.querySelector('textarea');
        const btn = el.querySelector('button');
        
        if (titleInput) titleInput.placeholder = trans.sectionTitle;
        if (textarea) textarea.placeholder = trans.sectionContent;
        if (btn) btn.textContent = trans.removeSection;
    });
    
    // Update all contact items
    document.querySelectorAll('.contact-item').forEach(el => {
        const inputs = el.querySelectorAll('input');
        const btn = el.querySelector('button');
        
        if (inputs[0]) inputs[0].placeholder = trans.contactType;
        if (inputs[1]) inputs[1].placeholder = trans.contactValue;
        if (btn) btn.textContent = trans.removeSection;
    });
    
    // Update all media items
    document.querySelectorAll('.media-item').forEach(el => {
        const inputs = el.querySelectorAll('input');
        const btn = el.querySelector('button');
        
        if (inputs[0]) inputs[0].placeholder = trans.mediaDescription;
        if (inputs[1]) inputs[1].placeholder = 'URL';
        if (btn) btn.textContent = trans.removeSection;
    });
}

function switchSection(section) {
    // Hide all sections
    document.querySelectorAll('.admin-section').forEach(s => s.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(item => item.classList.remove('active'));

    // Show selected section
    document.getElementById(section + 'Section').classList.add('active');
    document.querySelector(`[data-section="${section}"]`).classList.add('active');

    // Load section data
    if (section === 'articles') {
        loadArticles();
    } else if (section === 'categories') {
        loadCategories();
    } else if (section === 'tags') {
        loadTags();
    } else if (section === 'section-types') {
        loadSectionTypes();
    }
}

// Articles
async function loadArticles() {
    try {
        const response = await fetch('/api/admin/articles?page=0&size=20');
        const data = await response.json();
        console.log('Admin articles loaded:', data);
        renderArticlesTable(data.content);
    } catch (error) {
        console.error('Error loading articles:', error);
    }
}

function renderArticlesTable(articles) {
    const container = document.getElementById('articlesList');
    const trans = TRANSLATIONS[adminLanguage];
    
    if (articles.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noArticles}</p>`;
        return;
    }

    let html = `
        <table>
            <thead>
                <tr>
                    <th>${trans.title}</th>
                    <th>${trans.language}</th>
                    <th>${trans.status}</th>
                    <th>${trans.createdDate}</th>
                    <th>${trans.actions}</th>
                </tr>
            </thead>
            <tbody>
    `;

    articles.forEach(article => {
        const langMap = { 1: 'РУ', 2: 'БЕ', 3: 'EN', 4: 'ZH' };
        const statusMap = { 
            'draft': trans.draft, 
            'published': trans.published, 
            'archived': trans.archived 
        };
        
        html += `
            <tr>
                <td>${article.title}</td>
                <td>${langMap[article.languageId]}</td>
                <td>${statusMap[article.status]}</td>
                <td>${new Date(article.createdAt).toLocaleDateString()}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-primary btn-small" onclick="editArticle(${article.id})">${trans.edit}</button>
                        <button class="btn btn-danger btn-small" onclick="deleteArticle(${article.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
    });

    html += `
            </tbody>
        </table>
    `;

    container.innerHTML = html;
}

function openArticleModal() {
    const trans = TRANSLATIONS[adminLanguage];
    currentArticle = null;
    document.getElementById('modalTitle').textContent = trans.newArticle;
    document.getElementById('articleForm').reset();
    document.getElementById('sectionsContainer').innerHTML = '';
    document.getElementById('contactsContainer').innerHTML = '';
    document.getElementById('mediaContainer').innerHTML = '';
    
    // Force Russian language for new articles (translations will be created automatically)
    document.getElementById('articleLanguage').value = 1;
    document.getElementById('articleLanguage').disabled = true;
    
    document.getElementById('articleModal').classList.add('active');
    
    // Add one empty section, contact, and media by default
    addSection();
    addContact();
    addMedia();
    
    updateAllPlaceholders();
}

function closeArticleModal() {
    document.getElementById('articleModal').classList.remove('active');
}

async function editArticle(id) {
    try {
        const trans = TRANSLATIONS[adminLanguage];
        const response = await fetch(`/api/admin/articles/${id}`);
        currentArticle = await response.json();
        
        console.log('Loaded article:', currentArticle);
        
        document.getElementById('modalTitle').textContent = trans.editArticle;
        document.getElementById('articleLanguage').value = currentArticle.languageId;
        document.getElementById('articleLanguage').disabled = true; // Disable language change
        document.getElementById('articleTitle').value = currentArticle.title || '';
        document.getElementById('articleSlug').value = currentArticle.slug || '';
        document.getElementById('articleStatus').value = currentArticle.status || 'draft';

        // Set categories
        document.querySelectorAll('#categoriesCheckbox input').forEach(checkbox => {
            checkbox.checked = currentArticle.categories && currentArticle.categories.some(c => c.id == checkbox.value);
        });

        // Set tags
        document.getElementById('articleTags').value = currentArticle.tags && currentArticle.tags.length > 0 
            ? currentArticle.tags.map(t => t.name).join(', ') 
            : '';

        // Render sections
        document.getElementById('sectionsContainer').innerHTML = '';
        if (currentArticle.sections && currentArticle.sections.length > 0) {
            currentArticle.sections.forEach(section => {
                console.log('Adding section:', section);
                addSection(section);
            });
        } else {
            addSection();
        }

        // Render contacts
        document.getElementById('contactsContainer').innerHTML = '';
        if (currentArticle.contacts && currentArticle.contacts.length > 0) {
            currentArticle.contacts.forEach(contact => {
                console.log('Adding contact:', contact);
                addContact(contact);
            });
        } else {
            addContact();
        }

        // Render media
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
        alert(trans.errorSaving + ': ' + error.message);
    }
}

async function saveArticle() {
    const trans = TRANSLATIONS[adminLanguage];
    
    // Validate required fields
    const title = document.getElementById('articleTitle').value.trim();
    const slug = document.getElementById('articleSlug').value.trim();
    
    if (!title || !slug) {
        alert(trans.errorSaving + ': ' + trans.title + ' и ' + trans.slug + ' обязательны');
        return;
    }

    const articleData = {
        languageId: parseInt(document.getElementById('articleLanguage').value),
        title: title,
        slug: slug,
        status: document.getElementById('articleStatus').value,
        categories: Array.from(document.querySelectorAll('#categoriesCheckbox input:checked'))
            .map(cb => ({ id: parseInt(cb.value) })),
        tags: document.getElementById('articleTags').value.split(',')
            .map(t => ({ name: t.trim() }))
            .filter(t => t.name),
        sections: Array.from(document.querySelectorAll('.section-item')).map((el, idx) => {
            const titleInput = el.querySelector('input[type="text"]');
            const textarea = el.querySelector('textarea');
            const select = el.querySelector('select');
            return {
                sectionTypeId: parseInt(select.value),
                title: titleInput ? titleInput.value : '',
                content: textarea ? textarea.value : '',
                orderNum: idx
            };
        }).filter(s => s.sectionTypeId > 0),
        contacts: Array.from(document.querySelectorAll('.contact-item')).map((el, idx) => {
            const inputs = el.querySelectorAll('input');
            return {
                type: inputs[0] ? inputs[0].value : '',
                value: inputs[1] ? inputs[1].value : '',
                orderNum: idx
            };
        }).filter(c => c.type && c.value),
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
        const url = currentArticle ? `/api/admin/articles/${currentArticle.id}` : '/api/admin/articles';
        const method = currentArticle ? 'PUT' : 'POST';

        const response = await fetch(url, {
            method: method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(articleData)
        });

        if (response.ok) {
            closeArticleModal();
            loadArticles();
            alert(trans.successSaved);
        } else {
            const errorData = await response.json().catch(() => ({}));
            console.error('Server error:', errorData);
            alert(trans.errorSaving + ': ' + (errorData.message || response.statusText));
        }
    } catch (error) {
        console.error('Error saving article:', error);
        alert(trans.errorSaving + ': ' + error.message);
    }
}

async function deleteArticle(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!confirm(trans.confirmDelete)) return;

    try {
        const response = await fetch(`/api/admin/articles/${id}`, { method: 'DELETE' });
        if (response.ok) {
            loadArticles();
            alert(trans.deleted);
        }
    } catch (error) {
        console.error('Error deleting article:', error);
    }
}

function addSection(section = null) {
    const trans = TRANSLATIONS[adminLanguage];
    const container = document.getElementById('sectionsContainer');
    const div = document.createElement('div');
    div.className = 'section-item';

    const sectionTypeOptions = sectionTypes.map(st => 
        `<option value="${st.id}" ${section && section.sectionTypeId === st.id ? 'selected' : ''}>${st.name}</option>`
    ).join('');

    div.innerHTML = `
        <div class="section-item-header">
            <select>${sectionTypeOptions}</select>
            <button type="button" onclick="this.parentElement.parentElement.remove()">${trans.removeSection}</button>
        </div>
        <input type="text" placeholder="${trans.sectionTitle}" value="${section && section.title ? section.title : ''}">
        <textarea placeholder="${trans.sectionContent}">${section && section.content ? section.content : ''}</textarea>
    `;

    container.appendChild(div);
}

function addContact(contact = null) {
    const trans = TRANSLATIONS[adminLanguage];
    const container = document.getElementById('contactsContainer');
    const div = document.createElement('div');
    div.className = 'contact-item';

    // Handle both null and object with undefined properties
    const contactType = (contact && contact.type) ? contact.type : '';
    const contactValue = (contact && contact.value) ? contact.value : '';

    div.innerHTML = `
        <input type="text" placeholder="${trans.contactType}" value="${contactType}">
        <input type="text" placeholder="${trans.contactValue}" value="${contactValue}">
        <button type="button" onclick="this.parentElement.remove()">${trans.removeSection}</button>
    `;

    container.appendChild(div);
}

function addMedia(media = null) {
    const trans = TRANSLATIONS[adminLanguage];
    const container = document.getElementById('mediaContainer');
    const div = document.createElement('div');
    div.className = 'media-item';

    // Handle both null and object with undefined properties
    const mediaType = (media && media.mediaType) ? media.mediaType : 'youtube';
    const mediaDescription = (media && media.description) ? media.description : '';
    const mediaUrl = (media && media.url) ? media.url : '';

    const mediaTypeOptions = `
        <option value="youtube" ${mediaType === 'youtube' ? 'selected' : ''}>${trans.youtube}</option>
        <option value="link" ${mediaType === 'link' ? 'selected' : ''}>${trans.link}</option>
        <option value="image" ${mediaType === 'image' ? 'selected' : ''}>${trans.image}</option>
        <option value="video" ${mediaType === 'video' ? 'selected' : ''}>${trans.video}</option>
    `;

    div.innerHTML = `
        <select>${mediaTypeOptions}</select>
        <input type="text" placeholder="${trans.mediaDescription}" value="${mediaDescription}">
        <input type="text" placeholder="URL" value="${mediaUrl}">
        <button type="button" onclick="this.parentElement.remove()">${trans.removeSection}</button>
    `;

    container.appendChild(div);
}

// Categories
async function loadCategories() {
    try {
        const response = await fetch('/api/categories?languageId=1');
        categories = await response.json();
        renderCategoriesCheckbox();
    } catch (error) {
        console.error('Error loading categories:', error);
    }
}

function renderCategoriesCheckbox() {
    const container = document.getElementById('categoriesCheckbox');
    container.innerHTML = '';

    const renderCategory = (cat, level = 0) => {
        const label = document.createElement('label');
        label.className = 'checkbox-item';
        label.style.paddingLeft = (level * 20) + 'px';
        label.innerHTML = `
            <input type="checkbox" value="${cat.id}">
            <span>${cat.name}</span>
        `;
        container.appendChild(label);

        if (cat.children && cat.children.length > 0) {
            cat.children.forEach(child => renderCategory(child, level + 1));
        }
    };

    categories.forEach(cat => renderCategory(cat));
}

// Tags
async function loadTags() {
    try {
        const response = await fetch('/api/tags');
        tags = await response.json();
    } catch (error) {
        console.error('Error loading tags:', error);
    }
}

// Section Types
async function loadSectionTypes() {
    try {
        const response = await fetch('/api/section-types/all');
        sectionTypes = await response.json();
    } catch (error) {
        console.error('Error loading section types:', error);
    }
}


// ============ CATEGORIES MANAGEMENT ============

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
                    <th>${trans.title}</th>
                    <th>${trans.description}</th>
                    <th>${trans.actions}</th>
                </tr>
            </thead>
            <tbody>
    `;

    const renderCategory = (cat, level = 0) => {
        const indent = '&nbsp;&nbsp;&nbsp;&nbsp;'.repeat(level);
        html += `
            <tr>
                <td>${indent}${cat.name}</td>
                <td>${cat.description || ''}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-primary btn-small" onclick="editCategory(${cat.id})">${trans.edit}</button>
                        <button class="btn btn-danger btn-small" onclick="deleteCategory(${cat.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
        if (cat.children && cat.children.length > 0) {
            cat.children.forEach(child => renderCategory(child, level + 1));
        }
    };

    categories.forEach(cat => renderCategory(cat));

    html += `
            </tbody>
        </table>
    `;

    container.innerHTML = html;
}

function openCategoryModal() {
    const trans = TRANSLATIONS[adminLanguage];
    const categoryName = prompt(trans.title + ':');
    if (!categoryName) return;

    const categoryCode = prompt(trans.slug + ':');
    if (!categoryCode) return;

    const categoryDesc = prompt(trans.description + ':');

    const categoryData = {
        name: categoryName,
        code: categoryCode,
        description: categoryDesc || '',
        languageId: 1
    };

    saveCategoryData(categoryData);
}

async function saveCategoryData(categoryData) {
    const trans = TRANSLATIONS[adminLanguage];
    try {
        const response = await fetch('/api/categories', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(categoryData)
        });

        if (response.ok) {
            loadCategories();
            alert(trans.successSaved);
        } else {
            alert(trans.errorSaving);
        }
    } catch (error) {
        console.error('Error saving category:', error);
        alert(trans.errorSaving);
    }
}

function editCategory(id) {
    const trans = TRANSLATIONS[adminLanguage];
    alert(trans.edit + ' ' + trans.categories + ' - ' + trans.noResults);
}

async function deleteCategory(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!confirm(trans.confirmDelete)) return;

    try {
        const response = await fetch(`/api/categories/${id}`, { method: 'DELETE' });
        if (response.ok) {
            loadCategories();
            alert(trans.deleted);
        }
    } catch (error) {
        console.error('Error deleting category:', error);
    }
}

// ============ TAGS MANAGEMENT ============

function renderTagsList() {
    const container = document.getElementById('tagsList');
    const trans = TRANSLATIONS[adminLanguage];
    
    if (!tags || tags.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noResults}</p>`;
        return;
    }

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

    tags.forEach(tag => {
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

    html += `
            </tbody>
        </table>
    `;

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
        const response = await fetch('/api/tags', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(tagData)
        });

        if (response.ok) {
            loadTags();
            alert(trans.successSaved);
        } else {
            alert(trans.errorSaving);
        }
    } catch (error) {
        console.error('Error saving tag:', error);
        alert(trans.errorSaving);
    }
}

async function deleteTag(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!confirm(trans.confirmDelete)) return;

    try {
        const response = await fetch(`/api/tags/${id}`, { method: 'DELETE' });
        if (response.ok) {
            loadTags();
            alert(trans.deleted);
        }
    } catch (error) {
        console.error('Error deleting tag:', error);
    }
}

// ============ SECTION TYPES MANAGEMENT ============

function renderSectionTypesList() {
    const container = document.getElementById('sectionTypesList');
    const trans = TRANSLATIONS[adminLanguage];
    
    if (!sectionTypes || sectionTypes.length === 0) {
        container.innerHTML = `<p class="loading">${trans.noResults}</p>`;
        return;
    }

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

    sectionTypes.forEach(sectionType => {
        html += `
            <tr>
                <td>${sectionType.name}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-danger btn-small" onclick="deleteSectionType(${sectionType.id})">${trans.delete}</button>
                    </div>
                </td>
            </tr>
        `;
    });

    html += `
            </tbody>
        </table>
    `;

    container.innerHTML = html;
}

async function deleteSectionType(id) {
    const trans = TRANSLATIONS[adminLanguage];
    if (!confirm(trans.confirmDelete)) return;

    try {
        const response = await fetch(`/api/section-types/${id}`, { method: 'DELETE' });
        if (response.ok) {
            loadSectionTypes();
            alert(trans.deleted);
        }
    } catch (error) {
        console.error('Error deleting section type:', error);
    }
}

// ============ UPDATE SECTION RENDERING ============

// Override switchSection to render lists when switching sections
const originalSwitchSection = switchSection;
function switchSection(section) {
    originalSwitchSection(section);
    
    if (section === 'categories') {
        renderCategoriesList();
    } else if (section === 'tags') {
        renderTagsList();
    } else if (section === 'section-types') {
        renderSectionTypesList();
    }
}
