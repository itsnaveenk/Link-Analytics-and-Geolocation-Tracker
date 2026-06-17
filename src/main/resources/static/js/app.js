document.addEventListener('DOMContentLoaded', () => {

    // ==================== STATE ====================
    let currentLinkId = null;
    let previousView = 'manage-view';
    let currentVisitPage = 0;

    // ==================== DOM ELEMENTS ====================
    const allViews = document.querySelectorAll('.view');
    const allNavBtns = document.querySelectorAll('.nav-btn');

    // ==================== TOAST ====================
    function toast(message, type = 'info') {
        const container = document.getElementById('toast-container');
        const el = document.createElement('div');
        el.className = `toast ${type}`;
        el.textContent = message;
        container.appendChild(el);
        setTimeout(() => el.remove(), 3000);
    }

    // ==================== NAVIGATION ====================
    function showView(viewId) {
        allViews.forEach(v => v.classList.add('hidden'));
        document.getElementById(viewId).classList.remove('hidden');

        allNavBtns.forEach(b => b.classList.remove('active'));
        const activeBtn = document.querySelector(`[data-view="${viewId}"]`);
        if (activeBtn) activeBtn.classList.add('active');

        if (viewId === 'dashboard-view') loadDashboard();
        if (viewId === 'manage-view') loadAllLinks();
    }

    allNavBtns.forEach(btn => {
        btn.addEventListener('click', () => showView(btn.dataset.view));
    });

    // ==================== CREATE LINK ====================
    const createForm = document.getElementById('create-link-form');
    const resultContainer = document.getElementById('result-container');
    const shortUrlInput = document.getElementById('short-url');
    const createBtn = document.getElementById('create-btn');

    createForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const url = document.getElementById('original-url').value;
        if (!url) return;

        createBtn.querySelector('.btn-text').classList.add('hidden');
        createBtn.querySelector('.btn-loader').classList.remove('hidden');
        createBtn.disabled = true;

        try {
            const res = await fetch('/api/links', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ url })
            });
            const data = await res.json();
            shortUrlInput.value = data.trackingUrl;
            currentLinkId = data.id;
            document.getElementById('detail-code-badge').textContent = data.code;
            resultContainer.classList.remove('hidden');
            toast('Tracking link created!', 'success');
        } catch (err) {
            toast('Failed to create link.', 'error');
        } finally {
            createBtn.querySelector('.btn-text').classList.remove('hidden');
            createBtn.querySelector('.btn-loader').classList.add('hidden');
            createBtn.disabled = false;
        }
    });

    document.getElementById('copy-btn').addEventListener('click', () => {
        navigator.clipboard.writeText(shortUrlInput.value).then(() => {
            toast('Copied to clipboard!', 'success');
        });
    });

    document.getElementById('view-analytics-btn').addEventListener('click', () => {
        if (currentLinkId) {
            previousView = 'create-view';
            currentVisitPage = 0;
            loadAnalytics(currentLinkId, currentVisitPage);
            showView('analytics-view');
        }
    });

    document.getElementById('create-another-btn').addEventListener('click', () => {
        resultContainer.classList.add('hidden');
        document.getElementById('original-url').value = '';
        document.getElementById('original-url').focus();
    });

    // Shortcut buttons that navigate to create view
    document.getElementById('manage-create-btn').addEventListener('click', () => showView('create-view'));
    document.getElementById('empty-create-btn').addEventListener('click', () => showView('create-view'));

    // ==================== MANAGE LINKS (CRUD) ====================
    async function loadAllLinks() {
        const tbody = document.getElementById('manage-links-body');
        const emptyState = document.getElementById('manage-empty');
        const table = document.getElementById('manage-table');

        try {
            const res = await fetch('/api/links');
            const links = await res.json();

            if (links.length === 0) {
                table.classList.add('hidden');
                emptyState.classList.remove('hidden');
                return;
            }

            table.classList.remove('hidden');
            emptyState.classList.add('hidden');
            tbody.innerHTML = '';

            links.forEach(link => {
                const tr = document.createElement('tr');
                const trackingUrl = `${window.location.origin}/l/${link.code}`;
                const created = new Date(link.createdAt).toLocaleDateString();
                tr.innerHTML = `
                    <td class="code-cell">${link.code}</td>
                    <td class="url-cell" title="${link.originalUrl}">${link.originalUrl}</td>
                    <td class="url-cell"><a href="${trackingUrl}" target="_blank" style="color:var(--primary);text-decoration:none">${trackingUrl}</a></td>
                    <td>${created}</td>
                    <td>
                        <div class="actions-cell">
                            <button class="action-analytics" title="Analytics" data-id="${link.id}" data-code="${link.code}">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline></svg>
                            </button>
                            <button class="action-edit" title="Edit" data-id="${link.id}" data-code="${link.code}" data-url="${link.originalUrl}">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path><path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path></svg>
                            </button>
                            <button class="action-delete" title="Delete" data-id="${link.id}" data-code="${link.code}">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="3 6 5 6 21 6"></polyline><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path></svg>
                            </button>
                        </div>
                    </td>
                `;
                tbody.appendChild(tr);
            });

            // Attach event listeners
            tbody.querySelectorAll('.action-analytics').forEach(btn => {
                btn.addEventListener('click', () => {
                    currentLinkId = parseInt(btn.dataset.id);
                    document.getElementById('detail-code-badge').textContent = btn.dataset.code;
                    previousView = 'manage-view';
                    currentVisitPage = 0;
                    loadAnalytics(currentLinkId, currentVisitPage);
                    showView('analytics-view');
                });
            });

            tbody.querySelectorAll('.action-edit').forEach(btn => {
                btn.addEventListener('click', () => openEditModal(btn.dataset.id, btn.dataset.code, btn.dataset.url));
            });

            tbody.querySelectorAll('.action-delete').forEach(btn => {
                btn.addEventListener('click', () => openDeleteModal(btn.dataset.id, btn.dataset.code));
            });

        } catch (err) {
            toast('Failed to load links.', 'error');
        }
    }

    // ==================== EDIT MODAL ====================
    const editModal = document.getElementById('edit-modal');
    const editForm = document.getElementById('edit-form');

    function openEditModal(id, code, url) {
        document.getElementById('edit-link-id').value = id;
        document.getElementById('edit-code').value = code;
        document.getElementById('edit-url').value = url;
        editModal.classList.remove('hidden');
    }

    function closeEditModal() { editModal.classList.add('hidden'); }
    document.getElementById('modal-close-btn').addEventListener('click', closeEditModal);
    document.getElementById('modal-cancel-btn').addEventListener('click', closeEditModal);
    editModal.addEventListener('click', (e) => { if (e.target === editModal) closeEditModal(); });

    editForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('edit-link-id').value;
        const newUrl = document.getElementById('edit-url').value;

        try {
            const res = await fetch(`/api/links/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ url: newUrl })
            });
            if (!res.ok) throw new Error();
            closeEditModal();
            toast('Link updated successfully!', 'success');
            loadAllLinks();
        } catch (err) {
            toast('Failed to update link.', 'error');
        }
    });

    // ==================== DELETE MODAL ====================
    const deleteModal = document.getElementById('delete-modal');
    let deleteLinkId = null;

    function openDeleteModal(id, code) {
        deleteLinkId = id;
        document.getElementById('delete-code-display').textContent = code;
        deleteModal.classList.remove('hidden');
    }

    function closeDeleteModal() { deleteModal.classList.add('hidden'); deleteLinkId = null; }
    document.getElementById('delete-modal-close-btn').addEventListener('click', closeDeleteModal);
    document.getElementById('delete-cancel-btn').addEventListener('click', closeDeleteModal);
    deleteModal.addEventListener('click', (e) => { if (e.target === deleteModal) closeDeleteModal(); });

    document.getElementById('delete-confirm-btn').addEventListener('click', async () => {
        if (!deleteLinkId) return;
        try {
            const res = await fetch(`/api/links/${deleteLinkId}`, { method: 'DELETE' });
            if (!res.ok) throw new Error();
            closeDeleteModal();
            toast('Link deleted.', 'success');
            loadAllLinks();
        } catch (err) {
            toast('Failed to delete link.', 'error');
        }
    });

    // ==================== DASHBOARD ====================
    async function loadDashboard() {
        try {
            const res = await fetch('/api/dashboard');
            const data = await res.json();

            document.getElementById('dash-total-links').textContent = data.totalLinks;
            document.getElementById('dash-total-clicks').textContent = data.totalClicks;

            renderRankingList('dash-top-countries', data.topCountries, 'country', 'count', 'Unknown');
            renderRankingList('dash-top-browsers', data.topBrowsers, 'browser', 'count', 'Unknown');

            const tbody = document.getElementById('dash-most-visited');
            tbody.innerHTML = '';
            if (!data.mostVisitedLinks || data.mostVisitedLinks.length === 0) {
                tbody.innerHTML = '<tr><td colspan="3" style="text-align:center;color:var(--text-muted);padding:2rem">No data yet</td></tr>';
            } else {
                data.mostVisitedLinks.slice(0, 10).forEach(link => {
                    const tr = document.createElement('tr');
                    tr.innerHTML = `
                        <td class="code-cell">${link.code}</td>
                        <td class="url-cell" title="${link.originalUrl}">${link.originalUrl}</td>
                        <td><strong>${link.clicks}</strong></td>
                    `;
                    tbody.appendChild(tr);
                });
            }
        } catch (err) {
            toast('Failed to load dashboard.', 'error');
        }
    }

    function renderRankingList(elementId, items, keyName, valName, fallback) {
        const ul = document.getElementById(elementId);
        ul.innerHTML = '';
        if (!items || items.length === 0) {
            ul.innerHTML = '<li><span class="rank-name" style="color:var(--text-muted)">No data yet</span></li>';
            return;
        }
        items.slice(0, 5).forEach(item => {
            const li = document.createElement('li');
            li.innerHTML = `<span class="rank-name">${item[keyName] || fallback}</span><span class="rank-value">${item[valName]}</span>`;
            ul.appendChild(li);
        });
    }

    // ==================== ANALYTICS DETAIL ====================
    document.getElementById('back-btn').addEventListener('click', () => showView(previousView));

    async function loadAnalytics(linkId, page = 0) {
        try {
            const [summaryRes, visitsRes] = await Promise.all([
                fetch(`/api/links/${linkId}/analytics`),
                fetch(`/api/links/${linkId}/visits?page=${page}&size=10`)
            ]);
            const summary = await summaryRes.json();
            const visitsPage = await visitsRes.json();
            const visits = visitsPage.content || [];

            if (page === 0) {
                document.getElementById('detail-total-clicks').textContent = summary.totalClicks;
                // Country breakdown
                renderRankingList('detail-countries', summary.countries, 'country', 'count', 'Unknown');
            }

            // Visit history table
            const tbody = document.getElementById('detail-visit-history');
            tbody.innerHTML = '';
            if (visits.length === 0) {
                tbody.innerHTML = '<tr><td colspan="5" style="text-align:center;color:var(--text-muted);padding:2rem">No visits recorded yet.</td></tr>';
            } else {
                visits.forEach(v => {
                    const tr = document.createElement('tr');
                    const loc = [v.city, v.country].filter(Boolean).join(', ') || 'Unknown';
                    tr.innerHTML = `
                        <td>${new Date(v.timestamp).toLocaleString()}</td>
                        <td>${loc}</td>
                        <td>${v.browser || 'Unknown'}</td>
                        <td>${v.os || 'Unknown'}</td>
                        <td>${v.device || 'Unknown'}</td>
                    `;
                    tbody.appendChild(tr);
                });
            }

            // Update pagination
            currentVisitPage = visitsPage.number;
            const prevBtn = document.getElementById('visit-prev-btn');
            const nextBtn = document.getElementById('visit-next-btn');
            const pageInfo = document.getElementById('visit-page-info');

            if (prevBtn && nextBtn && pageInfo) {
                prevBtn.disabled = visitsPage.first;
                nextBtn.disabled = visitsPage.last;
                pageInfo.textContent = `Page ${visitsPage.number + 1} of ${visitsPage.totalPages || 1}`;
            }

        } catch (err) {
            toast('Failed to load analytics.', 'error');
        }
    }

    document.getElementById('visit-prev-btn')?.addEventListener('click', () => {
        if (currentLinkId && currentVisitPage > 0) {
            loadAnalytics(currentLinkId, currentVisitPage - 1);
        }
    });

    document.getElementById('visit-next-btn')?.addEventListener('click', () => {
        if (currentLinkId) {
            loadAnalytics(currentLinkId, currentVisitPage + 1);
        }
    });

    // ==================== INIT ====================
    showView('create-view');
});
