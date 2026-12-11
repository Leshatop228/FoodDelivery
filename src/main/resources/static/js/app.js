const API = {
    menu: '/api/menu',
    orders: '/api/orders',
    payments: '/api/payments'
};

function authHeaders() {
    return {
        'Content-Type': 'application/json',
        'Authorization': localStorage.getItem('auth') || ''
    };
}

function esc(value) {
    const div = document.createElement('div');
    div.textContent = value ?? '';
    return div.innerHTML;
}

let menuItems = [];
const cart = new Map();

function showAlert(msg, isError = false) {
    const el = document.getElementById('alert');
    el.textContent = msg;
    el.className = 'alert ' + (isError ? 'err' : 'ok');
    setTimeout(() => el.classList.add('hidden'), 4000);
}

function dishIcon(name) {
    const n = String(name).toLowerCase();
    if (n.includes('пицц')) return '🍕';
    if (n.includes('бургер')) return '🍔';
    if (n.includes('борщ') || n.includes('суп')) return '🍲';
    if (n.includes('салат') || n.includes('цезарь')) return '🥗';
    return '🍽️';
}

async function loadMenu() {
    const res = await fetch(API.menu);
    menuItems = await res.json();
    document.getElementById('menu-body').innerHTML = menuItems.map(item => `
        <article class="dish">
            <div class="dish-icon" aria-hidden="true">${dishIcon(item.name)}</div>
            <strong>${esc(item.name)}</strong>
            <span class="muted">${esc(item.calories)} ккал</span>
            <div class="dish-bottom"><b>${esc(item.price)} ₽</b><button class="btn primary" onclick="addToCart(${item.id})">+ В корзину</button></div>
        </article>
    `).join('');
}

window.addToCart = function(id) {
    const item = menuItems.find(m => m.id === id);
    if (!item) return;
    const entry = cart.get(id) || { item, quantity: 0 };
    entry.quantity += 1;
    cart.set(id, entry);
    renderCart();
};

window.removeFromCart = function(id) {
    cart.delete(id);
    renderCart();
};

function renderCart() {
    const list = document.getElementById('cart-list');
    let total = 0;
    if (cart.size === 0) {
        list.innerHTML = '<li class="muted">Корзина пуста</li>';
        document.getElementById('cart-total').textContent = '0';
        return;
    }
    list.innerHTML = Array.from(cart.values()).map(({ item, quantity }) => {
        total += item.price * quantity;
        return `<li>
            <span>${esc(item.name)} × ${quantity}</span>
            <span>${item.price * quantity} ₽ <button class="btn" onclick="removeFromCart(${item.id})">×</button></span>
        </li>`;
    }).join('');
    document.getElementById('cart-total').textContent = total.toFixed(2);
}

async function loadOrders() {
    const res = await fetch(API.orders, { headers: authHeaders() });
    if (!res.ok) return showAlert('Не удалось загрузить заказы. Проверьте логин и пароль в app.js', true);
    const orders = await res.json();
    document.getElementById('orders-body').innerHTML = orders.map(o => `
        <tr>
            <td>#${o.id}</td>
            <td>${esc(o.address)}</td>
            <td>${o.totalAmount ?? 0} ₽</td>
            <td>${esc(o.courierName) || '—'}</td>
            <td><span class="badge ${o.orderStatus}">${o.orderStatus}</span></td>
        </tr>
    `).join('');
}

document.getElementById('order-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    if (cart.size === 0) return showAlert('Добавьте хотя бы одно блюдо в корзину', true);

    const payload = {
        address: document.getElementById('address').value,
        items: Array.from(cart.values()).map(({ item, quantity }) => ({
            itemId: item.id,
            quantity
        }))
    };

    const res = await fetch(API.orders, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify(payload)
    });
    const order = await res.json();
    if (!res.ok) return showAlert(order.message || 'Ошибка при оформлении заказа', true);

    const payRes = await fetch(API.payments, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({
            orderId: order.id,
            method: document.getElementById('paymentMethod').value
        })
    });
    const pay = await payRes.json();

    cart.clear();
    renderCart();
    if (payRes.ok && pay.status === 'SUCCESS') {
        showAlert(`Заказ #${order.id} оплачен`);
    } else {
        showAlert(`Заказ #${order.id}: оплата отклонена`, true);
    }
    loadOrders();
});

document.getElementById('refresh-orders').addEventListener('click', loadOrders);

loadMenu();
loadOrders();
