// ── CONFIG ────────────────────────────────────────────────────────────────────
const API = '';

// tracks whether "Confirm Order" triggered the login modal
let _confirmAfterLogin = false;

// ── ON PAGE LOAD ──────────────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    checkSession();
    loadProducts();
    loadBasket();
});

// ── CHECK SESSION ─────────────────────────────────────────────────────────────
// GET /api/auth/me → update top bar
async function checkSession() {
    try {
        const response = await fetch(`${API}/api/auth/me`);
        const text = await response.text();
        const loggedIn = text.startsWith('Logged in as:');
        const isAdmin  = loggedIn && text.includes('(ADMIN)');
        document.getElementById('auth-status').textContent = loggedIn ? text : 'Not logged in';
        document.getElementById('btn-open-login').style.display = loggedIn ? 'none' : 'inline-block';
        document.getElementById('btn-logout').style.display     = loggedIn ? 'inline-block' : 'none';
        document.getElementById('admin-panel').style.display    = isAdmin  ? 'block' : 'none';
    } catch (err) { /* ignore */ }
}

// ── LOGIN MODAL ───────────────────────────────────────────────────────────────
function openLoginModal() {
    _confirmAfterLogin = false;
    document.getElementById('modal-email').value    = '';
    document.getElementById('modal-password').value = '';
    document.getElementById('modal-error').style.display = 'none';
    document.getElementById('login-modal').style.display = 'flex';
    document.getElementById('modal-email').focus();
}

function closeLoginModal() {
    _confirmAfterLogin = false;
    document.getElementById('login-modal').style.display = 'none';
}

// close modal when clicking on the dark overlay (outside the box)
document.addEventListener('DOMContentLoaded', () => {
    document.getElementById('login-modal').addEventListener('click', function(e) {
        if (e.target === this) closeLoginModal();
    });
});

async function submitLogin() {
    const email    = document.getElementById('modal-email').value.trim();
    const password = document.getElementById('modal-password').value;
    const errEl    = document.getElementById('modal-error');

    errEl.style.display = 'none';

    if (!email || !password) {
        errEl.textContent = 'Please enter your email and password.';
        errEl.style.display = 'block';
        return;
    }

    try {
        const response = await fetch(`${API}/api/auth/login`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify({ email, password })
        });

        const text = await response.text();

        if (!response.ok) {
            errEl.textContent = text || 'Login failed. Check your email and password.';
            errEl.style.display = 'block';
            return;
        }

        // ── login succeeded ──────────────────────────────────────
        closeLoginModal();
        checkSession();
        showMessage(text, 'success');

        // if the user clicked "Confirm Order" before logging in,
        // finish the purchase now — basket is preserved in the DB
        if (_confirmAfterLogin) {
            _confirmAfterLogin = false;
            doConfirmBasket();
        }

    } catch (err) {
        errEl.textContent = 'Server error. Please try again.';
        errEl.style.display = 'block';
    }
}

// ── LOGOUT ────────────────────────────────────────────────────────────────────
async function logout() {
    try { await fetch(`${API}/api/auth/logout`, { method: 'POST' }); }
    catch (err) { /* ignore */ }
    checkSession();
    showMessage('Logged out successfully.', 'success');
}

// ── LOAD PRODUCTS ─────────────────────────────────────────────────────────────
async function loadProducts() {
    try {
        const response = await fetch(`${API}/api/products/all`);
        const products = await response.json();

        const tbody = document.getElementById('products-body');
        tbody.innerHTML = '';

        products.forEach(p => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${p.name}</td>
                <td>€${p.sellPrice.toFixed(2)}</td>
                <td>
                    ${p.available
                        ? p.quantity
                        : '<span class="badge-out">Out of stock</span>'}
                </td>
                <td>
                    <input type="number" id="qty-${p.id}"
                           value="1" min="1" max="${p.quantity}"
                           ${!p.available ? 'disabled' : ''}>
                </td>
                <td>
                    <button class="btn-add"
                            onclick="addToBasket(${p.id})"
                            ${!p.available ? 'disabled' : ''}>
                        Add
                    </button>
                </td>`;
            tbody.appendChild(row);
        });

    } catch (err) {
        showMessage('Could not load products. Is the server running?', 'error');
    }
}

// ── ADD TO BASKET ─────────────────────────────────────────────────────────────
async function addToBasket(productId) {
    const qty = parseInt(document.getElementById(`qty-${productId}`).value);

    if (!qty || qty < 1) {
        showMessage('Please enter a valid quantity.', 'error');
        return;
    }

    try {
        const response = await fetch(
            `${API}/api/basket/add?productId=${productId}&quantity=${qty}`,
            { method: 'POST' }
        );

        if (!response.ok) {
            const text = await response.text();
            showMessage(text || 'Could not add product.', 'error');
            return;
        }

        showMessage('Product added to basket!', 'success');
        loadBasket();
        loadProducts();

    } catch (err) {
        showMessage('Server error while adding to basket.', 'error');
    }
}

// ── LOAD BASKET ───────────────────────────────────────────────────────────────
async function loadBasket() {
    const tbody      = document.getElementById('basket-body');
    const total      = document.getElementById('basket-total');
    const btnConfirm = document.getElementById('btn-confirm');

    try {
        const response = await fetch(`${API}/api/basket`);

        if (!response.ok) {
            tbody.innerHTML = '<tr><td colspan="4" style="color:#aaa;">Basket is empty</td></tr>';
            total.textContent = 'Total: €0.00';
            btnConfirm.disabled = true;
            return;
        }

        const basket = await response.json();

        if (!basket.items || basket.items.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" style="color:#aaa;">Basket is empty</td></tr>';
            total.textContent = 'Total: €0.00';
            btnConfirm.disabled = true;
            return;
        }

        tbody.innerHTML = '';
        basket.items.forEach(item => {
            const subtotal = item.unitPrice * item.quantity;
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${item.product.name}</td>
                <td>${item.quantity}</td>
                <td>€${item.unitPrice.toFixed(2)}</td>
                <td>€${subtotal.toFixed(2)}</td>
                <td>
                    <button class="btn-remove" title="Remove"
                            onclick="removeFromBasket(${item.id})">&#x2715;</button>
                </td>`;
            tbody.appendChild(row);
        });

        total.textContent = `Total: €${basket.total.toFixed(2)}`;
        btnConfirm.disabled = false;

    } catch (err) {
        tbody.innerHTML = '<tr><td colspan="4" style="color:#aaa;">Basket is empty</td></tr>';
        total.textContent = 'Total: €0.00';
        btnConfirm.disabled = true;
    }
}

