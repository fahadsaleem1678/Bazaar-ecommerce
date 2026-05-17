// Cart & Checkout Logic

let cartItems = [];

document.addEventListener('DOMContentLoaded', () => {
    // Prevent admin and seller from accessing cart - only buyers can shop
    const user = getCurrentUser();
    if (user && user.role === 'ADMIN') {
        showToast('Admins cannot access the shopping cart.', 'error');
        setTimeout(() => window.location.href = 'admin.html', 1500);
        return;
    }
    if (user && user.role === 'SELLER') {
        showToast('Sellers cannot access the shopping cart. Please use a buyer account to shop.', 'error');
        setTimeout(() => window.location.href = 'dashboard.html', 1500);
        return;
    }
    loadCart();
    
    // Set up payment method change handler for checkout modal
    const checkoutModal = document.getElementById('checkoutModal');
    if (checkoutModal) {
        checkoutModal.addEventListener('shown.bs.modal', () => {
            setupPaymentMethodHandler();
            updateCardDetailsVisibility();
        });
    }
});

function loadCart() {
    cartItems = JSON.parse(localStorage.getItem('bazaar_cart') || '[]');
    renderCart();
}

function renderCart() {
    const container = document.getElementById('cart-items-container');
    
    if (cartItems.length === 0) {
        container.innerHTML = `
            <div class="text-center py-5">
                <i class="fas fa-shopping-cart fa-3x text-muted mb-3"></i>
                <h5>Your cart is empty</h5>
                <a href="index.html" class="btn btn-outline-primary mt-2">Start Shopping</a>
            </div>
        `;
        updateSummary(0);
        return;
    }

    let total = 0;
    container.innerHTML = cartItems.map((item, idx) => {
        const subtotal = item.price * item.quantity;
        total += subtotal;
        return `
            <div class="border-bottom p-3 d-flex align-items-center">
                <div class="bg-light rounded p-2 me-3 text-center" style="width:60px; height:60px;">
                    <i class="fas fa-box fa-2x text-muted"></i>
                </div>
                <div class="flex-grow-1">
                    <h6 class="mb-0">${item.productName}</h6>
                    <small class="text-muted">${formatCurrency(item.price)} each</small>
                </div>
                <div class="d-flex align-items-center mx-3">
                    <button class="btn btn-sm btn-light border" onclick="updateQty(${idx}, -1)">-</button>
                    <span class="mx-2 fw-bold">${item.quantity}</span>
                    <button class="btn btn-sm btn-light border" onclick="updateQty(${idx}, 1)">+</button>
                </div>
                <div class="fw-bold me-3">${formatCurrency(subtotal)}</div>
                <button class="btn btn-sm text-danger" onclick="removeItem(${idx})"><i class="fas fa-trash"></i></button>
            </div>
        `;
    }).join('');

    updateSummary(total);
}

function updateQty(idx, change) {
    cartItems[idx].quantity += change;
    if (cartItems[idx].quantity < 1) cartItems[idx].quantity = 1;
    saveCart();
}

function removeItem(idx) {
    cartItems.splice(idx, 1);
    saveCart();
}

function saveCart() {
    localStorage.setItem('bazaar_cart', JSON.stringify(cartItems));
    renderCart();
    updateCartBadge();
}

function updateSummary(subtotal) {
    document.getElementById('summary-subtotal').textContent = formatCurrency(subtotal);
    document.getElementById('summary-total').textContent = formatCurrency(subtotal); // Assuming no tax for demo
    document.getElementById('checkout-total').textContent = formatCurrency(subtotal);
}

// Checkout Process
function initiateCheckout() {
    const user = getCurrentUser();
    if (!user) {
        showToast('Please login to checkout', 'error');
        setTimeout(() => window.location.href = 'auth.html', 1500);
        return;
    }
    if (cartItems.length === 0) {
        showToast('Cart is empty', 'error');
        return;
    }
    
    new bootstrap.Modal(document.getElementById('checkoutModal')).show();
}

function setupPaymentMethodHandler() {
    const payMethodSelect = document.getElementById('pay-method');
    if (payMethodSelect) {
        // Remove existing listener if any, then add new one
        payMethodSelect.removeEventListener('change', handlePaymentMethodChange);
        payMethodSelect.addEventListener('change', handlePaymentMethodChange);
    }
}

function handlePaymentMethodChange() {
    updateCardDetailsVisibility();
}

function updateCardDetailsVisibility() {
    const payMethod = document.getElementById('pay-method').value;
    const cardDetails = document.getElementById('card-details');
    
    if (cardDetails) {
        if (payMethod === 'CASH_ON_DELIVERY') {
            cardDetails.style.display = 'none';
        } else {
            cardDetails.style.display = 'block';
        }
    }
}

async function processPayment() {
    const user = getCurrentUser();
    const address = document.getElementById('ship-address').value.trim();
    const method = document.getElementById('pay-method').value;

    if (!address) {
        showToast('Please provide a shipping address.', 'error');
        return;
    }

    if (cartItems.length === 0) {
        showToast('Your cart is empty. Please add items before checkout.', 'error');
        return;
    }

    // Disable button to prevent double submission
    const payButton = document.querySelector('#checkoutModal .btn-primary');
    if (payButton) {
        payButton.disabled = true;
        payButton.textContent = 'Processing...';
    }

    // 1. Sync Cart with Backend (UC005)
    // Clear existing cart in database and sync with localStorage
    try {
        // First, clear the backend cart
        try {
            await apiRequest(`/cart/clear?userId=${user.id}`, 'DELETE');
        } catch (e) {
            // Ignore if clear fails (cart might be empty)
        }
        
        // Add all items from localStorage to backend cart
        for (const item of cartItems) {
            try {
                await apiRequest('/cart/add', 'POST', {
                    userId: user.id,
                    productId: item.productId,
                    quantity: item.quantity
                });
            } catch (e) {
                console.error('Error adding item to cart:', e);
                // Continue with other items
            }
        }

        // 2. Checkout (UC006)
        const order = await apiRequest('/orders/checkout', 'POST', {
            buyerId: user.id,
            shippingAddress: address,
            paymentMethod: method
        });

        // Success
        bootstrap.Modal.getInstance(document.getElementById('checkoutModal')).hide();
        
        // Clear Cart
        localStorage.removeItem('bazaar_cart');
        updateCartBadge();
        renderCart();

        // Show Receipt
        document.getElementById('receipt-id').textContent = `#${order.id}`;
        document.getElementById('receipt-amount').textContent = formatCurrency(order.totalAmount);
        
        // Update status badge
        const statusBadge = document.getElementById('receipt-status');
        if (statusBadge) {
            const status = order.status || 'CONFIRMED';
            statusBadge.textContent = status;
            statusBadge.className = 'badge ' + (status === 'CONFIRMED' ? 'bg-success' : 
                                                      status === 'PROCESSING' ? 'bg-primary' : 
                                                      status === 'SHIPPED' ? 'bg-info' : 'bg-success');
        }
        
        new bootstrap.Modal(document.getElementById('successModal')).show();

    } catch (e) {
        // Re-enable button on error
        if (payButton) {
            payButton.disabled = false;
            payButton.textContent = 'Pay Now';
        }
        showToast(e.message || 'Error processing payment. Please try again.', 'error');
        console.error('Checkout error:', e);
    }
}
