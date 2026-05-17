// Profile Logic (History, Tracking, Dual Rating)

let selectedOrderForReview = null;

document.addEventListener('DOMContentLoaded', () => {
    const user = getCurrentUser();
    if(!user) window.location.href = 'auth.html';
    
    // Prevent admin from accessing profile/orders page
    if (user.role === 'ADMIN') {
        showToast('Admins cannot access buyer profile features.', 'error');
        setTimeout(() => window.location.href = 'admin.html', 1500);
        return;
    }
    
    // Hide cart link for sellers - only buyers can shop
    const profileCartLink = document.getElementById('profile-cart-link');
    if (profileCartLink && user.role === 'SELLER') {
        profileCartLink.style.display = 'none';
    }
    
    // Fill profile form
    document.getElementById('prof-name').value = user.fullName;
    document.getElementById('prof-email').value = user.email;
    
    loadOrderHistory();
    loadReturnRequests();
});

function showTab(tabName, clickedElement) {
    // Hide all tabs
    document.getElementById('tab-orders').classList.add('d-none');
    document.getElementById('tab-settings').classList.add('d-none');
    document.getElementById('tab-track').classList.add('d-none');
    document.getElementById('tab-returns').classList.add('d-none');
    
    // Show selected tab
    const targetTab = document.getElementById(`tab-${tabName}`);
    if (targetTab) {
        targetTab.classList.remove('d-none');
    }
    
    // Update active state in sidebar
    document.querySelectorAll('.list-group-item').forEach(el => el.classList.remove('active'));
    if (clickedElement) {
        clickedElement.classList.add('active');
    } else {
        // Fallback: find the link by tab name
        const links = document.querySelectorAll('.list-group-item');
        links.forEach(link => {
            if (link.textContent.includes(tabName === 'orders' ? 'Order History' : 
                                          tabName === 'track' ? 'Track Order' :
                                          tabName === 'returns' ? 'Return Requests' :
                                          tabName === 'settings' ? 'Account Settings' : '')) {
                link.classList.add('active');
            }
        });
    }
}

async function loadOrderHistory() {
    const user = getCurrentUser();
    if (!user || !user.id) {
        console.error('User not found or user ID is missing');
        document.getElementById('orders-container').innerHTML = `<div class="alert alert-danger">User not logged in. Please login again.</div>`;
        return;
    }
    
    // Ensure buyerId is a number
    const buyerId = typeof user.id === 'string' ? parseInt(user.id, 10) : user.id;
    
    try {
        console.log('Loading order history for buyerId:', buyerId);
        const orders = await apiRequest(`/orders/history?buyerId=${buyerId}`);
        console.log('Orders received:', orders);
        
        if (!Array.isArray(orders)) {
            console.error('Invalid response format:', orders);
            document.getElementById('orders-container').innerHTML = `<div class="alert alert-danger">Invalid response from server.</div>`;
            return;
        }
        
        renderOrders(orders);
    } catch (e) {
        console.error('Error loading order history:', e);
        const errorMessage = e.message || 'Unknown error';
        document.getElementById('orders-container').innerHTML = `<div class="alert alert-danger">Failed to load history: ${errorMessage}<br><small>Please check the browser console for more details.</small></div>`;
    }
}

