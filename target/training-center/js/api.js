// API Configuration and Communication Layer

const API_BASE_URL = 'http://localhost:8080/api';

const API = {
    // Generic request handler
    async request(endpoint, options = {}) {
        const url = `${API_BASE_URL}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            },
            ...options
        };

        try {
            const response = await fetch(url, config);
            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || 'Request failed');
            }

            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    },

    // Trainers
    trainers: {
        getAll: () => API.request('/trainers'),
        getById: (id) => API.request(`/trainers/${id}`),
        create: (trainer) => API.request('/trainers', {
            method: 'POST',
            body: JSON.stringify(trainer)
        }),
        update: (id, trainer) => API.request(`/trainers/${id}`, {
            method: 'PUT',
            body: JSON.stringify(trainer)
        }),
        delete: (id) => API.request(`/trainers/${id}`, {
            method: 'DELETE'
        })
    },

    // Students
    students: {
        getAll: () => API.request('/students'),
        getById: (id) => API.request(`/students/${id}`),
        create: (student) => API.request('/students', {
            method: 'POST',
            body: JSON.stringify(student)
        }),
        update: (id, student) => API.request(`/students/${id}`, {
            method: 'PUT',
            body: JSON.stringify(student)
        }),
        delete: (id) => API.request(`/students/${id}`, {
            method: 'DELETE'
        })
    },

    // Rooms
    rooms: {
        getAll: () => API.request('/rooms'),
        getById: (id) => API.request(`/rooms/${id}`),
        create: (room) => API.request('/rooms', {
            method: 'POST',
            body: JSON.stringify(room)
        }),
        update: (id, room) => API.request(`/rooms/${id}`, {
            method: 'PUT',
            body: JSON.stringify(room)
        }),
        delete: (id) => API.request(`/rooms/${id}`, {
            method: 'DELETE'
        })
    },

    // Materials
    materials: {
        getAll: () => API.request('/materials'),
        getById: (id) => API.request(`/materials/${id}`),
        create: (material) => API.request('/materials', {
            method: 'POST',
            body: JSON.stringify(material)
        }),
        update: (id, material) => API.request(`/materials/${id}`, {
            method: 'PUT',
            body: JSON.stringify(material)
        }),
        delete: (id) => API.request(`/materials/${id}`, {
            method: 'DELETE'
        })
    },

    // Sessions
    sessions: {
        getAll: () => API.request('/sessions'),
        getById: (id) => API.request(`/sessions/${id}`),
        create: (session) => API.request('/sessions', {
            method: 'POST',
            body: JSON.stringify(session)
        }),
        update: (id, session) => API.request(`/sessions/${id}`, {
            method: 'PUT',
            body: JSON.stringify(session)
        }),
        delete: (id) => API.request(`/sessions/${id}`, {
            method: 'DELETE'
        })
    },

    // Schedule
    schedule: {
        get: (week, year) => API.request(`/schedule?week=${week}&year=${year}`),
        generate: (week, year) => API.request(`/schedule?action=generate&week=${week}&year=${year}`, {
            method: 'POST'
        }),
        clear: (week, year) => API.request(`/schedule?week=${week}&year=${year}`, {
            method: 'DELETE'
        })
    },

    // Statistics
    statistics: {
        get: () => API.request('/statistics')
    }
};
