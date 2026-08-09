const PRODUCTS_PER_PAGE = 4;
let currentPage = 1;
let allProducts = [];
let isSearching = false;

document.addEventListener("DOMContentLoaded", async () => {
    try {
        await loadUserProducts();
        await loadFilters();
    } catch (e) {
        console.error(e);
    }
});

async function loadFilters() {
    await Promise.all([
        loadCategoryFilter(),
        loadMetalTypeFilter(),
        loadStoneTypeFilter(),
        loadKaratFilter()
    ]);
}

async function loadCategoryFilter() {
    const res = await fetch("api/data/categories");
    const data = await res.json();

    const select = document.getElementById("categoryFilter");
    data.categories.forEach(c => {
        select.innerHTML += `<option value="${c.id}">${c.name}</option>`;
    });
}

async function loadMetalTypeFilter() {
    const res = await fetch("api/data/metaltype");
    const data = await res.json();

    const select = document.getElementById("metalTypeFilter");
    data.metaltypes.forEach(m => {
        select.innerHTML += `<option value="${m.id}">${m.name}</option>`;
    });
}

async function loadStoneTypeFilter() {
    const res = await fetch("api/data/stonetype");
    const data = await res.json();

    const select = document.getElementById("stoneTypeFilter");
    data.stonetypes.forEach(s => {
        select.innerHTML += `<option value="${s.id}">${s.name}</option>`;
    });
}

async function loadKaratFilter() {
    const res = await fetch("api/data/karat");
    const data = await res.json();

    const select = document.getElementById("karatFilter");
    data.karat.forEach(k => {
        select.innerHTML += `<option value="${k.id}">${k.name}</option>`;
    });
}

async function loadUserProducts() {
    try {
        isSearching = false;

        const response = await fetch("api/products/public/list");
        const data = await response.json();

        allProducts = data.products;
        currentPage = 1;

        renderProducts();
        renderPagination();

    } catch (e) {
        console.error(e);
    }
}

function createUserProductCard(p) {
    const NO_IMAGE = "assets/images/no-image.png";

    return `
    <div class="product-card">
        <div class="product-image">
            <img 
                src="${p.image || NO_IMAGE}" 
                alt="${p.title}" 
                onerror="this.onerror=null;this.src='${NO_IMAGE}';"
            >
            <div class="product-actions">
                <button class="action-btn" title="Add to Wishlist" onclick="addToWishlist(${p.stockId})">
                    <i class="bi bi-heart"></i>
                </button>
                <button class="action-btn" title="View Product"
                        onclick="viewProduct(${p.productId})">
                    <i class="bi bi-eye"></i>
                </button>
            </div>
        </div>

        <div class="product-info">
            <p class="product-category">${p.category || ''}</p>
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
    isSearching = true;

    if (!keyword || keyword.trim() === "") {
        isSearching = false;
        loadUserProducts();
        return;
    }

    const response = await fetch(
        `api/products/public/search?q=${encodeURIComponent(keyword)}`
    );

    const data = await response.json();

    allProducts = data.products;
    currentPage = 1;

    const grid = document.getElementById("userProductGrid");
    const emptyStore = document.getElementById("emptyStore");

    emptyStore.classList.add("d-none");

    grid.innerHTML = "";

    if (allProducts.length === 0) {
        grid.innerHTML = `
            <div class="search-empty">
                <i class="bi bi-search"></i>
                <h3>No Results Found</h3>
                <p>
                    We couldn't find any products matching<br>
                    "<b>${keyword}</b>"
                </p>
            </div>
        `;
        document.getElementById("pagination").innerHTML = "";
        return;
    }

    renderProducts();
    renderPagination();

    document.getElementById("products").scrollIntoView({
        behavior: "smooth"
    });
}

function renderProducts() {
    const grid = document.getElementById("userProductGrid");
    const emptyStore = document.getElementById("emptyStore");
    const pagination = document.getElementById("pagination");

    grid.innerHTML = "";

    if (!allProducts || allProducts.length === 0) {
        pagination.innerHTML = "";

        if (isSearching) {
            grid.innerHTML = `
            <div class="search-empty">
                <i class="bi bi-search"></i>
                <h3>No Results Found</h3>
                <p>Try adjusting your search or filters</p>
            </div>
        `;
            emptyStore.classList.add("d-none");
        } else {
            emptyStore.classList.remove("d-none");
        }
        return;
    }

    emptyStore.classList.add("d-none");

    const start = (currentPage - 1) * PRODUCTS_PER_PAGE;
    const end = start + PRODUCTS_PER_PAGE;
    const pageItems = allProducts.slice(start, end);

    pageItems.forEach(p => {
        grid.innerHTML += createUserProductCard(p);
    });
}

function renderPagination() {
    const pagination = document.getElementById("pagination");
    pagination.innerHTML = "";

    const pageCount = Math.ceil(allProducts.length / PRODUCTS_PER_PAGE);

    if (pageCount <= 1) return;

    for (let i = 1; i <= pageCount; i++) {
        pagination.innerHTML += `
            <li class="page-item ${i === currentPage ? "active" : ""}">
                <a class="page-link" href="#" onclick="goToPage(${i})">${i}</a>
            </li>
        `;
    }
}

function goToPage(page) {
    currentPage = page;
    renderProducts();
    renderPagination();

    document.getElementById("products").scrollIntoView({
        behavior: "smooth"
    });
}
