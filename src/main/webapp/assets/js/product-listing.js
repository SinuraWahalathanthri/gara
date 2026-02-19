document.addEventListener("DOMContentLoaded", async () => {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    try {
        await loadCategories();
        await loadMetalType();
        await loadKarat();
        await loadStoneType();
        await loadCondition();
        loadAllProducts();
    } finally {
        Notiflix.Loading.remove();
    }
});


function renderDropdowns(selector, list, suffix) {
    selector.innerHTML = `<option value="0">Select</option>`;
    list.forEach((item) => {
        const option = document.createElement("option");
        option.value = item.id;
        option.innerHTML = item[suffix];
        selector.appendChild(option);
    })
}

async function loadCategories() {
    try {
        Notiflix.Loading.pulse("Loading categories...", {clickToClose: false, svgColor: '#0284c7'});
        const response = await fetch("api/data/categories");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("categorySelect");
            renderDropdowns(categorySelect, data.categories, 'name');
        } else {
            Notiflix.Notify.failure("Failed to load categories!", {position: 'center-top'});
        }
    } catch (err) {
        Notiflix.Notify.failure(err.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadMetalType() {
    try {
        Notiflix.Loading.pulse("Loading categories...", {clickToClose: false, svgColor: '#0284c7'});
        const response = await fetch("api/data/metaltype");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("metalType");
            renderDropdowns(categorySelect, data.metaltypes, 'name');
        } else {
            Notiflix.Notify.failure("Failed to load categories!", {position: 'center-top'});
        }
    } catch (err) {
        Notiflix.Notify.failure(err.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadKarat() {
    try {
        Notiflix.Loading.pulse("Loading categories...", {clickToClose: false, svgColor: '#0284c7'});
        const response = await fetch("api/data/karat");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("purity");
            renderDropdowns(categorySelect, data.karat, 'name');
        } else {
            Notiflix.Notify.failure("Failed to load categories!", {position: 'center-top'});
        }
    } catch (err) {
        Notiflix.Notify.failure(err.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadStoneType() {
    try {
        Notiflix.Loading.pulse("Loading categories...", {clickToClose: false, svgColor: '#0284c7'});
        const response = await fetch("api/data/stonetype");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("stoneType");
            renderDropdowns(categorySelect, data.stonetypes, 'name');
        } else {
            Notiflix.Notify.failure("Failed to load categories!", {position: 'center-top'});
        }
    } catch (err) {
        Notiflix.Notify.failure(err.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadCondition() {
    try {
        Notiflix.Loading.pulse("Loading categories...", {clickToClose: false, svgColor: '#0284c7'});
        const response = await fetch("api/data/condition");
        if (response.ok) {
            const data = await response.json();
            const categorySelect = document.getElementById("condition");
            renderDropdowns(categorySelect, data.conditions, 'name');
        } else {
            Notiflix.Notify.failure("Failed to load categories!", {position: 'center-top'});
        }
    } catch (err) {
        Notiflix.Notify.failure(err.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

async function loadSubcategories() {
    Notiflix.Loading.pulse("Loading types...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    const categorySelect = document.getElementById("categorySelect");
    const subtypeSelect = document.getElementById("subcategory");

    subtypeSelect.innerHTML = `<option value="0">Select</option>`;

    if (categorySelect.value === "0") {
        Notiflix.Loading.remove();
        return;
    }

    try {
        const response = await fetch(`api/data/${categorySelect.value}/types`);

        if (!response.ok) {
            throw new Error("Server error while loading types");
        }

        const data = await response.json();
        console.log("Types response:", data);

        if (data.status === true && Array.isArray(data.subtypes)) {
            renderDropdowns(subtypeSelect, data.subtypes, "name");
        } else {
            Notiflix.Notify.failure(data.message || "No types found", {
                position: "center-top"
            });
        }

    } catch (e) {
        console.error(e);
        Notiflix.Notify.failure(e.message, {
            position: "center-top"
        });
    } finally {
        Notiflix.Loading.remove();
    }
}


const editor1 = new RichTextEditor("#description");


async function saveProduct() {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    let categorySelect = document.getElementById("categorySelect");
    let subCategorySelect = document.getElementById("subcategory");
    let title = document.getElementById("title");
    let description = editor1.getHTMLCode();
    let metalTypeSelect = document.getElementById("metalType");
    let purityTypeSelect = document.getElementById("purity");
    let stoneTypeSelect = document.getElementById("stoneType");
    let weight = document.getElementById("weight");
    let conditionSelect = document.getElementById("condition");
    let price = document.getElementById("price");
    let qty = document.getElementById("qty");


    const productDataObj = {
        categoryId: parseInt(categorySelect.value),
        typeId: parseInt(subCategorySelect.value),
        title: title.value,
        description: description,
        metalTypeId: parseInt(metalTypeSelect.value),
        karatId: parseInt(purityTypeSelect.value),
        stoneTypeId: parseInt(stoneTypeSelect.value),
        weight: parseFloat(weight.value),
        conditionId: parseInt(conditionSelect.value),
        price: parseFloat(price.value),
        qty: parseInt(qty.value)
    };

    console.log("Sending product:", productDataObj);

    const formData = new FormData();
    formData.append("product", JSON.stringify(productDataObj));

    try {
        const response = await fetch("api/products/save-product", {
            method: "POST",
            body: formData
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                await uploadProductImages(data.productId);
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Product details adding failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    } finally {
        Notiflix.Loading.remove();
    }
}

async function uploadProductImages(productId) {

    let img1 = document.getElementById("img1");
    let img2 = document.getElementById("img2");
    let img3 = document.getElementById("img3");

    const formData = new FormData();
    formData.append("images[]", img1.files[0]);
    formData.append("images[]", img2.files[0]);
    formData.append("images[]", img3.files[0]);
    try {
        const response = await fetch(`api/products/${productId}/upload-images`, {
            method: "PUT",
            body: formData
        });

        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                Notiflix.Report.success(
                    "GA•RA Jewelry",
                    data.message,
                    'Okay'
                );

            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });

            }
        } else {
            Notiflix.Notify.failure("Product images uploading failed!", {
                position: 'center-top'
            });
        }
    } catch (e) {
        Notiflix.Notify.failure(e.message, {
            position: 'center-top'
        });
    }
}


async function loadAllProducts() {
    try {
        const res = await fetch("api/products/admin/list");
        const data = await res.json();

        const grid = document.querySelector(".product-grid");
        grid.innerHTML = "";

        let inStockCount = 0;
        let outOfStockCount = 0;

        data.products.forEach(p => {
            grid.innerHTML += createProductCard(p);
            if (p.qty > 0) inStockCount++;
            else outOfStockCount++;
        });

        document.querySelectorAll(".stat-value")[0].innerText = data.total;
        document.querySelectorAll(".stat-value")[1].innerText = inStockCount;
        document.querySelectorAll(".stat-value")[2].innerText = outOfStockCount;

    } catch (e) {
        console.error(e);
        Notiflix.Notify.failure("Failed to load products");
    }
}


function createProductCard(p) {
    const NO_IMAGE = "assets/images/no-image.png";
    const isOutOfStock = p.qty <= 0;

    return `
    <div class="product-card">
        <img 
            src="${p.image || NO_IMAGE}" 
            class="product-image" 
            alt="Product"
            onerror="this.onerror=null;this.src='${NO_IMAGE}';"
        >

        <div class="product-info">
            <div class="product-title">${p.title}</div>
            <div class="product-details">Category: ${p.category || ''}</div>
            <div class="product-details">Metal: ${p.metal || ''}</div>
            <div class="product-details">Weight: ${p.weight || 0} g</div>
            <div class="product-details">
                Stock: ${p.qty} 
                ${isOutOfStock ? '<span class="out-of-stock">(Out of Stock)</span>' : ''}
            </div>
            <div class="product-price">Rs ${Number(p.price || 0).toLocaleString()}</div>

            <div class="product-actions">
                <button class="action-btn edit-btn" ${isOutOfStock ? 'disabled' : ''} onclick="editProduct(${p.productId})">Edit</button>
                <button class="action-btn delete-btn" ${isOutOfStock ? 'disabled' : ''} onclick="deleteProduct(${p.productId})">Delete</button>
            </div>
        </div>
    </div>`;
}
