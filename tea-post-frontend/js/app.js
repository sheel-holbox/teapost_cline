/**
 * TeaPost — Frontend JavaScript
 * Handles product listing, cart management, and checkout.
 */

const API_BASE = 'http://localhost:8080/api';

// ---------- State ----------
let products = [];
let cart = [];

// ---------- DOM refs ----------
const productGrid = document.getElementById('product-grid');
const cartModal  = document.getElementById('cart-modal');
const cartItems  = document.getElementById('cart-items');
const cartCount  = document.getElementById('cart-count');
const cartTotal  = document.getElementById('cart-total');
const closeCart  = document.getElementById('close-cart');
const checkoutBtn = document.getElementById('checkout-btn');

// ---------- Fetch products ----------
async function loadProducts() {
    try {
        const res = await fetch(`${API_BASE}/products`);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        products = await res.json();
        renderProducts();
    } catch (err) {
        productGrid.innerHTML = `<p style="color:red">Failed to load products: ${err.message}</p>`;
    }
}

// ---------- Render product cards ----------
function renderProducts() {
    productGrid.innerHTML = products.map(p => `
        <div class="product-card">
            <h3>${escapeHtml(p.name)}</h3>
            <div class="price">$${Number(p.price).toFixed(2)}</div>
            <p>${escapeHtml(p.description || '')}</p>
            <button onclick="addToCart(${p.id})">Add to Cart</button>
        </div>
    `).join('');
}

// ---------- Cart logic ----------
function addToCart(productId) {
    const product = products.find(p => p.id === productId);
    if (!product) return;

    const existing = cart.find(c => c.id === productId);
    if (existing) {
        existing.qty += 1;
    } else {
        cart.push({ ...product, qty: 1 });
    }
    updateCartUI();
}

function removeFromCart(productId) {
    cart = cart.filter(c => c.id !== productId);
    updateCartUI();
}

function updateCartUI() {
    const totalItems = cart.reduce((sum, c) => sum + c.qty, 0);
    cartCount.textContent = totalItems;

    cartItems.innerHTML = cart.map(c => `
        <li>
            <span>${escapeHtml(c.name)} x${c.qty} — $${(c.price * c.qty).toFixed(2)}</span>
            <button onclick="removeFromCart(${c.id})">✕</button>
        </li>
    `).join('');

    const total = cart.reduce((sum, c) => sum + c.price * c.qty, 0);
    cartTotal.textContent = total.toFixed(2);
}

// ---------- Cart modal ----------
document.querySelector('nav a[href="#cart"]').addEventListener('click', (e) => {
    e.preventDefault();
    cartModal.classList.remove('hidden');
});

closeCart.addEventListener('click', (e) => {
    e.preventDefault();
    cartModal.classList.add('hidden');
});

cartModal.addEventListener('click', (e) => {
    if (e.target === cartModal) cartModal.classList.add('hidden');
});

// ---------- Checkout ----------
checkoutBtn.addEventListener('click', async () => {
    if (cart.length === 0) {
        alert('Your cart is empty!');
        return;
    }
    // For demo: register a guest user on-the-fly
    try {
        const userRes = await fetch(`${API_BASE}/users/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                name: 'Guest',
                email: `guest_${Date.now()}@teapost.demo`
            })
        });
        const user = await userRes.json();

        const orderRes = await fetch(`${API_BASE}/orders`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                userId: user.id,
                items: cart.map(c => ({ productId: c.id, quantity: c.qty }))
            })
        });

        if (!orderRes.ok) {
            const msg = await orderRes.text();
            throw new Error(msg);
        }

        const order = await orderRes.json();
        alert(`Order placed! ID: ${order.id} — Total: $${Number(order.totalAmount).toFixed(2)}`);
        cart = [];
        updateCartUI();
        cartModal.classList.add('hidden');
    } catch (err) {
        alert(`Checkout failed: ${err.message}`);
    }
});

// ---------- Helpers ----------
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ---------- Init ----------
loadProducts();
