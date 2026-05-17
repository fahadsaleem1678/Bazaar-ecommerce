// Seller Dashboard Logic

let myProducts = [];

document.addEventListener('DOMContentLoaded', () => {
    checkSellerAuth();
    loadSellerData();
    // Don't load orders/returns on initial load - only when tabs are clicked
    // loadSellerOrders();
    // loadSellerReturns();
    // loadSellerProfile();
    
    // Tab change handlers
    const ordersTab = document.getElementById('orders-tab');
    const returnsTab = document.getElementById('returns-tab');
    const settingsTab = document.getElementById('settings-tab');
    
    if (ordersTab) {
        ordersTab.addEventListener('shown.bs.tab', loadSellerOrders);
    }
    if (returnsTab) {
        returnsTab.addEventListener('shown.bs.tab', loadSellerReturns);
    }
    if (settingsTab) {
        settingsTab.addEventListener('shown.bs.tab', loadSellerProfile);
    }
});

function checkSellerAuth() {
    const user = getCurrentUser();
    if (!user || user.role !== 'SELLER') {
        window.location.href = 'index.html';
    }
    document.getElementById('user-display').textContent = user.fullName;
}

async function loadSellerData() {
    const user = getCurrentUser();
    
    // 1. Load Products
    try {
        myProducts = await apiRequest(`/products/seller/${user.id}`);
        renderProductTable(myProducts);
    } catch (e) {}

    // 2. Load Earnings
    try {
        const earningsData = await apiRequest(`/dashboard/seller/earnings?sellerId=${user.id}`);
        document.getElementById('total-earnings').textContent = formatCurrency(earningsData.totalEarnings);
    } catch (e) {}
}

function renderProductTable(products) {
    const tbody = document.getElementById('products-table-body');
    if (products.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-center py-4">You haven't listed any products yet.</td></tr>`;
        return;
    }

    tbody.innerHTML = products.map(p => `
        <tr>
            <td class="ps-4 fw-bold">${p.name}</td>
            <td><span class="badge bg-secondary">ID: ${p.categoryId}</span></td>
            <td>${formatCurrency(p.price)}</td>
            <td>${p.stockQuantity}</td>
            <td><i class="fas fa-star text-warning"></i> ${p.productRating.toFixed(1)}</td>
            <td class="text-end pe-4">
                <button class="btn btn-sm btn-outline-primary me-1" onclick="editProduct(${p.id})"><i class="fas fa-edit"></i></button>
                <button class="btn btn-sm btn-outline-danger" onclick="deleteProduct(${p.id})"><i class="fas fa-trash"></i></button>
            </td>
        </tr>
    `).join('');
}

// Add Product Modal
async function prepareAddProduct() {
    document.getElementById('modalTitle').textContent = "Add New Product";
    document.getElementById('product-form').reset();
    document.getElementById('prod-id').value = '';
    
    // Load categories for dropdown
    const catSelect = document.getElementById('prod-category');
    if (catSelect.options.length === 0) {
        const categories = await apiRequest('/dashboard/categories');
        catSelect.innerHTML = categories.map(c => 
            `<option value="${c.id}" data-rate="${c.commissionRate}">${c.name} (${c.commissionRate}%)</option>`
        ).join('');
    }
}

// Commission Hint Update
document.getElementById('prod-category').addEventListener('change', function() {
    const rate = this.options[this.selectedIndex].dataset.rate;
    document.getElementById('commission-hint').textContent = `Platform Commission Fee: ${rate}%`;
});

// Edit Product
async function editProduct(id) {
    await prepareAddProduct();
    const product = myProducts.find(p => p.id === id);
    
    document.getElementById('modalTitle').textContent = "Edit Product";
    document.getElementById('prod-id').value = product.id;
    document.getElementById('prod-name').value = product.name;
    document.getElementById('prod-category').value = product.categoryId;
    document.getElementById('prod-price').value = product.price;
    document.getElementById('prod-stock').value = product.stockQuantity;
    document.getElementById('prod-desc').value = product.description;
    document.getElementById('prod-image').value = product.imageUrl;
    
    new bootstrap.Modal(document.getElementById('productModal')).show();
}

