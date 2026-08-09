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

let editingProductId = null;

function readProductForm() {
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

    return {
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
}

function hasSelectedImages() {
    const img1 = document.getElementById("img1");
    const img2 = document.getElementById("img2");
    const img3 = document.getElementById("img3");
    return img1.files.length > 0 || img2.files.length > 0 || img3.files.length > 0;
}

async function saveProduct() {
    if (editingProductId) {
        await updateProduct(editingProductId);
    } else {
        await createProduct();
    }
}

async function createProduct() {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    const productDataObj = readProductForm();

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
                resetProductForm();
                showSection('listings');
                await loadAllProducts();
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

async function updateProduct(productId) {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    const productDataObj = readProductForm();

    const formData = new FormData();
    formData.append("product", JSON.stringify(productDataObj));

    try {
        const response = await fetch(`api/products/${productId}`, {
            method: "PUT",
            body: formData
        });
        if (response.ok) {
            const data = await response.json();
            if (data.status) {
                if (hasSelectedImages()) {
                    await uploadProductImages(productId);
                }
                Notiflix.Notify.success(data.message, {
                    position: 'center-top'
                });
                resetProductForm();
                showSection('listings');
                await loadAllProducts();
            } else {
                Notiflix.Notify.failure(data.message, {
                    position: 'center-top'
                });
            }
        } else {
            Notiflix.Notify.failure("Product details updating failed!", {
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

async function editProduct(productId) {
    Notiflix.Loading.pulse("Loading product...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });

    try {
        const response = await fetch(`api/products/admin/${productId}`);
        const data = await response.json();

        if (!data.status) {
            Notiflix.Notify.failure(data.message || "Failed to load product", {position: 'center-top'});
            return;
        }

        const p = data.product;
        editingProductId = p.productId;

        showSection('add');

        document.getElementById("categorySelect").value = p.categoryId;
        await loadSubcategories();
        document.getElementById("subcategory").value = p.typeId;

        document.getElementById("title").value = p.title;
        editor1.setHTMLCode(p.description);
        document.getElementById("metalType").value = p.metalTypeId;
        document.getElementById("purity").value = p.karatId;
        document.getElementById("stoneType").value = p.stoneTypeId;
        document.getElementById("weight").value = p.weight;
        document.getElementById("condition").value = p.conditionId;
        document.getElementById("price").value = p.price;
        document.getElementById("qty").value = p.qty;

        document.getElementById("addJewelrySectionTitle").innerText = "Edit Jewelry Item";
        document.getElementById("productFormSubmitBtn").innerText = "Update Listing";

    } catch (e) {
        Notiflix.Notify.failure(e.message, {position: 'center-top'});
    } finally {
        Notiflix.Loading.remove();
    }
}

function resetProductForm() {
    editingProductId = null;

    document.getElementById("categorySelect").value = "0";
    document.getElementById("subcategory").innerHTML = `<option value="0">Select</option>`;
    document.getElementById("title").value = "";
    editor1.setHTMLCode("");
    document.getElementById("metalType").value = "0";
    document.getElementById("purity").value = "0";
    document.getElementById("stoneType").value = "0";
    document.getElementById("weight").value = "";
    document.getElementById("condition").value = "0";
    document.getElementById("price").value = "";
    document.getElementById("qty").value = "1";
    document.getElementById("img1").value = "";
    document.getElementById("img2").value = "";
    document.getElementById("img3").value = "";

    document.getElementById("addJewelrySectionTitle").innerText = "Add New Jewelry Item";
    document.getElementById("productFormSubmitBtn").innerText = "Add to Listings";
}

function deleteProduct(productId) {
    Notiflix.Confirm.show(
        "Delete Product",
        "Are you sure you want to delete this product? This can not be undone.",
        "Delete",
        "Cancel",
        async () => {
            try {
                Notiflix.Loading.pulse("Deleting...");

                const response = await fetch(`api/products/${productId}`, {
                    method: "DELETE"
                });
                const data = await response.json();

                if (data.status) {
                    Notiflix.Notify.success(data.message, {position: 'center-top'});
                    await loadAllProducts();
                } else {
                    Notiflix.Notify.failure(data.message, {position: 'center-top'});
                }
            } catch (e) {
                Notiflix.Notify.failure(e.message, {position: 'center-top'});
            } finally {
                Notiflix.Loading.remove();
            }
        }
    );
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


let allAdminProducts = [];

async function loadAllProducts() {
    try {
        const res = await fetch("api/products/admin/list");
        const data = await res.json();

        allAdminProducts = data.products;
        renderProductGrid(allAdminProducts);

        let inStockCount = 0;
        let outOfStockCount = 0;

        allAdminProducts.forEach(p => {
            if (p.qty > 0) inStockCount++;
            else outOfStockCount++;
        });

        document.getElementById("stat-total-products").innerText = data.total;
        document.getElementById("stat-in-stock").innerText = inStockCount;
        document.getElementById("stat-out-of-stock").innerText = outOfStockCount;

    } catch (e) {
        console.error(e);
        Notiflix.Notify.failure("Failed to load products");
    }
}

function renderProductGrid(products) {
    const grid = document.querySelector(".product-grid");
    grid.innerHTML = "";

    if (products.length === 0) {
        grid.innerHTML = `<p class="report-empty">No products match your search</p>`;
        return;
    }

    products.forEach(p => {
        grid.innerHTML += createProductCard(p);
    });
}

function filterProducts() {
    const keyword = document.getElementById("productSearchInput").value.trim().toLowerCase();

    if (!keyword) {
        renderProductGrid(allAdminProducts);
        return;
    }

    const filtered = allAdminProducts.filter(p =>
        p.title.toLowerCase().includes(keyword) ||
        (p.category || "").toLowerCase().includes(keyword) ||
        (p.metal || "").toLowerCase().includes(keyword)
    );

    renderProductGrid(filtered);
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
                <button class="action-btn edit-btn" onclick="editProduct(${p.productId})">Edit</button>
                <button class="action-btn delete-btn" onclick="deleteProduct(${p.productId})">Delete</button>
            </div>
        </div>
    </div>`;
}
