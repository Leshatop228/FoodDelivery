const ADMIN_AUTH = {
    username: 'admin@example.com',
    password: 'admin'
};

const API = {
    menu: '/api/menu',
    orders: '/api/orders',
    deliveries: '/api/deliveries'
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

function showAlert(msg, isError = false) {
    const el = document.getElementById('alert');
    el.textContent = msg;
    el.className = 'alert ' + (isError ? 'err' : 'ok');
    setTimeout(() => el.classList.add('hidden'), 4000);
}

let menuItems = [];

async function loadMenu() {
    const res = await fetch(API.menu);
    menuItems = await res.json();
    document.getElementById('admin-menu-body').innerHTML = menuItems.map(item => `
        <tr>
            <td>${item.id}</td>
            <td>${esc(item.name)}</td>
            <td>${esc(item.price)} ₽</td>
            <td class="row">
                <button class="btn" onclick="editItem(${item.id})">Изм.</button>
                <button class="btn danger" onclick="deleteItem(${item.id})">Удал.</button>
            </td>
        </tr>
    `).join('');
}

window.editItem = function(id) {
    const item = menuItems.find(m => m.id === id);
    if (!item) return;
    document.getElementById('item-id').value = item.id;
    document.getElementById('item-name').value = item.name;
    document.getElementById('item-calories').value = item.calories;
    document.getElementById('item-price').value = item.price;
};

window.deleteItem = async function(id) {
    const res = await fetch(`${API.menu}/${id}`, { method: 'DELETE', headers: authHeaders() });
    if (res.ok) { showAlert('Блюдо удалено'); loadMenu(); }
    else showAlert('Не удалось удалить блюдо', true);
};

document.getElementById('menu-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('item-id').value;
    const payload = {
        name: document.getElementById('item-name').value,
        calories: Number(document.getElementById('item-calories').value),
        price: Number(document.getElementById('item-price').value)
    };

    const res = await fetch(id ? `${API.menu}/${id}` : API.menu, {
        method: id ? 'PATCH' : 'POST',
        headers: authHeaders(),
        body: JSON.stringify(payload)
    });

    if (res.ok) {
        showAlert(id ? 'Блюдо обновлено' : 'Блюдо добавлено');
        e.target.reset();
        document.getElementById('item-id').value = '';
        loadMenu();
    } else {
        const err = await res.json();
        showAlert(err.message || 'Ошибка сохранения', true);
    }
});

document.getElementById('reset-form').addEventListener('click', () => {
    document.getElementById('menu-form').reset();
    document.getElementById('item-id').value = '';
});

async function loadOrders() {
    const res = await fetch(API.orders, { headers: authHeaders() });
    if (!res.ok) return showAlert('Не удалось загрузить заказы', true);
    const orders = await res.json();
    document.getElementById('admin-orders-body').innerHTML = orders.map(o => {
        let action = '—';
        if (o.orderStatus === 'PAID') {
            action = `<button class="btn primary" onclick="assignCourier(${o.id})">Назначить курьера</button>`;
        } else if (o.orderStatus === 'PENDING_DELIVERY') {
            action = `<button class="btn primary" onclick="completeDelivery(${o.id})">Доставлено</button>`;
        }
        return `<tr>
            <td>#${o.id}</td>
            <td>${esc(o.address)}</td>
            <td>${esc(o.courierName) || '—'}</td>
            <td><span class="badge ${o.orderStatus}">${o.orderStatus}</span></td>
            <td>${action}</td>
        </tr>`;
    }).join('');
}

window.assignCourier = async function(orderId) {
    const courierName = prompt('Имя курьера:');
    if (!courierName) return;
    const etaMinutes = Number(prompt('Время доставки, минут:', '30'));
    if (!etaMinutes) return;

    const res = await fetch(API.deliveries, {
        method: 'POST',
        headers: authHeaders(),
        body: JSON.stringify({ orderId, courierName, etaMinutes })
    });
    if (res.ok) { showAlert(`Курьер назначен на заказ #${orderId}`); loadOrders(); }
    else { const err = await res.json(); showAlert(err.message || 'Ошибка', true); }
};

window.completeDelivery = async function(orderId) {
    const res = await fetch(`${API.deliveries}/${orderId}/complete`, {
        method: 'POST',
        headers: authHeaders()
    });
    if (res.ok) { showAlert(`Заказ #${orderId} доставлен`); loadOrders(); }
    else { const err = await res.json(); showAlert(err.message || 'Ошибка', true); }
};

document.getElementById('refresh-admin-orders').addEventListener('click', loadOrders);

loadMenu();
loadOrders();
