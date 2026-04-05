const API_URL = window.location.protocol === 'file:' ? 'http://localhost:8080' : '';

// Global API Helper
const api = {
    setToken(token) {
        localStorage.setItem('token', token);
    },
    getToken() {
        return localStorage.getItem('token');
    },
    removeToken() {
        localStorage.removeItem('token');
    },
    setUser(user) {
        localStorage.setItem('user', JSON.stringify(user));
    },
    getUser() {
        return JSON.parse(localStorage.getItem('user'));
    },
    removeUser() {
        localStorage.removeItem('user');
    },
    isAuthenticated() {
        return !!this.getToken();
    },
    
    async request(endpoint, options = {}) {
        const url = `${API_URL}${endpoint}`;
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };

        if (this.isAuthenticated()) {
            headers['Authorization'] = `Bearer ${this.getToken()}`;
        }

        const config = {
            ...options,
            headers
        };

        try {
            showLoading();
            const response = await fetch(url, config);
            const contentType = response.headers.get("content-type");
            let data;
            
            if (contentType && contentType.includes("application/json")) {
                data = await response.json();
            } else {
                data = await response.text();
            }

            if (!response.ok) {
                if (response.status === 401 && endpoint !== '/auth/login') {
                    this.removeToken();
                    this.removeUser();
                    window.location.href = 'login.html';
                }
                throw new Error(data.message || data || 'API Request Failed');
            }

            return data;
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        } finally {
            hideLoading();
        }
    }
};

function showLoading() {
    const loader = document.getElementById('loadingOverlay');
    if (loader) loader.style.display = 'flex';
}

function hideLoading() {
    const loader = document.getElementById('loadingOverlay');
    if (loader) loader.style.display = 'none';
}

// Ensure auth paths
document.addEventListener("DOMContentLoaded", () => {
    updateNavbar();
});

function updateNavbar() {
    const authLinks = document.getElementById('auth-links');
    if(!authLinks) return;

    if (api.isAuthenticated()) {
        const user = api.getUser();
        authLinks.innerHTML = `
            <a href="index.html">Problems</a>
            <a href="leaderboard.html">Leaderboard</a>
            <a href="submissions.html">My Submissions</a>
            <span style="color: var(--primary); font-weight: 600;">${user.name}</span>
            <button onclick="logout()" class="btn btn-secondary" style="padding: 0.5rem 1rem">Logout</button>
        `;
    } else {
        authLinks.innerHTML = `
            <a href="login.html" class="btn btn-secondary" style="padding: 0.5rem 1rem">Login</a>
            <a href="login.html?register=true" class="btn btn-primary" style="padding: 0.5rem 1rem">Register</a>
        `;
    }
}

function logout() {
    api.removeToken();
    api.removeUser();
    window.location.href = 'index.html';
}
