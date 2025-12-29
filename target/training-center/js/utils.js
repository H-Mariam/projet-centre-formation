// Utility Functions

const Utils = {
    // Show notification
    showNotification(message, type = 'success') {
        const container = document.getElementById('notification-container');
        const notification = document.createElement('div');
        notification.className = `notification ${type}`;
        notification.innerHTML = `
            <div style="display: flex; justify-content: space-between; align-items: start;">
                <div>
                    <strong>${type === 'success' ? '✓' : type === 'error' ? '✗' : '⚠'}</strong>
                    <span style="margin-left: 0.5rem;">${message}</span>
                </div>
                <button onclick="this.parentElement.parentElement.remove()" style="background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 1.25rem;">×</button>
            </div>
        `;

        container.appendChild(notification);

        setTimeout(() => {
            notification.style.animation = 'slideInRight 0.3s ease reverse';
            setTimeout(() => notification.remove(), 300);
        }, 5000);
    },

    // Show modal
    showModal(title, content, buttons = []) {
        const container = document.getElementById('modal-container');
        const modal = document.createElement('div');
        modal.className = 'modal-overlay';
        modal.innerHTML = `
            <div class="modal">
                <div class="modal-header">
                    <h2>${title}</h2>
                    <button onclick="this.closest('.modal-overlay').remove()" style="background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 1.5rem;">×</button>
                </div>
                <div class="modal-body">
                    ${content}
                </div>
                <div class="modal-footer">
                    ${buttons.map(btn => `
                        <button class="btn ${btn.class || 'btn-secondary'}" onclick="${btn.onclick}">
                            ${btn.text}
                        </button>
                    `).join('')}
                </div>
            </div>
        `;

        container.appendChild(modal);

        // Close on overlay click
        modal.addEventListener('click', (e) => {
            if (e.target === modal) {
                modal.remove();
            }
        });
    },

    // Format date
    formatDate(date) {
        if (!date) return '-';
        const d = new Date(date);
        return d.toLocaleDateString('fr-FR');
    },

    // Format time
    formatTime(time) {
        if (!time) return '-';
        return time.substring(0, 5); // HH:MM
    },

    // Confirm dialog
    async confirm(message) {
        return new Promise((resolve) => {
            Utils.showModal('Confirmation', `<p>${message}</p>`, [
                {
                    text: 'Annuler',
                    class: 'btn-secondary',
                    onclick: `document.querySelector('.modal-overlay').remove(); window.confirmResult = false;`
                },
                {
                    text: 'Confirmer',
                    class: 'btn-danger',
                    onclick: `document.querySelector('.modal-overlay').remove(); window.confirmResult = true;`
                }
            ]);

            // Wait for user action
            const checkInterval = setInterval(() => {
                if (window.confirmResult !== undefined) {
                    clearInterval(checkInterval);
                    const result = window.confirmResult;
                    window.confirmResult = undefined;
                    resolve(result);
                }
            }, 100);
        });
    },

    // Get current week number
    getCurrentWeek() {
        const now = new Date();
        const start = new Date(now.getFullYear(), 0, 1);
        const diff = now - start;
        const oneWeek = 1000 * 60 * 60 * 24 * 7;
        return Math.ceil(diff / oneWeek);
    },

    // Get current year
    getCurrentYear() {
        return new Date().getFullYear();
    },

    // Debounce function
    debounce(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    // Loading indicator
    showLoading(element) {
        element.innerHTML = `
            <div style="display: flex; justify-content: center; align-items: center; padding: 2rem;">
                <div style="border: 4px solid var(--border); border-top: 4px solid var(--primary); border-radius: 50%; width: 40px; height: 40px; animation: spin 1s linear infinite;"></div>
            </div>
        `;
    }
};

// Add spin animation to document
const style = document.createElement('style');
style.textContent = `
    @keyframes spin {
        0% { transform: rotate(0deg); }
        100% { transform: rotate(360deg); }
    }
`;
document.head.appendChild(style);
