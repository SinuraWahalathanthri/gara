const API_BASE = "http://localhost:8080/gara/api/products";
const NO_IMAGE = "assets/images/no-image.png";

document.addEventListener("DOMContentLoaded", () => {
    const params = new URLSearchParams(window.location.search);
    const productId = params.get("id");

    if (!productId) {
        alert("Product not found");
        return;
    }

    loadProduct(productId);
});

async function loadProduct(productId) {
    try {
        const res = await fetch(`${API_BASE}/public/${productId}`);
        const data = await res.json();

        if (!data.status || !data.product) {
            alert("Failed to load product");
            return;
        }

        const product = data.product;

        document.title = `${product.title} | GA•RA Jewelry`;
        document.getElementById("breadcrumbProduct").textContent = product.title;
        document.getElementById("productTitle").textContent = product.title;
        document.getElementById("productDescription").innerHTML = product.description || "";
        document.getElementById("productPrice").textContent = `Rs. ${product.price}`;

        loadImages(product.images);

        window.PRODUCT_STOCK_QTY = product.qty;
        window.PRODUCT_STOCK_ID = product.stockId;

        if (typeof checkProductWishlistStatus === "function") {
            checkProductWishlistStatus(window.PRODUCT_STOCK_ID);
        }

        const qtyInput = document.getElementById("add-to-cart-qty");
        qtyInput.value = 1;

        const addToCartBtn = document.getElementById("add-to-cart-main");

        addToCartBtn.addEventListener("click", async (e) => {
            e.preventDefault();
            await setCartQty(window.PRODUCT_STOCK_ID, qtyInput.value);
        });

        if (product.qty <= 0) {
            addToCartBtn.classList.add("disabled");
            addToCartBtn.style.pointerEvents = "none";
            qtyInput.value = 0;
        }

    } catch (e) {
        console.error(e);
        alert("Server error");
    }
}


function loadImages(images) {
    const mainImg = document.getElementById("mainProductImage");
    const thumbGrid = document.getElementById("thumbnailGrid");

    if (!mainImg || !thumbGrid) return;

    thumbGrid.innerHTML = "";

    if (typeof images === "string") {
        images = images.split(",").map(i => i.trim());
    }

    images = Array.isArray(images)
        ? images.filter(img => img && img.trim() !== "")
        : [];

    if (images.length === 0) {
        setNoImage(mainImg, thumbGrid);
        return;
    }

    setImageWithFallback(mainImg, images[0]);

    if (images.length === 1) {
        thumbGrid.style.display = "none";
        return;
    }

    thumbGrid.style.display = "grid";

    images.forEach((img, index) => {
        const thumb = document.createElement("div");
        thumb.className = "thumbnail" + (index === 0 ? " active" : "");

        const imgEl = document.createElement("img");
        imgEl.src = img;
        imgEl.alt = "Product Image";
        imgEl.onerror = () => imgEl.src = NO_IMAGE;

        thumb.appendChild(imgEl);

        thumb.addEventListener("click", () => {
            document.querySelectorAll(".thumbnail")
                .forEach(t => t.classList.remove("active"));

            thumb.classList.add("active");
            setImageWithFallback(mainImg, img);
        });

        thumbGrid.appendChild(thumb);
    });
}


function setNoImage(mainImg, thumbGrid) {
    mainImg.src = NO_IMAGE;
    mainImg.onerror = null;
    thumbGrid.style.display = "none";
}

function setImageWithFallback(imgEl, src) {
    imgEl.src = src;
    imgEl.onerror = () => {
        imgEl.onerror = null;
        imgEl.src = NO_IMAGE;
    };
}

async function setCartQty(stockId, qty) {
    try {
        Notiflix.Loading.pulse("Updating cart...");

        const res = await fetch(
            `api/carts/set-qty?sId=${stockId}&qty=${qty}`
        );

        const data = await res.json();

        if (data.status) {
            Notiflix.Notify.success(data.message);
            await loadCartItems();
        } else {
            Notiflix.Notify.failure(data.message);
        }

    } catch (e) {
        Notiflix.Notify.failure("Cart update failed");
    } finally {
        Notiflix.Loading.remove();
    }
}
