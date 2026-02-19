const CART_PLACEHOLDER_IMAGE = "assets/images/no-image.png";

async function addToCart(stockId, qty = 1) {
    try {
        Notiflix.Loading.pulse("Wait...", { svgColor: '#0284c7' });

        const response = await fetch(
            `api/carts/add-to-cart?sId=${stockId}&qty=${qty}`
        );

        const data = await response.json();

        if (response.ok && data.status) {
            Notiflix.Notify.success(data.message, { position: 'center-top' });
            await loadCartItems();
        } else {
            Notiflix.Notify.failure(data.message || "Add to cart failed");
        }

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadCartItems() {
    try {
        const response = await fetch("api/carts/all-carts");
        const data = await response.json();

        if (response.ok && data.status) {
            renderHeaderCart(data.cartItems);
            renderMobileHeaderCart(data.cartItems);
            renderCartPage(data.cartItems);
        }
    } catch (e) {
        console.error("Cart load error", e);
    }
}

function renderHeaderCart(cartItems) {
    const cartDropdown = document.getElementById("cartDropdown");
    if (!cartDropdown) return;

    const itemsContainer = cartDropdown.querySelector(".cart-items");
    const countEl = cartDropdown.querySelector(".cart-count");
    const subtotalEl = cartDropdown.querySelector(".cart-subtotal-amount");
    const badge = document.querySelector("#cartBtn .cart-badge");
    const checkoutBtn = cartDropdown.querySelector(".cart-btn-secondary");

    itemsContainer.innerHTML = "";

    if (!cartItems || cartItems.length === 0) {
        itemsContainer.innerHTML = EMPTY_CART_HTML;
        countEl.textContent = "0 Items";
        subtotalEl.textContent = "Rs 0";
        badge.textContent = 0;

        checkoutBtn.classList.add("disabled");
        checkoutBtn.style.pointerEvents = "none";
        return;
    }

    checkoutBtn.classList.remove("disabled");
    checkoutBtn.style.pointerEvents = "auto";

    let total = 0;
    let totalQty = 0;

    cartItems.forEach(cart => {
        const img = cart.images?.[0] || CART_PLACEHOLDER_IMAGE;
        total += cart.price * cart.qty;
        totalQty += cart.qty;

        itemsContainer.innerHTML += `
            <div class="cart-item">
                <div class="cart-item-image">
                    <img src="${img}" alt="">
                </div>
                <div class="cart-item-info">
                    <div class="cart-item-name">${cart.title}</div>
                    <div class="cart-item-bottom">
                        <span class="cart-item-price">Rs ${cart.price.toLocaleString()}</span>
                        <button class="cart-item-remove"
                            onclick="removeCartItem(${cart.cartId})">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </div>
            </div>
        `;
    });

    countEl.textContent = `${totalQty} Items`;
    subtotalEl.textContent = `Rs ${total.toLocaleString()}`;
    badge.textContent = totalQty;
}

function renderMobileHeaderCart(cartItems) {
    const dropdown = document.getElementById("mobileCartDropdown");
    if (!dropdown) return;

    const itemsContainer = dropdown.querySelector(".cart-items");
    const countEl = dropdown.querySelector(".cart-count");
    const badge = document.querySelector("#mobileCartBtn .cart-badge");

    itemsContainer.innerHTML = "";

    if (!cartItems || cartItems.length === 0) {
        itemsContainer.innerHTML = EMPTY_CART_HTML;
        countEl.textContent = "0 Items";
        badge.textContent = 0;
        return;
    }

    let totalQty = 0;

    cartItems.forEach(cart => {
        const img = cart.images?.[0] || CART_PLACEHOLDER_IMAGE;
        totalQty += cart.qty;

        itemsContainer.innerHTML += `
            <div class="cart-item">
                <div class="cart-item-image">
                    <img src="${img}">
                </div>
                <div class="cart-item-info">
                    <div class="cart-item-name">${cart.title}</div>
                    <div class="cart-item-bottom">
                        <span class="cart-item-price">
                            Rs ${Number(cart.price).toLocaleString()}
                        </span>
                        <button class="cart-item-remove"
                            onclick="removeCartItem(${cart.cartId})">
                            <i class="bi bi-trash"></i>
                        </button>
                    </div>
                </div>
            </div>
        `;
    });

    countEl.textContent = `${totalQty} Items`;
    badge.textContent = totalQty;
}

function renderCartPage(cartItems) {
    const cartContent = document.getElementById("cartContent");
    const container = document.getElementById("cartItemsContainer");
    if (!container) return;

    container.innerHTML = "";

    if (!cartItems || cartItems.length === 0) {
        cartContent.innerHTML = `
            <div class="empty-cart">
                <i class="bi bi-bag-x"></i>
                <h2 class="empty-cart-title">No items in the cart</h2>
                <p class="empty-cart-text">Looks like you haven't added any items yet.</p>
                <a href="index.html" class="empty-cart-btn">Start Shopping</a>
            </div>
        `;

        updateCartSummary(0, 0);
        return;
    }

    let subtotal = 0;
    let totalQty = 0;

    cartItems.forEach(cart => {
        const img = cart.images?.[0] || CART_PLACEHOLDER_IMAGE;
        subtotal += cart.price * cart.qty;
        totalQty += cart.qty;

        container.innerHTML += `
            <div class="cart-item" data-price="${cart.price}">
                <div class="cart-item-image">
                    <img src="${img}">
                </div>
                <div class="cart-item-details">
                    <div class="cart-item-header">
                        <h3 class="cart-item-name">${cart.title}</h3>
                        <button class="cart-item-remove" onclick="removeCartItem(${cart.cartId})">
                            <i class="bi bi-x-lg"></i>
                        </button>
                    </div>
                    <div class="cart-item-footer">
                        <div class="quantity-selector">
                            <button class="qty-btn" onclick="updateCartQty(${cart.cartId}, -1)">−</button>
                            <input class="qty-input" value="${cart.qty}" readonly>
                            <button class="qty-btn" onclick="updateCartQty(${cart.cartId}, 1)">+</button>
                        </div>
                        <div class="cart-item-price">
                            Rs ${(cart.price * cart.qty).toLocaleString()}
                        </div>
                    </div>
                </div>
            </div>
        `;
    });

    updateCartSummary(subtotal, totalQty);
}

async function removeCartItem(cartId) {
    try {
        Notiflix.Loading.pulse("Wait...", { svgColor: '#0284c7' });

        const response = await fetch(
            `api/carts/remove-cart/${cartId}`,
            { method: "DELETE" }
        );

        const data = await response.json();

        if (response.ok && data.status) {
            Notiflix.Notify.success(data.message);
            await loadCartItems();
            window.location.reload();
        } else {
            Notiflix.Notify.failure(data.message);
        }

    } catch (e) {
        Notiflix.Notify.failure(e.message);
    } finally {
        Notiflix.Loading.remove();
    }
}

function updateCartSummary(subtotal, totalQty) {
    const tax = subtotal * 0.10;

    const shipping = subtotal === 0 ? 50 : 500;
    const total = subtotal + tax ;

    document.getElementById("itemCount").textContent = totalQty;
    document.getElementById("subtotal").textContent = `Rs ${subtotal.toLocaleString()}`;
    document.getElementById("tax").textContent = `Rs ${tax.toLocaleString()}`;
    document.getElementById("total").textContent = `Rs ${total.toLocaleString()}`;

    const checkoutBtn = document.querySelector(".checkout-btn");
    checkoutBtn.disabled = subtotal === 0;
    checkoutBtn.style.opacity = subtotal === 0 ? "0.5" : "1";
    checkoutBtn.style.cursor = subtotal === 0 ? "not-allowed" : "pointer";
}


async function updateCartQty(cartId, change) {
    try {
        Notiflix.Loading.pulse("Updating...");

        const res = await fetch(
            `api/carts/update-qty?cartId=${cartId}&change=${change}`
        );

        const data = await res.json();

        if (data.status) {
            await loadCartItems();
        } else {
            Notiflix.Notify.failure(data.message);
        }

    } finally {
        Notiflix.Loading.remove();
    }
}


const EMPTY_CART_HTML = `
    <div class="empty-cart-mini">
        <i class="bi bi-bag-x"></i>
        <p>No products in the cart</p>
    </div>
`;

document.addEventListener("DOMContentLoaded", loadCartItems);