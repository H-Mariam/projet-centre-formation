// Main Application Logic

const App = {
    currentPage: 'dashboard',

    init() {
        this.setupNavigation();
        this.loadPage('dashboard');
    },

    setupNavigation() {
        const navItems = document.querySelectorAll('.nav-item');
        navItems.forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                const page = item.dataset.page;

                // Update active state
                navItems.forEach(nav => nav.classList.remove('active'));
                item.classList.add('active');

                // Load page
                this.loadPage(page);
            });
        });
    },

    async loadPage(pageName) {
        this.currentPage = pageName;
        const contentArea = document.getElementById('content-area');
        Utils.showLoading(contentArea);

        try {
            switch (pageName) {
                case 'dashboard':
                    await this.loadDashboard();
                    break;
                case 'trainers':
                    await this.loadTrainers();
                    break;
                case 'students':
                    await this.loadStudents();
                    break;
                case 'rooms':
                    await this.loadRooms();
                    break;
                case 'materials':
                    await this.loadMaterials();
                    break;
                case 'sessions':
                    await this.loadSessions();
                    break;
                case 'schedule':
                    await this.loadSchedule();
                    break;
                case 'statistics':
                    await this.loadStatistics();
                    break;
                default:
                    contentArea.innerHTML = '<p>Page non trouvée</p>';
            }
        } catch (error) {
            contentArea.innerHTML = `<div class="card"><p class="text-danger">Erreur: ${error.message}</p></div>`;
        }
    },

    async loadDashboard() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Tableau de bord</h1>
                <p class="page-subtitle">Vue d'ensemble du centre de formation</p>
            </div>
            
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1.5rem; margin-bottom: 2rem;">
                <div class="card">
                    <h3 style="color: var(--primary-light); margin-bottom: 0.5rem;">👨‍🏫 Formateurs</h3>
                    <p style="font-size: 2rem; font-weight: 700;" id="trainer-count">-</p>
                </div>
                <div class="card">
                    <h3 style="color: var(--secondary); margin-bottom: 0.5rem;">👨‍🎓 Étudiants</h3>
                    <p style="font-size: 2rem; font-weight: 700;" id="student-count">-</p>
                </div>
                <div class="card">
                    <h3 style="color: var(--accent); margin-bottom: 0.5rem;">🏛️ Salles</h3>
                    <p style="font-size: 2rem; font-weight: 700;" id="room-count">-</p>
                </div>
                <div class="card">
                    <h3 style="color: var(--warning); margin-bottom: 0.5rem;">📝 Sessions</h3>
                    <p style="font-size: 2rem; font-weight: 700;" id="session-count">-</p>
                </div>
            </div>

            <div class="card">
                <div class="card-header">
                    <h2 class="card-title">Actions rapides</h2>
                </div>
                <div style="display: flex; gap: 1rem; flex-wrap: wrap;">
                    <button class="btn btn-primary" onclick="App.loadPage('trainers')">
                        Gérer les formateurs
                    </button>
                    <button class="btn btn-primary" onclick="App.loadPage('students')">
                        Gérer les étudiants
                    </button>
                    <button class="btn btn-success" onclick="App.loadPage('schedule')">
                        Voir le planning
                    </button>
                    <button class="btn btn-success" onclick="App.generateSchedule()">
                        Générer un planning
                    </button>
                </div>
            </div>
        `;

        // Load counts
        try {
            const [trainers, students, rooms, sessions] = await Promise.all([
                API.trainers.getAll(),
                API.students.getAll(),
                API.rooms.getAll(),
                API.sessions.getAll()
            ]);

            document.getElementById('trainer-count').textContent = trainers.data.length;
            document.getElementById('student-count').textContent = students.data.length;
            document.getElementById('room-count').textContent = rooms.data.length;
            document.getElementById('session-count').textContent = sessions.data.length;
        } catch (error) {
            console.error('Error loading dashboard data:', error);
        }
    },

    async loadTrainers() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Gestion des Formateurs</h1>
                <button class="btn btn-primary" onclick="App.showTrainerForm()">+ Ajouter un formateur</button>
            </div>
            <div class="card">
                <div class="table-container">
                    <table id="trainers-table">
                        <thead>
                            <tr>
                                <th>Nom</th>
                                <th>Email</th>
                                <th>Téléphone</th>
                                <th>Spécialisation</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody></tbody>
                    </table>
                </div>
            </div>
        `;

        const response = await API.trainers.getAll();
        const tbody = document.querySelector('#trainers-table tbody');

        response.data.forEach(trainer => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${trainer.firstName} ${trainer.lastName}</td>
                <td>${trainer.email}</td>
                <td>${trainer.phone || '-'}</td>
                <td>${trainer.specialization || '-'}</td>
                <td>
                    <button class="btn btn-sm btn-secondary" onclick="App.editTrainer(${trainer.id})">Modifier</button>
                    <button class="btn btn-sm btn-danger" onclick="App.deleteTrainer(${trainer.id})">Supprimer</button>
                </td>
            `;
        });
    },

    showTrainerForm(trainer = null) {
        const isEdit = trainer !== null;
        const content = `
            <form id="trainer-form">
                <div class="form-group">
                    <label>Prénom</label>
                    <input type="text" name="firstName" value="${trainer?.firstName || ''}" required>
                </div>
                <div class="form-group">
                    <label>Nom</label>
                    <input type="text" name="lastName" value="${trainer?.lastName || ''}" required>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input type="email" name="email" value="${trainer?.email || ''}" required>
                </div>
                <div class="form-group">
                    <label>Téléphone</label>
                    <input type="tel" name="phone" value="${trainer?.phone || ''}">
                </div>
                <div class="form-group">
                    <label>Spécialisation</label>
                    <input type="text" name="specialization" value="${trainer?.specialization || ''}">
                </div>
            </form>
        `;

        Utils.showModal(
            isEdit ? 'Modifier le formateur' : 'Ajouter un formateur',
            content,
            [
                { text: 'Annuler', class: 'btn-secondary', onclick: 'document.querySelector(".modal-overlay").remove()' },
                { text: isEdit ? 'Modifier' : 'Ajouter', class: 'btn-primary', onclick: `App.saveTrainer(${trainer?.id || 'null'})` }
            ]
        );
    },

    async saveTrainer(id) {
        const form = document.getElementById('trainer-form');
        const formData = new FormData(form);
        const trainer = Object.fromEntries(formData);

        try {
            if (id) {
                await API.trainers.update(id, trainer);
                Utils.showNotification('Formateur modifié avec succès');
            } else {
                await API.trainers.create(trainer);
                Utils.showNotification('Formateur ajouté avec succès');
            }
            document.querySelector('.modal-overlay').remove();
            this.loadTrainers();
        } catch (error) {
            Utils.showNotification('Erreur: ' + error.message, 'error');
        }
    },

    async deleteTrainer(id) {
        if (await Utils.confirm('Êtes-vous sûr de vouloir supprimer ce formateur ?')) {
            try {
                await API.trainers.delete(id);
                Utils.showNotification('Formateur supprimé avec succès');
                this.loadTrainers();
            } catch (error) {
                Utils.showNotification('Erreur: ' + error.message, 'error');
            }
        }
    },

    async loadStudents() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Gestion des Étudiants</h1>
                <button class="btn btn-primary">+ Ajouter un étudiant</button>
            </div>
            <div class="card">
                <p class="text-muted">Interface similaire aux formateurs - à implémenter</p>
            </div>
        `;
    },

    async loadRooms() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Gestion des Salles</h1>
                <button class="btn btn-primary">+ Ajouter une salle</button>
            </div>
            <div class="card">
                <p class="text-muted">Interface similaire aux formateurs - à implémenter</p>
            </div>
        `;
    },

    async loadMaterials() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Gestion du Matériel</h1>
                <button class="btn btn-primary">+ Ajouter du matériel</button>
            </div>
            <div class="card">
                <p class="text-muted">Interface similaire aux formateurs - à implémenter</p>
            </div>
        `;
    },

    async loadSessions() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Gestion des Sessions</h1>
                <button class="btn btn-primary">+ Ajouter une session</button>
            </div>
            <div class="card">
                <p class="text-muted">Interface similaire aux formateurs - à implémenter</p>
            </div>
        `;
    },

    async loadSchedule() {
        const week = Utils.getCurrentWeek();
        const year = Utils.getCurrentYear();

        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header flex-between">
                <div>
                    <h1 class="page-title">Planning Hebdomadaire</h1>
                    <p class="page-subtitle">Semaine ${week} - ${year}</p>
                </div>
                <div class="flex gap-md">
                    <button class="btn btn-success" onclick="App.generateSchedule()">
                        🔄 Générer le planning
                    </button>
                    <button class="btn btn-danger" onclick="App.clearSchedule()">
                        🗑️ Effacer
                    </button>
                </div>
            </div>

            <div class="card">
                <div id="schedule-container"></div>
            </div>
        `;

        try {
            const response = await API.schedule.get(week, year);
            this.renderSchedule(response.data);
        } catch (error) {
            document.getElementById('schedule-container').innerHTML = `
                <p class="text-muted text-center">Aucun planning disponible. Cliquez sur "Générer le planning" pour en créer un.</p>
            `;
        }
    },

    renderSchedule(scheduleEntries) {
        const container = document.getElementById('schedule-container');

        const days = ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi'];
        const timeSlots = [
            { start: '08:00', end: '10:00' },
            { start: '10:00', end: '12:00' },
            { start: '14:00', end: '16:00' },
            { start: '16:00', end: '18:00' }
        ];

        let html = '<div class="schedule-grid">';

        // Header row
        html += '<div class="schedule-cell schedule-header"></div>';
        days.forEach(day => {
            html += `<div class="schedule-cell schedule-header">${day}</div>`;
        });

        // Time slot rows
        timeSlots.forEach(slot => {
            html += `<div class="schedule-cell schedule-time">${slot.start}<br>${slot.end}</div>`;

            days.forEach(day => {
                const entry = scheduleEntries.find(e =>
                    e.timeSlot?.dayOfWeek === day.toUpperCase() &&
                    e.timeSlot?.startTime === slot.start + ':00'
                );

                if (entry && entry.session) {
                    html += `
                        <div class="schedule-cell">
                            <div class="schedule-session">
                                <strong>${entry.session.title}</strong><br>
                                <small>${entry.session.trainer?.firstName || ''} ${entry.session.trainer?.lastName || ''}</small><br>
                                <small>Salle: ${entry.session.room?.name || 'N/A'}</small>
                            </div>
                        </div>
                    `;
                } else {
                    html += '<div class="schedule-cell"></div>';
                }
            });
        });

        html += '</div>';
        container.innerHTML = html;
    },

    async generateSchedule() {
        const week = Utils.getCurrentWeek();
        const year = Utils.getCurrentYear();

        try {
            Utils.showNotification('Génération du planning en cours...', 'warning');
            const response = await API.schedule.generate(week, year);

            Utils.showNotification(
                `Planning généré: ${response.data.scheduledSessions}/${response.data.totalSessions} sessions planifiées, ${response.data.conflictCount} conflits détectés`,
                response.data.conflictCount > 0 ? 'warning' : 'success'
            );

            this.loadSchedule();
        } catch (error) {
            Utils.showNotification('Erreur lors de la génération: ' + error.message, 'error');
        }
    },

    async clearSchedule() {
        if (await Utils.confirm('Êtes-vous sûr de vouloir effacer le planning ?')) {
            const week = Utils.getCurrentWeek();
            const year = Utils.getCurrentYear();

            try {
                await API.schedule.clear(week, year);
                Utils.showNotification('Planning effacé avec succès');
                this.loadSchedule();
            } catch (error) {
                Utils.showNotification('Erreur: ' + error.message, 'error');
            }
        }
    },

    async loadStatistics() {
        const contentArea = document.getElementById('content-area');
        contentArea.innerHTML = `
            <div class="page-header">
                <h1 class="page-title">Statistiques</h1>
                <p class="page-subtitle">Analyse et rapports</p>
            </div>
            <div class="card">
                <p class="text-muted">Statistiques à implémenter</p>
            </div>
        `;
    }
};

// Initialize app when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    App.init();
});