function renderOrders(orders) {
    const container = document.getElementById('orders-container');
    if (!container) {
        console.error('orders-container element not found');
        return;
    }
    
    if (!Array.isArray(orders) || orders.length === 0) {
        container.innerHTML = `<div class="text-center py-5 text-muted">No orders found.</div>`;
        return;
    }

    try {
        container.innerHTML = orders.map(o => {
            try {
                const progressWidth = getProgressWidth(o.status);
                const canReview = o.status === 'DELIVERED'; // Only reviewed delivered items
                const orderItems = o.orderItems || [];
                const createdAt = o.createdAt ? formatDate(o.createdAt) : 'N/A';
                const estimatedDelivery = o.estimatedDelivery ? formatDate(o.estimatedDelivery) : 'TBD';
                
                return `
                    <div class="card mb-3 shadow-sm border-0">
                        <div class="card-header bg-white d-flex justify-content-between align-items-center">
                            <div>
                                <span class="fw-bold">Order #${o.id}</span>
                                <span class="text-muted small ms-2">${createdAt}</span>
                            </div>
                            <span class="badge ${getStatusBadge(o.status)}">${o.status}</span>
                        </div>
                        <div class="card-body">
                            <!-- Progress Bar (Tracking) -->
                            <div class="mb-4">
                                <div class="d-flex justify-content-between small text-muted mb-1">
                                    <span>Placed</span>
                                    <span>Processing</span>
                                    <span>Dispatched</span>
                                    <span>Delivered</span>
                                </div>
                                <div class="progress" style="height: 8px;">
                                    <div class="progress-bar bg-success" style="width: ${progressWidth}%"></div>
                                </div>
                                <div class="d-flex justify-content-between mt-2">
                                    <small class="text-muted">Status: <strong class="text-${getStatusColor(o.status)}">${getStatusDisplay(o.status)}</strong></small>
                                    <small class="text-muted">Est. Delivery: ${estimatedDelivery}</small>
                                </div>
                            </div>

                            <!-- Items -->
                            <ul class="list-group list-group-flush mb-3">
                                ${orderItems.length > 0 ? orderItems.map(i => `
                                    <li class="list-group-item d-flex justify-content-between align-items-center px-0">
                                        <div>
                                            <span class="fw-bold">${i.productName || 'Unknown Product'}</span>
                                            <small class="text-muted d-block">Qty: ${i.quantity || 0} x ${formatCurrency(i.price || 0)}</small>
                                        </div>
                                        <div class="text-end">
                                            <span>${formatCurrency((i.subtotal || i.price * i.quantity) || 0)}</span>
                                            ${canReview ? 
                                              `<button class="btn btn-sm btn-outline-warning ms-2 py-0" onclick="openReviewModal(${o.id}, ${i.productId}, ${i.sellerId})">Rate</button>` 
                                              : ''}
                                        </div>
                                    </li>
                                `).join('') : '<li class="list-group-item text-muted">No items found</li>'}
                            </ul>
                    
                            <div class="d-flex justify-content-between align-items-center border-top pt-3">
                                <span class="text-muted">Total Amount</span>
                                <span class="fw-bold fs-5 text-success">${formatCurrency(o.totalAmount || 0)}</span>
                            </div>
                            
                            <!-- Action Buttons -->
                            <div class="d-flex gap-2 mt-3">
                                <button class="btn btn-sm btn-outline-primary" onclick="trackOrderById(${o.id})">
                                    <i class="fas fa-map-marker-alt me-1"></i> Track Order
                                </button>
                                ${o.status === 'DELIVERED' ? 
                                  `<button class="btn btn-sm btn-outline-warning" onclick="openReturnModal(${o.id})">
                                    <i class="fas fa-undo me-1"></i> Return Product
                                  </button>` : ''}
                            </div>
                        </div>
                    </div>
                `;
            } catch (err) {
                console.error('Error rendering order:', o, err);
                return `<div class="alert alert-warning">Error displaying order #${o.id || 'unknown'}</div>`;
            }
        }).join('');
    } catch (err) {
        console.error('Error rendering orders:', err);
        container.innerHTML = `<div class="alert alert-danger">Error displaying orders: ${err.message}</div>`;
    }
}

function getStatusBadge(status) {
    switch(status) {
        case 'DELIVERED': return 'bg-success';
        case 'SHIPPED': return 'bg-info';
        case 'PROCESSING': return 'bg-primary';
        case 'CANCELLED': return 'bg-danger';
        default: return 'bg-secondary';
    }
}

function getProgressWidth(status) {
    if (status === 'PENDING') return 5;
    if (status === 'CONFIRMED') return 20;
    if (status === 'PROCESSING') return 40;
    if (status === 'SHIPPED') return 70; // Dispatched
    if (status === 'DELIVERED') return 100;
    return 0;
}

function getStatusDisplay(status) {
    const statusMap = {
        'PENDING': 'Pending',
        'CONFIRMED': 'Confirmed',
        'PROCESSING': 'Processing',
        'SHIPPED': 'Dispatched',
        'DELIVERED': 'Delivered',
        'CANCELLED': 'Cancelled',
        'RETURNED': 'Returned'
    };
    return statusMap[status] || status;
}

