// UI Service
class UIService {
    constructor() {
        this.currentPage = 0;
        this.totalPages = 0;
        this.currentCategory = null;
        this.searchQuery = null;
    }

    // Show language modal
    showLanguageModal() {
        const modal = document.getElementById('languageModal');
        modal.style.display = 'flex';
    }

    // Hide language modal
    hideLanguageModal() {
        const modal = document.getElementById('languageModal');
        modal.style.display = 'none';
    }

    // Show main app
    showMainApp() {
        document.getElementById('mainApp').style.display = 'block';
    }

    // Show articles list
    showArticlesList() {
        document.getElementById('articlesList').style.display = 'block';
        document.getElementById('articleDetail').style.display = 'none';
    }

    // Show article detail
    showArticleDetail() {
        document.getElementById('articlesList').style.display = 'none';
        document.getElementById('articleDetail').style.display = 'block';
    }

    // Render categories
    renderCategories(categories) {
        const container = document.getElementById('categoriesContainer');
        container.innerHTML = '';

        // Add "All articles" button
        const allBtn = document.createElement('div');
        allBtn.className = 'category-item active';
        allBtn.textContent = 'Все';
        allBtn.dataset.categoryId = 'all';
        allBtn.addEventListener('click', () => {
            document.querySelectorAll('.category-item').forEach(el => el.classList.remove('active'));
            allBtn.classList.add('active');
            this.currentCategory = null;
            this.currentPage = 0;
            this.searchQuery = null;
            document.getElementById('searchInput').value = '';
            loadArticles();
        });
        container.appendChild(allBtn);

        categories.forEach(category => {
            const categoryEl = this.createCategoryElement(category);
            container.appendChild(categoryEl);
        });
    }

    createCategoryElement(category) {
        const div = document.createElement('div');
        div.className = 'category-item';
        div.textContent = category.name;
        div.dataset.categoryId = category.id;

        div.addEventListener('click', () => {
            document.querySelectorAll('.category-item').forEach(el => el.classList.remove('active'));
            div.classList.add('active');
            this.currentCategory = category.id;
            this.currentPage = 0;
            this.searchQuery = null;
            document.getElementById('searchInput').value = '';
            loadArticles();
        });

        if (category.children && category.children.length > 0) {
            const childrenDiv = document.createElement('div');
            childrenDiv.className = 'category-children';
            category.children.forEach(child => {
                const childEl = this.createCategoryElement(child);
                childrenDiv.appendChild(childEl);
            });
            div.appendChild(childrenDiv);
        }

        return div;
    }

    // Render articles list
    renderArticles(articles, totalPages) {
        const container = document.getElementById('articlesList');
        container.innerHTML = '';
        this.totalPages = totalPages;

        if (articles.length === 0) {
            container.innerHTML = `<p class="loading">${t('noResults')}</p>`;
            return;
        }

        articles.forEach(article => {
            const articleEl = this.createArticleCard(article);
            container.appendChild(articleEl);
        });

        // Add pagination
        if (totalPages > 1) {
            const paginationEl = this.createPagination(totalPages);
            container.appendChild(paginationEl);
        }
    }

    createArticleCard(article) {
        const div = document.createElement('div');
        div.className = 'article-card';

        const tagsHtml = article.tags && article.tags.length > 0
            ? `<div class="article-tags">${article.tags.map(tag => `<span class="tag">${tag.name}</span>`).join('')}</div>`
            : '';

        div.innerHTML = `
            <h3>${article.title}</h3>
            <p>${article.slug}</p>
            ${tagsHtml}
        `;

        div.addEventListener('click', () => {
            loadArticleDetail(article.slug);
        });

        return div;
    }

    createPagination(totalPages) {
        const div = document.createElement('div');
        div.className = 'pagination';

        for (let i = 0; i < totalPages; i++) {
            const btn = document.createElement('button');
            btn.textContent = i + 1;
            if (i === this.currentPage) {
                btn.classList.add('active');
            }
            btn.addEventListener('click', () => {
                this.currentPage = i;
                loadArticles();
            });
            div.appendChild(btn);
        }

        return div;
    }

