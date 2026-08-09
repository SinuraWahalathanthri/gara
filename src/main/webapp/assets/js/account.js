window.addEventListener("load", async () => {
    Notiflix.Loading.pulse("Data is loading", {
        clickToClose: false,
        svgColor: '#222'
    });

    try {
        await getCities();
        await loadUserData();
    } finally {
        Notiflix.Loading.remove();
    }
});

function showSection(event, sectionName) {
    event.preventDefault();

    document.querySelectorAll('.content-section').forEach(section => {
        section.classList.remove('active');
    });

    document.querySelectorAll('.nav-link-custom').forEach(link => {
        link.classList.remove('active');
    });

    const sectionMap = {
        'profile': 'profileSection',
        'add-jewelry': 'addJewelrySection',
        'listings': 'listingsSection',
        'orders': 'ordersSection',
        'addresses': 'addressesSection'
    };

    const section = document.getElementById(sectionMap[sectionName]);
    if (section) section.classList.add('active');

    if (sectionName === 'addresses') {
        loadAddresses();
    }


    event.target.closest('.nav-link-custom').classList.add('active');
}

async function loadUserData() {
    try {
        const response = await fetch("api/profiles/user-profile", {
            credentials: "include"
        });
        if (!response.ok) throw new Error("Failed to load profile");
        const data = await response.json();
        console.log("PROFILE RESPONSE:", data);

        document.getElementById("userName").innerText =
            `${data.user.firstName} ${data.user.lastName}`;
        document.getElementById("userEmail").innerText = data.user.email;
        document.getElementById("userAvatar").innerText =
            data.user.firstName.charAt(0) + data.user.lastName.charAt(0);

        document.getElementById("firstName").value = data.user.firstName;
        document.getElementById("lastName").value = data.user.lastName;
        document.getElementById("lineOne").value = data.user.lineOne ?? "";
        document.getElementById("lineTwo").value = data.user.lineTwo ?? "";
        document.getElementById("postalCode").value = data.user.postalCode ?? "";
        document.getElementById("citySelect").value = data.user.cityId ?? 0;
        document.getElementById("mobile").value = data.user.mobile ?? "";
        document.getElementById("currentPassword").value = data.user.password;

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    }
}

async function saveChanges() {
    const choice = await new Promise(resolve => {
        Notiflix.Confirm.show(
            'Address Change',
            'Do you want to update the current address or add this as a new address?',
            'Update Current',
            'Add New',
            () => resolve(false),
            () => resolve(true)
        );
    });

    submitProfile(choice);
}

async function submitProfile(addAsNew) {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });
    const userObj = {
        firstName: firstName.value,
        lastName: lastName.value,
        lineOne: lineOne.value,
        lineTwo: lineTwo.value,
        postalCode: postalCode.value,
        cityId: citySelect.value,
        mobile: mobile.value,
        password: currentPassword.value,
        newPassword: newPassword.value,
        confirmPassword: confirmPassword.value,
        addAsNewAddress: addAsNew
    };

    try {
        const response = await fetch("api/profiles/update-profile", {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(userObj)
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    "GA•RA Jewelry",
                    data.message,
                    'Okay'
                );
                await loadUserData();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Profile update failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove(1000);
    }
}

async function getCities() {
    try {
        const response = await fetch("api/data/cities");
        if (!response.ok) throw new Error("City loading failed");

        const data = await response.json();
        const citySelect = document.getElementById("citySelect");

        data.cities.forEach(city => {
            const option = document.createElement("option");
            option.value = city.id;
            option.textContent = city.name;
            citySelect.appendChild(option);
        });

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    }
}