// Save Product (Create/Update)
async function saveProduct() {
    const user = getCurrentUser();
    const id = document.getElementById('prod-id').value;
    
    const payload = {
        sellerId: user.id,
        categoryId: parseInt(document.getElementById('prod-category').value),
        name: document.getElementById('prod-name').value,
        description: document.getElementById('prod-desc').value,
        price: parseFloat(document.getElementById('prod-price').value),
        stockQuantity: parseInt(document.getElementById('prod-stock').value),
        imageUrl: document.getElementById('prod-image').value
    };

    try {
        if (id) {
            await apiRequest(`/products/${id}`, 'PUT', payload);
            showToast('Product updated!');
        } else {
            await apiRequest('/products', 'POST', payload);
            showToast('Product created!');
        }
        
        bootstrap.Modal.getInstance(document.getElementById('productModal')).hide();
        loadSellerData();
    } catch (e) {}
}

// Delete Product
async function deleteProduct(id) {
    if (!confirm('Are you sure you want to remove this product?')) return;
    const user = getCurrentUser();
    try {
        await apiRequest(`/products/${id}?sellerId=${user.id}`, 'DELETE');
        showToast('Product removed.');
        loadSellerData();
    } catch (e) {
        showToast(e.message || 'Error deleting product', 'error');
    }
}

// --- Load Seller Orders ---
async function loadSellerOrders() {
    const user = getCurrentUser();
    try {
        const orders = await apiRequest(`/orders/seller/${user.id}`);
        renderSellerOrders(orders);
    } catch (e) {
        document.getElementById('seller-orders-container').innerHTML = 
            `<div class="alert alert-danger">Failed to load orders.</div>`;
    }
}

function renderSellerOrders(orders) {
    const container = document.getElementById('seller-orders-container');
    if (orders.length === 0) {
        container.innerHTML = `<div class="text-center py-5 text-muted">No orders found.</div>`;
        return;
    }
    
    container.innerHTML = orders.map(o => {
        const statusBadge = {
            'PENDING': 'bg-secondary',
            'CONFIRMED': 'bg-primary',
            'PROCESSING': 'bg-info',
            'SHIPPED': 'bg-success',
            'DELIVERED': 'bg-success',
            'CANCELLED': 'bg-danger',
            'RETURNED': 'bg-warning'
        }[o.status] || 'bg-secondary';
        
        return `
            <div class="card mb-3 shadow-sm">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <div>
                        <strong>Order #${o.id}</strong><br>
                        <small class="text-muted">${formatDate(o.createdAt)}</small>
                    </div>
                    <div class="text-end">
                        <span class="badge ${statusBadge}">${o.status}</span>
                        <div class="mt-2">
                            ${o.status === 'CONFIRMED' ? 
                              `<button class="btn btn-sm btn-primary" onclick="updateOrderStatus(${o.id}, 'PROCESSING')">Start Processing</button>` : ''}
                            ${o.status === 'PROCESSING' ? 
                              `<button class="btn btn-sm btn-success" onclick="updateOrderStatus(${o.id}, 'SHIPPED')">Mark as Dispatched</button>` : ''}
                            ${o.status === 'SHIPPED' ? 
                              `<button class="btn btn-sm btn-success" onclick="updateOrderStatus(${o.id}, 'DELIVERED')">Mark as Delivered</button>` : ''}
                        </div>
                    </div>
                </div>
                <div class="card-body">
                    <p><strong>Buyer ID:</strong> ${o.buyerId}</p>
                    <p><strong>Shipping Address:</strong> ${o.shippingAddress}</p>
                    <p><strong>Total Amount:</strong> <span class="text-success fw-bold">${formatCurrency(o.totalAmount)}</span></p>
                    <p><strong>Your Earnings:</strong> <span class="text-success">${formatCurrency(o.sellerAmount)}</span></p>
                    <p><strong>Commission:</strong> ${formatCurrency(o.commissionAmount)}</p>
                    <hr>
                    <h6>Order Items:</h6>
                    <ul class="list-group">
                        ${o.orderItems.map(i => `
                            <li class="list-group-item d-flex justify-content-between">
                                <div>
                                    <strong>${i.productName}</strong><br>
                                    <small class="text-muted">Qty: ${i.quantity} x ${formatCurrency(i.price)}</small>
                                </div>
                                <span>${formatCurrency(i.subtotal)}</span>
                            </li>
                        `).join('')}
                    </ul>
                </div>
            </div>
        `;
    }).join('');
}

