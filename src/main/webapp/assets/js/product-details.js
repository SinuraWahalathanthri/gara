const API_BASE = "http://localhost:8080/gara/api/products";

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

        if (!res.ok) {
            throw new Error("HTTP " + res.status);
        }

        const data = await res.json();

        if (!data.status) {
            alert("Failed to load product");
            return;
        }

        const product = data.product;

        /* Title bar */
        document.title = `${product.title} | GA•RA Jewelry`;

        /* Breadcrumb */
        document.getElementById("breadcrumbProduct").textContent = product.title;

        /* Page content */
        document.getElementById("productTitle").textContent = product.title;
        document.getElementById("productDescription").innerHTML = product.description;
        document.getElementById("productPrice").textContent = `Rs. ${product.price}`;

        loadImages(product.images);


    } catch (e) {
        console.error("API ERROR:", e);
        alert("Server error");
    }
}

function loadImages(images) {
    const mainImg = document.getElementById("mainProductImage");
    const thumbGrid = document.getElementById("thumbnailGrid");

    thumbGrid.innerHTML = "";

    if (!images || images.length === 0) {
        mainImg.src = "assets/img/no-image.png";
        return;
    }

    mainImg.src = images[0];

    images.forEach((img, index) => {
        const thumb = document.createElement("div");
        thumb.className = "thumbnail" + (index === 0 ? " active" : "");
        thumb.innerHTML = `<img src="${img}">`;

        thumb.onclick = () => {
            document.querySelectorAll(".thumbnail").forEach(t => t.classList.remove("active"));
            thumb.classList.add("active");
            mainImg.src = img;
        };

        thumbGrid.appendChild(thumb);
    });
}