function renderAddresses(addresses) {
    const grid = document.querySelector(".address-grid");
    grid.innerHTML = "";

    addresses.forEach(addr => {
        grid.innerHTML += `
        <div class="address-card">
            ${addr.isPrimary ? '<span class="address-badge">Default</span>' : ''}
            <div class="address-type">Shipping Address</div>
            <div class="address-details">
                ${addr.lineOne}<br>
                ${addr.lineTwo ?? ''}<br>
                ${addr.cityName}<br>
                ${addr.mobile}
            </div>
            <div class="address-actions">
                ${!addr.isPrimary ? `
                <button class="btn-secondary btn-small"
                        onclick="setPrimary(${addr.id})">
                    <i class="bi bi-check-circle me-1"></i> Make Default
                </button>` : ''}
            </div>
        </div>`;
    });

    grid.innerHTML += `
    <button class="add-address-btn" onclick="addNewAddress()">
        <i class="bi bi-plus-circle" style="font-size: 24px;"></i>
        Add New Address
    </button>`;
}

async function setPrimary(id) {
    await fetch(`api/profiles/address/${id}/set-primary`, {
        method: "PUT"
    });
    loadAddresses();
}

async function loadAddresses() {
    const res = await fetch("api/profiles/addresses");
    const data = await res.json();
    renderAddresses(data.addresses);
}

async function signOut() {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    try {
        const response = await fetch("api/users/logout", {
            method: "GET",
            credentials: "include"
        });
        if (response.ok) {
            Notiflix.Report.success(
                "GA•RA Jewelry",
                "Logout successful",
                'Okay',
                () => {
                    window.location = "sign-in.html"
                },
            );
        } else {
            Notiflix.Notify.failure("Something went wrong. Log Out process failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove(1000);
    }
}

async function loadOrders() {
    try {
        const response = await fetch("api/orders/all-orders");
        const data = await response.json();

        if (response.ok && data.status) {
            renderOrder(data.orders);
        }
    } catch (e) {
        console.log(e);
    }
}

function renderOrder(orders) {
    console.log(orders);
    const orderCard = document.getElementById("orderList");

    if (!orderCard) return;

    orderCard.innerHTML = "";

    if (!orders || orders.length === 0) {
        orderCard.innerHTML = `<div class="no-orders">No orders found</div>`;
        return;
    }

    orders.forEach(order => {

        let itemsHtml = "";

        order.items.forEach(item => {

            const itemTotal = item.price * item.qty;

            itemsHtml += `
                <div class="order-item">
                    <div class="order-item-image">
                        <img src="${item.productImage}" alt="${item.productTitle}">
                    </div>
                    <div class="order-item-info">
                        <div class="order-item-name">${item.productTitle}</div>
                        <div class="order-item-details">
                            Qty: ${item.qty}
                        </div>
                    </div>
                    <div class="order-item-price">
                        Rs ${itemTotal.toFixed(2)}
                    </div>
                </div>
            `;
        });

        orderCard.innerHTML += `
            <div class="order-card">
                <div class="order-header">
                    <div class="order-info">
                        <div class="order-number">Order #${order.orderId}</div>
                         <div class="order-date">
    Placed on ${new Date(order.createdAt).toLocaleDateString()}
</div>
                    </div>
                    <span class="order-status">
                        ${order.status}
                    </span>
                   
                </div>
                

                <div class="order-items">
                    ${itemsHtml}
                </div>

               <div class="order-footer">
    <div class="price-breakdown">
        <div class="price-row">
            <span>Subtotal</span>
            <span>Rs ${order.subtotal.toFixed(2)}</span>
        </div>

        <div class="price-row">
            <span>Tax</span>
            <span>Rs ${order.tax.toFixed(2)}</span>
        </div>

        <div class="price-row">
            <span>Shipping</span>
            <span>Rs ${order.shippingCharges.toFixed(2)}</span>
        </div>

        <div class="price-row total-row">
            <span>Total</span>
            <span>Rs ${order.total.toFixed(2)}</span>
        </div>
    </div>

    <div class="order-actions">
        <button class="btn-secondary btn-small"
                onclick="viewOrderDetails(${order.orderId})">
            View Details
        </button>
    </div>
</div>
            </div>
        `;
    });
}

document.addEventListener("DOMContentLoaded", loadOrders);