async function updateOrderStatus(orderId, newStatus) {
    try {
        await apiRequest(`/orders/${orderId}/status`, 'PUT', { status: newStatus });
        showToast(`Order status updated to ${newStatus}`);
        loadSellerOrders();
    } catch (e) {
        showToast(e.message || 'Error updating order status', 'error');
    }
}

// --- Load Seller Return Requests ---
async function loadSellerReturns() {
    const user = getCurrentUser();
    try {
        const returns = await apiRequest(`/dashboard/seller/returns?sellerId=${user.id}`);
        renderSellerReturns(returns);
    } catch (e) {
        document.getElementById('seller-returns-container').innerHTML = 
            `<div class="alert alert-danger">Failed to load return requests.</div>`;
    }
}

function renderSellerReturns(returns) {
    const container = document.getElementById('seller-returns-container');
    if (returns.length === 0) {
        container.innerHTML = `<div class="text-center py-5 text-muted">No return requests found.</div>`;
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
                    <p><strong>Buyer ID:</strong> ${r.buyerId}</p>
                    <p><strong>Reason:</strong> ${r.reason}</p>
                    ${r.status === 'PENDING' ? `
                        <div class="mt-3">
                            <button class="btn btn-sm btn-success me-2" onclick="approveReturn(${r.id})">Approve</button>
                            <button class="btn btn-sm btn-danger" onclick="rejectReturn(${r.id})">Reject</button>
                        </div>
                    ` : ''}
                    ${r.processedAt ? `<small class="text-muted d-block mt-2">Processed: ${formatDate(r.processedAt)}</small>` : ''}
                </div>
            </div>
        `;
    }).join('');
}

async function approveReturn(returnId) {
    const user = getCurrentUser();
    try {
        await apiRequest(`/dashboard/returns/${returnId}/approve?sellerId=${user.id}`, 'POST');
        showToast('Return request approved');
        loadSellerReturns();
    } catch (e) {
        showToast(e.message || 'Error approving return', 'error');
    }
}

async function rejectReturn(returnId) {
    const user = getCurrentUser();
    if (!confirm('Are you sure you want to reject this return request?')) return;
    try {
        await apiRequest(`/dashboard/returns/${returnId}/reject?sellerId=${user.id}`, 'POST');
        showToast('Return request rejected');
        loadSellerReturns();
    } catch (e) {
        showToast(e.message || 'Error rejecting return', 'error');
    }
}

// --- Load Seller Profile ---
async function loadSellerProfile() {
    const user = getCurrentUser();
    document.getElementById('seller-name').value = user.fullName || '';
    document.getElementById('seller-email').value = user.email || '';
    document.getElementById('seller-phone').value = user.phoneNumber || '';
    document.getElementById('seller-address').value = user.address || '';
}

// --- Seller Profile Form Submit ---
document.getElementById('seller-profile-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const user = getCurrentUser();
    if (!user) return;
    
    const fullName = document.getElementById('seller-name').value;
    const email = document.getElementById('seller-email').value;
    const phone = document.getElementById('seller-phone').value;
    const address = document.getElementById('seller-address').value;
    const oldPassword = document.getElementById('seller-old-pass').value;
    const newPassword = document.getElementById('seller-new-pass').value;
    
    try {
        // Update profile
        await apiRequest('/users/profile', 'PUT', {
            userId: user.id,
            fullName: fullName,
            email: email,
            phoneNumber: phone,
            address: address
        });
        
        // Change password if provided
        if (oldPassword && newPassword) {
            await apiRequest('/users/change-password', 'POST', {
                userId: user.id,
                oldPassword: oldPassword,
                newPassword: newPassword
            });
        }
        
        // Update local storage
        user.fullName = fullName;
        user.email = email;
        user.phoneNumber = phone;
        user.address = address;
        saveUser(user);
        
        showToast('Profile updated successfully!');
        
        // Clear password fields
        document.getElementById('seller-old-pass').value = '';
        document.getElementById('seller-new-pass').value = '';
        
    } catch (e) {
        showToast(e.message || 'Error updating profile', 'error');
    }
});


