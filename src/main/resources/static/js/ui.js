
class UIService {
    constructor() {
        this.currentPage = 0;
        this.totalPages = 0;
        this.currentCategory = null;
        this.searchQuery = null;
        this.currentTag = null;
    }

    showLanguageModal() {
        const modal = document.getElementById('languageModal');
        modal.style.display = 'flex';
    }

    hideLanguageModal() {
        const modal = document.getElementById('languageModal');
        modal.style.display = 'none';
    }

    showMainApp() {
        document.getElementById('mainApp').style.display = 'block';
    }

    showArticlesList() {
        document.getElementById('articlesList').style.display = 'block';
        document.getElementById('articleDetail').style.display = 'none';
    }

    showArticleDetail() {
        document.getElementById('articlesList').style.display = 'none';
        document.getElementById('articleDetail').style.display = 'block';
    }

    renderCategories(categories) {
        const container = document.getElementById('categoriesContainer');
        container.innerHTML = '';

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
            this.currentTag = null;
            document.getElementById('searchInput').value = '';
            loadArticles();
        });
        container.appendChild(allBtn);

        const sorted = [...categories].sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
        sorted.forEach(category => {
            const categoryEl = this.createCategoryElement(category);
            container.appendChild(categoryEl);
        });
    }

    createCategoryElement(category) {
        const div = document.createElement('div');
        div.className = 'category-item';
        div.dataset.categoryId = category.id;

        const hasChildren = category.children && category.children.length > 0;

        if (hasChildren) {
            
            div.innerHTML = `
                <div class="category-parent-row">
                    <span class="category-parent-name">${category.name}</span>
                    <span class="category-arrow">▶</span>
                </div>
            `;

            const childrenDiv = document.createElement('div');
            childrenDiv.className = 'category-children';
            childrenDiv.style.display = 'none'; 

            const sortedChildren = [...category.children].sort((a, b) =>
                a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
            sortedChildren.forEach(child => {
                const childEl = this.createCategoryElement(child);
                childrenDiv.appendChild(childEl);
            });
            div.appendChild(childrenDiv);

            const row = div.querySelector('.category-parent-row');
            row.addEventListener('click', (e) => {
                e.stopPropagation();
                const isOpen = childrenDiv.style.display !== 'none';
                childrenDiv.style.display = isOpen ? 'none' : 'block';
                div.querySelector('.category-arrow').textContent = isOpen ? '▶' : '▼';
                
                if (isOpen) {
                    div.classList.remove('active');
                }
            });

        } else {
            
            div.textContent = category.name;

            div.addEventListener('click', () => {
                document.querySelectorAll('.category-item').forEach(el => el.classList.remove('active'));
                div.classList.add('active');
                this.currentCategory = category.id;
                this.currentPage = 0;
                this.searchQuery = null;
                this.currentTag = null;
                document.getElementById('searchInput').value = '';
                loadArticles();
            });
        }

        return div;
    }

    renderArticles(articles, totalPages) {
        const container = document.getElementById('articlesList');
        container.innerHTML = '';
        this.totalPages = totalPages;

        if (this.currentTag) {
            const banner = document.createElement('div');
            banner.className = 'tag-filter-banner';
            banner.innerHTML = `
                <span>Статьи по тегу: <strong>${this.currentTag}</strong></span>
                <button onclick="filterByTag(null)" title="Сбросить фильтр">✕</button>
            `;
            container.appendChild(banner);
        }

        if (articles.length === 0) {
            container.innerHTML += `<p class="loading">${t('noResults')}</p>`;
            return;
        }

        articles.forEach(article => {
            const articleEl = this.createArticleCard(article);
            container.appendChild(articleEl);
        });

        if (totalPages > 1) {
            const paginationEl = this.createPagination(totalPages);
            container.appendChild(paginationEl);
        }
    }

    createArticleCard(article) {
        const div = document.createElement('div');
        div.className = 'article-card';

        const tagsHtml = article.tags && article.tags.length > 0
            ? `<div class="article-tags">${
                [...article.tags].sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
                    .map(tag => `<span class="tag tag-clickable" data-tag="${tag.name}">${tag.name}</span>`).join('')
              }</div>`
            : '';

        let preview = '';
        if (article.sections && article.sections.length > 0) {
            const sorted = article.sections
                .slice()
                .sort((a, b) => (a.orderNum || 0) - (b.orderNum || 0));
            
            const firstSection = sorted.find(s => s.title !== '__heading__' && s.content && s.content.trim());
            if (firstSection) {
                try {
                    const fields = JSON.parse(firstSection.content);
                    if (Array.isArray(fields) && fields.length > 0) {
                        preview = `<p class="article-preview">${fields.slice(0, 2).map(f => `${f.key}: ${f.value}`).join(' · ')}</p>`;
                    }
                } catch (e) {
                    const text = firstSection.content.replace(/<[^>]*>/g, '').trim();
                    if (text) {
                        preview = `<p class="article-preview">${text.substring(0, 150)}${text.length > 150 ? '...' : ''}</p>`;
                    }
                }
            }
        }

        const categoriesHtml = article.categories && article.categories.length > 0
            ? `<div class="article-categories">${
                [...article.categories].sort((a, b) => a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }))
                    .map(c => `<span class="category-badge">${c.name}</span>`).join('')
              }</div>`
            : '';

        div.innerHTML = `
            <h3>${article.title}</h3>
            ${preview}
            ${categoriesHtml}
            ${tagsHtml}
        `;

        div.addEventListener('click', (e) => {
            if (e.target.classList.contains('tag-clickable')) return; 
            loadArticleDetail(article.slug);
        });

        div.querySelectorAll('.tag-clickable').forEach(tagEl => {
            tagEl.addEventListener('click', (e) => {
                e.stopPropagation();
                filterByTag(tagEl.dataset.tag);
            });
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

    renderArticleDetail(article, onBack) {
        const container = document.getElementById('articleDetail');
        container.innerHTML = '';

        const backBtn = document.createElement('button');
        backBtn.className = 'lang-toggle';
        backBtn.textContent = t('backToList');
        backBtn.style.marginBottom = '20px';
        backBtn.addEventListener('click', () => {
            if (typeof onBack === 'function') {
                onBack();
            } else {
                this.showArticlesList();
            }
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

        if (article.sections && article.sections.length > 0) {
            const sectionsDiv = document.createElement('div');
            sectionsDiv.className = 'article-sections';

            article.sections.sort((a, b) => a.orderNum - b.orderNum).forEach(section => {
                
                if (section.title === '__heading__') {
                    const headingEl = document.createElement('div');
                    headingEl.className = 'section-group-heading';
                    headingEl.innerHTML = `<h2>${section.content || ''}</h2>`;
                    sectionsDiv.appendChild(headingEl);
                    return;
                }

                const sectionEl = document.createElement('div');
                sectionEl.className = 'section';

                const sectionTitle = section.sectionTypeName || '';

                let contentHtml = '';
                if (section.content) {
                    try {
                        const fields = JSON.parse(section.content);
                        if (Array.isArray(fields) && fields.length > 0) {
                            contentHtml = `
                                <table class="section-fields-table">
                                    <tbody>
                                        ${fields.map(f => `
                                            <tr>
                                                <td class="field-key">${f.key}</td>
                                                <td class="field-value">${f.value}</td>
                                            </tr>
                                        `).join('')}
                                    </tbody>
                                </table>
                            `;
                        }
                    } catch (e) {
                        contentHtml = `<div class="section-rich-content">${section.content}</div>`;
                    }
                }

                sectionEl.innerHTML = `
                    ${sectionTitle ? `<h2 class="section-type-title">${sectionTitle}</h2>` : ''}
                    ${contentHtml}
                `;
                sectionsDiv.appendChild(sectionEl);
            });

            container.appendChild(sectionsDiv);
        }

        if (article.contacts && article.contacts.length > 0) {
            const contactsDiv = document.createElement('div');
            contactsDiv.className = 'contacts-section';
            contactsDiv.innerHTML = `<h3>${t('contacts')}</h3>`;

            const contactsList = document.createElement('div');
            article.contacts.sort((a, b) => (a.orderNum || 0) - (b.orderNum || 0)).forEach(contact => {
                const contactEl = document.createElement('div');
                contactEl.className = 'contact-item';

                const ICONS = {
                    website:   '🌐', phone: '📞', email: '✉️',
                    address:   '📍', vk: '💬',   telegram: '✈️',
                    instagram: '📸', youtube: '▶️', other: '🔗'
                };
                const icon = ICONS[contact.type] || '🔗';

                let value = contact.value;
                if (contact.type === 'website' || contact.type === 'vk' ||
                    contact.type === 'telegram' || contact.type === 'instagram' ||
                    contact.type === 'youtube' || contact.type === 'other') {
                    value = `<a href="${contact.value}" target="_blank" rel="noopener">${contact.value}</a>`;
                } else if (contact.type === 'phone') {
                    value = `<a href="tel:${contact.value}">${contact.value}</a>`;
                } else if (contact.type === 'email') {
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

        if (article.tags && article.tags.length > 0) {
            const tagsDiv = document.createElement('div');
            tagsDiv.style.marginTop = '30px';
            const sortedTags = [...article.tags].sort((a, b) =>
                a.name.localeCompare(b.name, undefined, { sensitivity: 'base' }));
            tagsDiv.innerHTML = `
                <h3 style="color: var(--primary-color); margin-bottom: 15px;">${t('tags')}</h3>
                <div class="article-tags">
                    ${sortedTags.map(tag => `<span class="tag tag-clickable" data-tag="${tag.name}">${tag.name}</span>`).join('')}
                </div>
            `;
            
            tagsDiv.querySelectorAll('.tag-clickable').forEach(tagEl => {
                tagEl.addEventListener('click', () => filterByTag(tagEl.dataset.tag));
            });
            container.appendChild(tagsDiv);
        }
    }

    sanitizeHtml(html) {
        if (!html) return '';
        const div = document.createElement('div');
        div.textContent = html;
        let escaped = div.innerHTML;
        
        escaped = escaped
            .replace(/&lt;(\/?(p|br|b|i|u|strong|em|ul|ol|li|h3|h4|a))(\s[^&gt;]*)?\s*&gt;/gi, (match, tag) => {
                
                if (tag.toLowerCase().startsWith('a')) {
                    const hrefMatch = match.match(/href=&quot;([^&]*)&quot;/i) ||
                                      match.match(/href="([^"]*)"/i);
                    const href = hrefMatch ? hrefMatch[1] : '#';
                    return `<a href="${href}" target="_blank" rel="noopener">`;
                }
                return `<${tag}>`;
            })
            .replace(/&lt;br\s*\/?&gt;/gi, '<br>');
        return escaped;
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
