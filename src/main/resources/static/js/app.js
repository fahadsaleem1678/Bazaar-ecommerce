// Bazaar E-Commerce Platform - Main JavaScript

const API_BASE_URL = '/api';

// --- Utility Functions ---

function formatCurrency(amount) {
    return 'Rs ' + Number(amount).toFixed(2);
}

function formatDate(dateString) {
    return new Date(dateString).toLocaleDateString('en-US', {
        year: 'numeric', month: 'short', day: 'numeric'
    });
}

function showToast(message, type = 'success') {
    // Create bootstrap toast on the fly
    const toastContainer = document.getElementById('toast-container') || createToastContainer();
    const bgClass = type === 'error' ? 'bg-danger' : 'bg-success';
    
    const toastHtml = `
        <div class="toast align-items-center text-white ${bgClass} border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">
                    ${message}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;
    
    const toastEl = document.createElement('div');
    toastEl.innerHTML = toastHtml;
    toastContainer.appendChild(toastEl.firstElementChild);
    
    const toast = new bootstrap.Toast(toastContainer.lastElementChild);
    toast.show();
}

function createToastContainer() {
    const container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
    container.style.zIndex = '1100';
    document.body.appendChild(container);
    return container;
}

// --- Auth & User Management ---

function getCurrentUser() {
    const userStr = localStorage.getItem('bazaar_user');
    return userStr ? JSON.parse(userStr) : null;
}

function saveUser(user) {
    localStorage.setItem('bazaar_user', JSON.stringify(user));
    updateNavLinks();
}

function logout() {
    localStorage.removeItem('bazaar_user');
    localStorage.removeItem('bazaar_cart');
    window.location.href = 'index.html';
}

function updateNavLinks() {
    const user = getCurrentUser();
    const navList = document.getElementById('nav-links');
    if (!navList) return;

    // Remove existing Auth link
    const authItem = document.getElementById('auth-item');
    if(authItem) authItem.remove();
    
    // Hide cart link for admin
    const cartLink = document.getElementById('cart-link');
    if (cartLink) {
        // Hide cart link for ADMIN and SELLER - only buyers can shop
        if (user && (user.role === 'ADMIN' || user.role === 'SELLER')) {
            cartLink.style.display = 'none';
        } else {
            cartLink.style.display = 'block';
        }
    }

    if (user) {
        let dashboardLink = '';
        if (user.role === 'SELLER') dashboardLink = `<li class="nav-item"><a class="nav-link" href="dashboard.html">Seller Dashboard</a></li>`;
        if (user.role === 'ADMIN') dashboardLink = `<li class="nav-item"><a class="nav-link" href="admin.html">Admin Panel</a></li>`;
        
        // Admin should not have Profile & Orders (they're not buyers)
        const profileHtml = user.role === 'ADMIN' ? `
            ${dashboardLink}
            <li class="nav-item dropdown">
                <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown">
                    <i class="fas fa-user-circle"></i> ${user.username}
                </a>
                <ul class="dropdown-menu dropdown-menu-end">
                    <li><a class="dropdown-item text-danger" href="#" onclick="logout()">Logout</a></li>
                </ul>
            </li>
        ` : `
            ${dashboardLink}
            <li class="nav-item dropdown">
                <a class="nav-link dropdown-toggle" href="#" role="button" data-bs-toggle="dropdown">
                    <i class="fas fa-user-circle"></i> ${user.username}
                </a>
                <ul class="dropdown-menu dropdown-menu-end">
                    <li><a class="dropdown-item" href="profile.html">Profile & Orders</a></li>
                    <li><hr class="dropdown-divider"></li>
                    <li><a class="dropdown-item text-danger" href="#" onclick="logout()">Logout</a></li>
                </ul>
            </li>
        `;
        navList.insertAdjacentHTML('beforeend', profileHtml);
    } else {
        const loginHtml = `<li class="nav-item" id="auth-item"><a class="nav-link px-3 ms-2" href="auth.html">Login/Register</a></li>`;
        navList.insertAdjacentHTML('beforeend', loginHtml);
    }
    
    updateCartBadge();
}

function updateCartBadge() {
    const user = getCurrentUser();
    // Admin should not see cart badge
    if (user && user.role === 'ADMIN') {
        const badge = document.getElementById('cart-badge');
        if (badge) badge.classList.add('d-none');
        return;
    }
    
    const cart = JSON.parse(localStorage.getItem('bazaar_cart') || '[]');
    const badge = document.getElementById('cart-badge');
    if (badge) {
        const count = cart.reduce((sum, item) => sum + item.quantity, 0);
        badge.textContent = count;
        if(count === 0) badge.classList.add('d-none');
        else badge.classList.remove('d-none');
    }
}

// --- API Wrapper ---

async function apiRequest(endpoint, method = 'GET', data = null) {
    const options = {
        method: method,
        headers: { 'Content-Type': 'application/json' }
    };
    if (data) options.body = JSON.stringify(data);

    try {
        const res = await fetch(API_BASE_URL + endpoint, options);
        if (!res.ok) {
            throw new Error(`HTTP error! status: ${res.status}`);
        }
        const result = await res.json();
        if (!result.success) {
            throw new Error(result.message || 'Request failed');
        }
        return result.data;
    } catch (err) {
        console.error('API Error:', err);
        if (typeof showToast === 'function') {
            showToast(err.message || 'An error occurred', 'error');
        }
        throw err;
    }
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    updateNavLinks();
});