// ── REMOVE ITEM FROM BASKET ─────────────────────────────────────────────
async function removeFromBasket(itemId) {
    try {
        const response = await fetch(`${API}/api/basket/remove/${itemId}`, { method: 'DELETE' });
        if (!response.ok) {
            const text = await response.text();
            showMessage(text || 'Could not remove item.', 'error');
            return;
        }
        loadBasket();
        loadProducts();   // stock numbers may update
    } catch (err) {
        showMessage('Server error while removing item.', 'error');
    }
}

// ── CONFIRM ORDER ─────────────────────────────────────────────────────────────
// Entry point from the "Confirm Order" button.
// If not logged in → open login modal; after login, doConfirmBasket() is called automatically.
async function confirmBasket() {
    if (!confirm('Confirm the order? This will complete the purchase.')) return;

    // check login status first
    try {
        const me = await fetch(`${API}/api/auth/me`);
        const text = await me.text();
        if (!text.startsWith('Logged in as:')) {
            // not logged in → open modal, and set flag to confirm after login
            _confirmAfterLogin = true;
            document.getElementById('modal-email').value    = '';
            document.getElementById('modal-password').value = '';
            document.getElementById('modal-error').style.display = 'none';
            document.getElementById('login-modal').style.display = 'flex';
            document.getElementById('modal-email').focus();
            return;
        }
    } catch (err) { /* continue — let the server decide */ }

    doConfirmBasket();
}

// Performs the actual POST /api/basket/confirm
async function doConfirmBasket() {
    try {
        const response = await fetch(`${API}/api/basket/confirm`, { method: 'POST' });

        if (!response.ok) {
            const text = await response.text();
            if (response.status === 401) {
                // shouldn't normally happen here, but handle gracefully
                _confirmAfterLogin = true;
                document.getElementById('login-modal').style.display = 'flex';
            } else {
                showMessage(text || 'Could not confirm order.', 'error');
            }
            return;
        }

        const sales = await response.json();
        showMessage(`Order confirmed! ${sales.length} sale(s) recorded.`, 'success');
        loadBasket();
        loadProducts();

    } catch (err) {
        showMessage('Server error while confirming order.', 'error');
    }
}

// ── HELPER: show status message ───────────────────────────────────────────────
function showMessage(text, type) {
    const el = document.getElementById('message');
    el.textContent = text;
    el.className = type;
    el.style.display = 'block';
    setTimeout(() => { el.style.display = 'none'; }, 4000);
}
// ── ADMIN: Add Product ───────────────────────────────────────────────────────────────
async function addProduct() {
    const name  = document.getElementById('ap-name').value.trim();
    const buy   = parseFloat(document.getElementById('ap-buy').value);
    const sell  = parseFloat(document.getElementById('ap-sell').value);
    const qty   = parseInt(document.getElementById('ap-qty').value);

    if (!name || isNaN(buy) || isNaN(sell) || isNaN(qty)) {
        showMessage('Please fill in all product fields.', 'error');
        return;
    }

    try {
        const response = await fetch(`${API}/api/products/create`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify({ name, buyPrice: buy, sellPrice: sell, quantity: qty })
        });

        if (!response.ok) {
            const text = await response.text();
            showMessage(text || 'Failed to add product.', 'error');
            return;
        }

        showMessage(`Product "${name}" added successfully!`, 'success');
        document.getElementById('ap-name').value = '';
        document.getElementById('ap-buy').value  = '';
        document.getElementById('ap-sell').value = '';
        document.getElementById('ap-qty').value  = '';
        loadProducts();
    } catch (err) {
        showMessage('Server error while adding product.', 'error');
    }
}