function getStatusColor(status) {
    switch(status) {
        case 'DELIVERED': return 'success';
        case 'SHIPPED': return 'info';
        case 'PROCESSING': return 'primary';
        case 'CONFIRMED': return 'secondary';
        case 'CANCELLED': return 'danger';
        case 'RETURNED': return 'warning';
        default: return 'secondary';
    }
}

// --- Dual Rating System ---

function openReviewModal(orderId, prodId, sellerId) {
    selectedOrderForReview = { orderId, prodId, sellerId };
    // Reset Stars
    resetStars('prod-stars');
    resetStars('seller-stars');
    document.getElementById('rate-comment').value = '';
    new bootstrap.Modal(document.getElementById('ratingModal')).show();
}

// Star Interaction
document.querySelectorAll('.star-rating i').forEach(star => {
    star.addEventListener('click', function() {
        const rating = this.dataset.value;
        const parent = this.parentElement;
        parent.dataset.rating = rating;
        
        // Update UI
        Array.from(parent.children).forEach(s => {
            s.classList.remove('fas');
            s.classList.add('far');
            if (s.dataset.value <= rating) {
                s.classList.remove('far');
                s.classList.add('fas');
            }
        });
    });
});

function resetStars(id) {
    const parent = document.getElementById(id);
    parent.dataset.rating = 0;
    Array.from(parent.children).forEach(s => {
        s.classList.remove('fas');
        s.classList.add('far');
    });
}

async function submitReview() {
    if (!selectedOrderForReview) return;
    
    const prodRating = document.getElementById('prod-stars').dataset.rating || 0;
    const sellerRating = document.getElementById('seller-stars').dataset.rating || 0;
    const comment = document.getElementById('rate-comment').value;

    if (prodRating == 0 || sellerRating == 0) {
        alert('Please rate both Product and Seller.');
        return;
    }

    const payload = {
        orderId: selectedOrderForReview.orderId,
        productId: selectedOrderForReview.prodId,
        sellerId: selectedOrderForReview.sellerId,
        buyerId: getCurrentUser().id,
        productRating: parseInt(prodRating),
        sellerRating: parseInt(sellerRating),
        comment: comment
    };

    try {
        await apiRequest('/orders/review', 'POST', payload);
        showToast('Review submitted! Ratings updated.');
        bootstrap.Modal.getInstance(document.getElementById('ratingModal')).hide();
    } catch (e) {}
}

// Profile Form Submit Handler
document.getElementById('profile-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const user = getCurrentUser();
    if (!user) return;
    
    const fullName = document.getElementById('prof-name').value;
    const email = document.getElementById('prof-email').value;
    const phone = document.getElementById('prof-phone').value;
    const address = document.getElementById('prof-address').value;
    const oldPassword = document.getElementById('prof-old-pass').value;
    const newPassword = document.getElementById('prof-new-pass').value;
    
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
        saveUser(user);
        
        showToast('Profile updated successfully!');
        
        // Clear password fields
        document.getElementById('prof-old-pass').value = '';
        document.getElementById('prof-new-pass').value = '';
        
    } catch (e) {
        console.error('Error updating profile:', e);
    }
});

// --- Track Order by ID ---
async function trackOrderById(orderId = null) {
    const orderIdInput = orderId || document.getElementById('track-order-id').value;
    if (!orderIdInput) {
        showToast('Please enter an Order ID', 'error');
        return;
    }
    
    // Switch to track tab first
    const trackLink = document.querySelector('.list-group-item[onclick*="track"]');
    if (trackLink) {
        showTab('track', trackLink);
    }
    
    // If orderId was provided, also set it in the input field
    if (orderId) {
        document.getElementById('track-order-id').value = orderId;
    }
    
    try {
        const order = await apiRequest(`/orders/track/${orderIdInput}`);
        renderTrackResult(order);
    } catch (e) {
        document.getElementById('track-result-container').innerHTML = 
            `<div class="alert alert-danger">Error: ${e.message || 'Order not found'}</div>`;
    }
}