    // Render article detail
    renderArticleDetail(article) {
        const container = document.getElementById('articleDetail');
        container.innerHTML = '';

        const backBtn = document.createElement('button');
        backBtn.className = 'lang-toggle';
        backBtn.textContent = t('backToList');
        backBtn.style.marginBottom = '20px';
        backBtn.addEventListener('click', () => {
            this.showArticlesList();
        });
        container.appendChild(backBtn);

        const header = document.createElement('div');
        header.className = 'article-header';
        header.innerHTML = `
            <h1>${article.title}</h1>
            <div class="article-meta">
                <span>📅 ${new Date(article.createdAt).toLocaleDateString()}</span>
            </div>
        `;
        container.appendChild(header);

        // Sections
        if (article.sections && article.sections.length > 0) {
            const sectionsDiv = document.createElement('div');
            sectionsDiv.className = 'article-sections';

            article.sections.sort((a, b) => a.orderNum - b.orderNum).forEach(section => {
                const sectionEl = document.createElement('div');
                sectionEl.className = 'section';
                sectionEl.innerHTML = `
                    <h2>${section.title}</h2>
                    <div>${this.sanitizeHtml(section.content)}</div>
                `;
                sectionsDiv.appendChild(sectionEl);
            });

            container.appendChild(sectionsDiv);
        }

        // Contacts
        if (article.contacts && article.contacts.length > 0) {
            const contactsDiv = document.createElement('div');
            contactsDiv.className = 'contacts-section';
            contactsDiv.innerHTML = `<h3>${t('contacts')}</h3>`;

            const contactsList = document.createElement('div');
            article.contacts.sort((a, b) => (a.orderNum || 0) - (b.orderNum || 0)).forEach(contact => {
                const contactEl = document.createElement('div');
                contactEl.className = 'contact-item';

                let icon = '📍';
                let value = contact.value;

                if (contact.type === 'website') {
                    icon = '🌐';
                    value = `<a href="${contact.value}" target="_blank">${contact.value}</a>`;
                } else if (contact.type === 'phone') {
                    icon = '📞';
                    value = `<a href="tel:${contact.value}">${contact.value}</a>`;
                } else if (contact.type === 'email') {
                    icon = '✉️';
                    value = `<a href="mailto:${contact.value}">${contact.value}</a>`;
                }

                contactEl.innerHTML = `
                    <span class="contact-icon">${icon}</span>
                    <div class="contact-value">${value}</div>
                `;
                contactsList.appendChild(contactEl);
            });

            contactsDiv.appendChild(contactsList);
            container.appendChild(contactsDiv);
        }

        // Media
        if (article.media && article.media.length > 0) {
            const mediaDiv = document.createElement('div');
            mediaDiv.className = 'media-section';
            mediaDiv.innerHTML = `<h3>${t('media')}</h3>`;

            const mediaGrid = document.createElement('div');
            mediaGrid.className = 'media-grid';

            article.media.forEach(media => {
                const mediaEl = document.createElement('div');
                mediaEl.className = 'media-item';

                if (media.mediaType === 'youtube') {
                    const videoId = this.extractYoutubeId(media.url);
                    mediaEl.innerHTML = `
                        <iframe src="https://www.youtube.com/embed/${videoId}" allowfullscreen></iframe>
                        <div class="media-item-link">${media.description || 'YouTube Video'}</div>
                    `;
                } else if (media.mediaType === 'link') {
                    mediaEl.innerHTML = `
                        <div class="media-item-link">
                            <a href="${media.url}" target="_blank">${media.description || media.url}</a>
                        </div>
                    `;
                } else {
                    mediaEl.innerHTML = `
                        <div class="media-item-link">
                            <a href="${media.url}" target="_blank">${media.description || media.url}</a>
                        </div>
                    `;
                }

                mediaGrid.appendChild(mediaEl);
            });

            mediaDiv.appendChild(mediaGrid);
            container.appendChild(mediaDiv);
        }

        // Tags
        if (article.tags && article.tags.length > 0) {
            const tagsDiv = document.createElement('div');
            tagsDiv.style.marginTop = '30px';
            tagsDiv.innerHTML = `
                <h3 style="color: var(--primary-color); margin-bottom: 15px;">${t('tags')}</h3>
                <div class="article-tags">
                    ${article.tags.map(tag => `<span class="tag">${tag.name}</span>`).join('')}
                </div>
            `;
            container.appendChild(tagsDiv);
        }
    }

    sanitizeHtml(html) {
        const div = document.createElement('div');
        div.textContent = html;
        return div.innerHTML;
    }

    extractYoutubeId(url) {
        const match = url.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/)([^&\n?#]+)/);
        return match ? match[1] : '';
    }

    showLoading() {
        const container = document.getElementById('articlesList');
        container.innerHTML = `
            <div class="loading">
                <div class="spinner"></div>
                <p>${t('loading')}</p>
            </div>
        `;
    }

    updateLanguageToggle(lang) {
        const langMap = {
            'ru': 'РУ',
            'be': 'БЕ',
            'en': 'EN',
            'zh': 'ZH'
        };
        document.getElementById('langToggle').textContent = langMap[lang] || 'РУ';
    }
}

// Initialize UI service
const ui = new UIService();
