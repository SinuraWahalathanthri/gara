document.addEventListener("DOMContentLoaded", async () => {
    try {
        await loadUserProducts();
    } catch (e) {
        console.error(e);
    }
});

async function loadUserProducts() {
    try {
        const response = await fetch("api/products/public/list");

        if (!response.ok) {
            throw new Error("Failed to load products");
        }

        const data = await response.json();

        const grid = document.getElementById("userProductGrid");
        grid.innerHTML = "";

        data.products.forEach(p => {
            grid.innerHTML += createUserProductCard(p);
        });

    } catch (e) {
        console.error(e);
    }
}

function createUserProductCard(p) {
    return `
    <div class="product-card">
        <div class="product-image">
            <img src="${p.image || 'assets/img/placeholder.jpg'}" alt="${p.title}">
            <div class="product-actions">
                <button class="action-btn" title="Add to Wishlist">
                    <i class="bi bi-heart"></i>
                </button>
                <button class="action-btn" title="View Product"
                        onclick="viewProduct(${p.productId})">
                    <i class="bi bi-eye"></i>
                </button>
            </div>
        </div>

        <div class="product-info">
            <p class="product-category">${p.category}</p>
            <h3 class="product-name">${p.title}</h3>
            <p class="product-price">
                Rs ${Number(p.price).toLocaleString()}
            </p>
        </div>
    </div>`;
}

function viewProduct(id) {
    window.location.href = `product-details.html?id=${id}`;
}

async function searchProducts(keyword) {
    if (!keyword || keyword.trim() === "") {
        loadUserProducts(); // fallback to default list
        return;
    }

    const response = await fetch(
        `api/products/public/search?q=${encodeURIComponent(keyword)}`
    );

    const data = await response.json();
    const grid = document.getElementById("userProductGrid");

    grid.innerHTML = "";

    if (data.products.length === 0) {
        grid.innerHTML = `
            <p style="text-align:center; font-size:16px; color:#666;">
                No products found for "<b>${keyword}</b>"
            </p>
        `;
        return;
    }

    data.products.forEach(p => {
        grid.innerHTML += createUserProductCard(p);
    });

    // Smooth scroll to products section
    document.getElementById("products").scrollIntoView({
        behavior: "smooth"
    });
}