function renderTrackResult(order) {
    const container = document.getElementById('track-result-container');
    const progressWidth = getProgressWidth(order.status);
    
    container.innerHTML = `
        <div class="card shadow-sm border-0">
            <div class="card-header bg-primary text-white">
                <h5 class="mb-0">Order #${order.id} - Tracking Details</h5>
            </div>
            <div class="card-body">
                <div class="row mb-4">
                    <div class="col-md-6">
                        <strong>Order Date:</strong> ${formatDate(order.createdAt)}<br>
                        <strong>Status:</strong> <span class="badge ${getStatusBadge(order.status)}">${getStatusDisplay(order.status)}</span><br>
                        <strong>Payment Method:</strong> ${order.paymentMethod}<br>
                        <strong>Shipping Address:</strong> ${order.shippingAddress}
                    </div>
                    <div class="col-md-6">
                        <strong>Total Amount:</strong> <span class="text-success fw-bold">${formatCurrency(order.totalAmount)}</span><br>
                        <strong>Estimated Delivery:</strong> ${formatDate(order.estimatedDelivery)}<br>
                        ${order.status === 'SHIPPED' ? '<span class="badge bg-info mt-2"><i class="fas fa-truck me-1"></i> Your order has been dispatched!</span>' : ''}
                    </div>
                </div>
                
                <!-- Enhanced Progress Bar -->
                <div class="mb-4">
                    <div class="d-flex justify-content-between small text-muted mb-2">
                        <span class="${order.status === 'PENDING' || order.status === 'CONFIRMED' || order.status === 'PROCESSING' || order.status === 'SHIPPED' || order.status === 'DELIVERED' ? 'fw-bold text-success' : ''}">Placed</span>
                        <span class="${order.status === 'PROCESSING' || order.status === 'SHIPPED' || order.status === 'DELIVERED' ? 'fw-bold text-success' : ''}">Processing</span>
                        <span class="${order.status === 'SHIPPED' || order.status === 'DELIVERED' ? 'fw-bold text-success' : ''}">Dispatched</span>
                        <span class="${order.status === 'DELIVERED' ? 'fw-bold text-success' : ''}">Delivered</span>
                    </div>
                    <div class="progress" style="height: 10px;">
                        <div class="progress-bar bg-success progress-bar-striped" style="width: ${progressWidth}%"></div>
                    </div>
                </div>
                
                <!-- Order Items -->
                <h6 class="mb-3">Order Items:</h6>
                <ul class="list-group">
                    ${order.orderItems.map(i => `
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
}

// --- Return Product ---
function openReturnModal(orderId) {
    document.getElementById('return-order-id').value = orderId;
    document.getElementById('return-reason').value = '';
    new bootstrap.Modal(document.getElementById('returnModal')).show();
}

async function submitReturnRequest() {
    const orderId = document.getElementById('return-order-id').value;
    const reason = document.getElementById('return-reason').value;
    
    if (!reason.trim()) {
        showToast('Please provide a return reason', 'error');
        return;
    }
    
    const user = getCurrentUser();
    try {
        await apiRequest('/orders/return', 'POST', {
            orderId: parseInt(orderId),
            buyerId: user.id,
            reason: reason
        });
        showToast('Return request submitted successfully!');
        bootstrap.Modal.getInstance(document.getElementById('returnModal')).hide();
        loadReturnRequests();
        loadOrderHistory(); // Refresh order history
    } catch (e) {
        showToast(e.message || 'Error submitting return request', 'error');
    }
}

// --- Load Return Requests ---
async function loadReturnRequests() {
    const user = getCurrentUser();
    try {
        const returns = await apiRequest(`/orders/returns?buyerId=${user.id}`);
        renderReturnRequests(returns);
    } catch (e) {
        document.getElementById('returns-container').innerHTML = 
            `<div class="alert alert-danger">Failed to load return requests.</div>`;
    }
}

function renderReturnRequests(returns) {
    const container = document.getElementById('returns-container');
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
                    <p><strong>Reason:</strong> ${r.reason}</p>
                    ${r.processedAt ? `<small class="text-muted">Processed: ${formatDate(r.processedAt)}</small>` : ''}
                </div>
            </div>
        `;
    }).join('');
}

