// Admin Logic

document.addEventListener('DOMContentLoaded', () => {
    checkAdminAuth();
    loadAdminData();
    
    // Tab change handlers
    const returnsTab = document.getElementById('returns-tab');
    if (returnsTab) {
        returnsTab.addEventListener('shown.bs.tab', loadReturns);
    }
});

function checkAdminAuth() {
    const user = getCurrentUser();
    if (!user || user.role !== 'ADMIN') {
        window.location.href = 'index.html';
    }
}

async function loadAdminData() {
    // 1. Revenue
    try {
        const revenue = await apiRequest('/dashboard/admin/revenue');
        document.getElementById('platform-revenue').textContent = formatCurrency(revenue.totalRevenue);
    } catch (e) {
        console.error('Error loading revenue:', e);
    }

    // 2. Users
    await loadUsers();
}

async function loadUsers() {
    try {
        const users = await apiRequest('/dashboard/admin/users');
        const tbody = document.getElementById('users-table');
        
        if (users.length === 0) {
            tbody.innerHTML = '<tr><td colspan="8" class="text-center py-4">No users found.</td></tr>';
            return;
        }
        
        const currentUser = getCurrentUser();
        tbody.innerHTML = users.map(u => {
            const isCurrentUser = u.id === currentUser.id;
            return `
            <tr>
                <td class="ps-4 text-muted">#${u.id}</td>
                <td class="fw-bold">${u.username}</td>
                <td>${u.email || '-'}</td>
                <td>${u.fullName || '-'}</td>
                <td><span class="badge ${u.role === 'ADMIN' ? 'bg-danger' : (u.role === 'SELLER' ? 'bg-info' : 'bg-success')}">${u.role}</span></td>
                <td>${u.phoneNumber || '-'}</td>
                <td>${u.address || '-'}</td>
                <td class="text-end pe-4">
                    <button class="btn btn-sm btn-outline-primary me-1" onclick="viewUserDetails(${u.id})">
                        <i class="fas fa-eye me-1"></i> View
                    </button>
                    ${!isCurrentUser ? `
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteUser(${u.id}, '${u.username}')">
                            <i class="fas fa-trash me-1"></i> Delete
                        </button>
                    ` : '<span class="text-muted small">(You)</span>'}
                </td>
            </tr>
        `;
        }).join('');
    } catch (e) {
        console.error('Error loading users:', e);
        document.getElementById('users-table').innerHTML = 
            '<tr><td colspan="8" class="text-center py-4 text-danger">Error loading users.</td></tr>';
    }
}

async function viewUserDetails(userId) {
    try {
        const user = await apiRequest(`/dashboard/admin/users/${userId}`);
        const details = `
User ID: ${user.id}
Username: ${user.username}
Email: ${user.email || 'N/A'}
Full Name: ${user.fullName || 'N/A'}
Role: ${user.role}
Phone: ${user.phoneNumber || 'N/A'}
Address: ${user.address || 'N/A'}
Seller Rating: ${user.sellerRating || 'N/A'}
Total Reviews: ${user.totalReviews || 0}
        `;
        alert(details);
    } catch (e) {
        showToast('Error loading user details: ' + (e.message || 'Unknown error'), 'error');
    }
}

async function loadReturns() {
    try {
        const returns = await apiRequest('/dashboard/admin/returns');
        const container = document.getElementById('returns-container');
        
        if (returns.length === 0) {
            container.innerHTML = '<div class="text-center py-5 text-muted">No return requests found.</div>';
            return;
        }
        
        container.innerHTML = returns.map(r => {
            const statusBadge = {
                'PENDING': 'bg-warning',
                'APPROVED': 'bg-success',
                'REJECTED': 'bg-danger',
                'COMPLETED': 'bg-info'
            }[r.status] || 'bg-secondary';
            
            return `
                <div class="card mb-3 shadow-sm">
                    <div class="card-header d-flex justify-content-between align-items-center">
                        <div>
                            <strong>Return Request #${r.id}</strong><br>
                            <small class="text-muted">Order #${r.orderId} - ${formatDate(r.requestedAt)}</small>
                        </div>
                        <span class="badge ${statusBadge}">${r.status}</span>
                    </div>
                    <div class="card-body">
                        <div class="row mb-3">
                            <div class="col-md-6">
                                <p><strong>Buyer ID:</strong> ${r.buyerId}</p>
                                <p><strong>Seller ID:</strong> ${r.sellerId}</p>
                            </div>
                            <div class="col-md-6">
                                <p><strong>Reason:</strong> ${r.reason}</p>
                                ${r.processedAt ? `<p><strong>Processed:</strong> ${formatDate(r.processedAt)}</p>` : ''}
                            </div>
                        </div>
                        ${r.status === 'APPROVED' ? `
                            <div class="mt-3">
                                <button class="btn btn-sm btn-success" onclick="processRefund(${r.id})">
                                    <i class="fas fa-money-bill-wave me-1"></i> Process Refund
                                </button>
                            </div>
                        ` : ''}
                    </div>
                </div>
            `;
        }).join('');
    } catch (e) {
        console.error('Error loading returns:', e);
        document.getElementById('returns-container').innerHTML = 
            '<div class="alert alert-danger">Error loading return requests.</div>';
    }
}

async function processRefund(returnId) {
    if (!confirm('Are you sure you want to process this refund? This action cannot be undone.')) {
        return;
    }
    
    try {
        await apiRequest(`/dashboard/admin/refund/${returnId}`, 'POST');
        showToast('Refund processed successfully!');
        loadReturns(); // Refresh the list
    } catch (e) {
        showToast(e.message || 'Error processing refund', 'error');
    }
}

async function deleteUser(userId, username) {
    if (!confirm(`Are you sure you want to delete user "${username}"? This action cannot be undone and will delete all associated data.`)) {
        return;
    }
    
    const currentUser = getCurrentUser();
    try {
        await apiRequest(`/dashboard/admin/users/${userId}?adminId=${currentUser.id}`, 'DELETE');
        showToast('User deleted successfully!');
        loadUsers(); // Refresh the list
    } catch (e) {
        showToast(e.message || 'Error deleting user', 'error');
    }
}


