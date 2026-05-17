// Products Logic (Home Page)

let allProducts = [];

document.addEventListener('DOMContentLoaded', () => {
    loadCategories();
    loadProducts();
});

async function loadCategories() {
    const filter = document.getElementById('category-filter');
    if (!filter) {
        console.error('Category filter element not found');
        return;
    }
    
    try {
        const categories = await apiRequest('/dashboard/categories');
        if (Array.isArray(categories)) {
            categories.forEach(cat => {
                const option = document.createElement('option');
                option.value = cat.id;
                option.textContent = cat.name;
                filter.appendChild(option);
            });
            filter.addEventListener('change', filterProducts);
        }
    } catch (e) {
        console.error('Failed to load categories:', e);
    }
}

async function loadProducts() {
    const grid = document.getElementById('products-grid');
    if (!grid) {
        console.error('Products grid element not found');
        return;
    }
    
    try {
        allProducts = await apiRequest('/products');
        if (Array.isArray(allProducts) && allProducts.length > 0) {
            renderGrid(allProducts);
        } else {
            grid.innerHTML = `<div class="col-12 text-center py-5 text-muted">No products available at the moment.</div>`;
        }
    } catch (e) {
        console.error('Error loading products:', e);
        grid.innerHTML = `<div class="col-12 text-center py-5 text-danger">Failed to load products. Please try again later.</div>`;
    }
}

function renderGrid(products) {
    const grid = document.getElementById('products-grid');
    if (!grid) {
        console.error('Products grid element not found');
        return;
    }
    
    if (!Array.isArray(products) || products.length === 0) {
        grid.innerHTML = `<div class="col-12 text-center py-5 text-muted">No products found matching your criteria.</div>`;
        return;
    }

    grid.innerHTML = products.map(p => {
        const safeName = (p.name || '').replace(/'/g, "\\'").replace(/"/g, '&quot;');
        const price = parseFloat(p.price) || 0;
        const rating = parseFloat(p.productRating) || 0;
        const stock = parseInt(p.stockQuantity) || 0;
        const imageUrl = p.imageUrl || 'https://via.placeholder.com/300';
        // Encode the image URL to handle special characters like quotes, spaces, etc.
        const encodedImageUrl = encodeURI(imageUrl);
        const description = (p.description || '').substring(0, 100) + (p.description && p.description.length > 100 ? '...' : '');
        
        return `
        <div class="col-md-6 col-lg-3 mb-4">
            <div class="card h-100 shadow-sm">
                <div class="product-img-container p-3 bg-light">
                    <img src="${encodedImageUrl}" alt="${safeName}" class="img-fluid" style="max-height: 150px; object-fit: contain;" onerror="this.src='https://via.placeholder.com/300?text=Image+Not+Found'">
                </div>
                <div class="card-body d-flex flex-column">
                    <h5 class="card-title text-truncate" title="${safeName}">${safeName}</h5>
                    <p class="card-text small text-muted flex-grow-1">${description}</p>
                    <div class="d-flex justify-content-between align-items-center mt-auto">
                        <h5 class="mb-0 text-success fw-bold">Rs ${price.toFixed(2)}</h5>
                        <span class="text-warning small"><i class="fas fa-star"></i> ${rating.toFixed(1)}</span>
                    </div>
                </div>
                <div class="card-footer bg-white border-top-0 pb-3">
                    ${(() => {
                        try {
                            const user = typeof getCurrentUser === 'function' ? getCurrentUser() : null;
                            if (user && user.role === 'ADMIN') {
                                return '<button class="btn btn-outline-secondary w-100" disabled>Admin View Only</button>';
                            }
                            if (user && user.role === 'SELLER') {
                                return '<button class="btn btn-outline-secondary w-100" disabled><i class="fas fa-info-circle"></i> View Only - Sellers cannot shop</button>';
                            }
                        } catch(e) {}
                        return `<button onclick="addToCart(${p.id}, '${safeName}', ${price})" 
                                class="btn btn-outline-green w-100" ${stock === 0 ? 'disabled' : ''}>
                            ${stock > 0 ? '<i class="fas fa-cart-plus"></i> Add to Cart' : 'Out of Stock'}
                        </button>`;
                    })()}
                </div>
            </div>
        </div>
    `;
    }).join('');
}

function filterProducts() {
    const search = document.getElementById('search-input').value.toLowerCase();
    const catId = document.getElementById('category-filter').value;
    const minPrice = parseFloat(document.getElementById('min-price').value) || 0;

    const filtered = allProducts.filter(p => {
        const matchesSearch = p.name.toLowerCase().includes(search);
        const matchesCat = catId ? p.categoryId == catId : true;
        const matchesPrice = p.price >= minPrice;
        return matchesSearch && matchesCat && matchesPrice;
    });

    renderGrid(filtered);
}

// Search Input Listener
document.getElementById('search-input')?.addEventListener('input', filterProducts);

async function addToCart(id, name, price) {
    const user = getCurrentUser();
    if (!user) {
        showToast('Please login to shop!', 'error');
        setTimeout(() => window.location.href = 'auth.html', 1000);
        return;
    }
    
    // Admin and Seller cannot add to cart - only buyers can shop
    if (user.role === 'ADMIN') {
        showToast('Admins cannot shop. Please use a buyer account.', 'error');
        return;
    }
    
    if (user.role === 'SELLER') {
        showToast('Sellers cannot shop. Please use a buyer account to make purchases.', 'error');
        return;
    }

    try {
        // Add to database cart
        await apiRequest('/cart/add', 'POST', {
            userId: user.id,
            productId: id,
            quantity: 1
        });
        
        // Also update localStorage for frontend display
        let cart = JSON.parse(localStorage.getItem('bazaar_cart') || '[]');
        const existing = cart.find(item => item.productId === id);
        
        if (existing) {
            existing.quantity++;
        } else {
            cart.push({ productId: id, productName: name, price: price, quantity: 1 });
        }
        
        localStorage.setItem('bazaar_cart', JSON.stringify(cart));
        updateCartBadge();
        showToast(`${name} added to cart!`);
    } catch (e) {
        console.error('Error adding to cart:', e);
        showToast('Failed to add to cart', 'error');
    }
}
