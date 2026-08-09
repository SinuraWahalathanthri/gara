
async function adminSignIn() {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    let email = document.getElementById("email");
    let password = document.getElementById("password");

    const userLoginObj = {
        email: email.value,
        password: password.value
    }

    try {
        const response = await fetch("http://localhost:8080/gara/api/admin/login",{
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(userLoginObj)
        });


        if (response.ok) {
            const data = await response.json();
            if(data.status){
                Notiflix.Report.success(
                    "GA•RA Jewelry",
                    data.message,
                    'Okay',
                    () => {
                        window.location = "admin-dashboard.html"
                    },
                );

            }else{
                Notiflix.Notify.failure(data.message,{
                    position:'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Login failed! Please try again",{
                position:'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message,{
            position:'center-top'
        });
    }finally {
        Notiflix.Loading.remove(1000);
    }
}

let orderStatusList = [];
let allOrders = [];

window.addEventListener("load", async () => {
    await loadOrderStatuses();
    populateOrderStatusFilter();
    await loadOrders();
});

async function loadOrderStatuses() {
    try {
        const response = await fetch("http://localhost:8080/gara/api/data/statuses");
        const data = await response.json();
        orderStatusList = data.statuses || [];
    } catch (e) {
        Notiflix.Notify.failure(e.message);
    }
}

function populateOrderStatusFilter() {
    const filterSelect = document.getElementById("orderStatusFilter");

    filterSelect.innerHTML = `<option value="">All Statuses</option>` +
        orderStatusList.map(s => `<option value="${s.name}">${s.name}</option>`).join("");
}

async function loadOrders() {
    try {
        Notiflix.Loading.pulse("Loading Orders...");

        const response = await fetch(
            "http://localhost:8080/gara/api/admin/orders",
            {
                method: "GET",
                credentials: "include"
            }
        );

        const data = await response.json();

        if (data.status) {
            allOrders = data.orders;
            renderOrders(allOrders);
            updateOrderStats(allOrders);
        } else {
            Notiflix.Notify.failure(data.message);
        }

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    } finally {
        Notiflix.Loading.remove();
    }
}

function filterOrders() {
    const keyword = document.getElementById("orderSearchInput").value.trim().toLowerCase();
    const statusFilter = document.getElementById("orderStatusFilter").value;

    const filtered = allOrders.filter(order => {
        const matchesKeyword = !keyword ||
            String(order.orderId).includes(keyword) ||
            order.customer.toLowerCase().includes(keyword);

        const matchesStatus = !statusFilter || order.status === statusFilter;

        return matchesKeyword && matchesStatus;
    });

    renderOrders(filtered);
}

function statusOptionsHtml(currentStatus) {
    return orderStatusList
        .map(s => `<option value="${s.name}" ${s.name === currentStatus ? "selected" : ""}>${s.name}</option>`)
        .join("");
}

function renderOrders(orders) {

    const tableBody = document.getElementById("ordersTableBody");

    tableBody.innerHTML = "";

    if (orders.length === 0) {
        tableBody.innerHTML = `<tr><td colspan="7" class="report-empty">No orders match your search</td></tr>`;
        return;
    }

    orders.forEach(order => {

        const customerInitial = order.customer.charAt(0).toUpperCase();

        const formattedDate = new Date(order.createdAt)
            .toLocaleDateString("en-GB", {
                day: "2-digit",
                month: "short",
                year: "numeric"
            });

        const statusClass = `status-${order.status.toLowerCase()}`;

        const itemsHtml = order.items
            .slice(0, 3)
            .map(item => `
        <div class="order-item-preview">
            <img src="${item.image}"
                 class="item-thumb"
                 alt="${item.title}">
            <span class="item-name">${item.title}</span>
        </div>
    `)
            .join("");

        tableBody.innerHTML += `
            <tr class="order-row">

                <td>
                    <span class="order-id">#${order.orderId}</span>
                </td>

                <td>
                    <div class="customer-cell">
                        <div class="customer-avatar">
                            ${customerInitial}
                        </div>
                        <div>
                            <div class="customer-name">
                                ${order.customer}
                            </div>
                        </div>
                    </div>
                </td>

              <td>
    <div class="items-preview-list">
        ${itemsHtml}

        ${order.items.length > 3
            ? `<span class="items-count">
                    +${order.items.length - 3} more
               </span>`
            : ""}
    </div>
</td>

                <td>
                    <span class="order-date-cell">
                        ${formattedDate}
                    </span>
                </td>

                <td>
                    <span class="order-total-cell">
                        Rs ${Number(order.total).toLocaleString(undefined, {
            minimumFractionDigits: 2,
            maximumFractionDigits: 2
        })}
                    </span>
                </td>

                <td>
                    <span class="order-status-badge ${statusClass}" id="status-badge-${order.orderId}">
                        ${order.status}
                    </span>
                </td>

                <td>
                    <div class="row-actions">
                        <select class="status-select" onchange="changeOrderStatus(${order.orderId}, this)">
                            ${statusOptionsHtml(order.status)}
                        </select>
                    </div>
                </td>

            </tr>
        `;
    });
}

async function changeOrderStatus(orderId, selectElement) {
    const newStatus = selectElement.value;

    try {
        Notiflix.Loading.pulse("Updating status...");

        const response = await fetch(
            `http://localhost:8080/gara/api/admin/orders/${orderId}/status`,
            {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json"
                },
                credentials: "include",
                body: JSON.stringify({status: newStatus})
            }
        );

        const data = await response.json();

        if (data.status) {
            const badge = document.getElementById(`status-badge-${orderId}`);
            badge.className = `order-status-badge status-${newStatus.toLowerCase()}`;
            badge.textContent = newStatus;
            Notiflix.Notify.success(data.message);
        } else {
            Notiflix.Notify.failure(data.message);
        }

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    } finally {
        Notiflix.Loading.remove();
    }
}

function updateOrderStats(orders) {

    document.getElementById("stat-total").textContent =
        orders.length;

    document.getElementById("stat-pending").textContent =
        orders.filter(o => o.status.toLowerCase() === "pending").length;

    document.getElementById("stat-processing").textContent =
        orders.filter(o => o.status.toLowerCase() === "completed").length;
}
