window.addEventListener("load", async () => {
    Notiflix.Loading.pulse("Wait...", {
        clickToClose: false,
        svgColor: '#0284c7'
    });
    try {
        await loadCheckoutData();
    } finally {
        Notiflix.Loading.remove();
    }
});

const TAX_RATE = 0.1; // 10% tax

async function loadCheckoutData() {
    try {
        const response = await fetch("api/checkout/load-checkout-data");

        if (response.redirected) {
            window.location = "sign-in.html";
            return;
        }

        if (!response.ok) {
            if (response.status === 401) {
                window.location = "sign-in.html";
            }
            return;
        }

        const data = await response.json();
        console.log("Checkout data:", data);

        if (!data.status) {
            Notiflix.Notify.failure(data.message || "Failed to load checkout data");
            return;
        }

        const { userAddress, cityList, cartList, deliveryTypes } = data.checkoutData;

        /* ------------------ Load Cities ------------------ */
        const citySelect = document.getElementById("city-select");
        citySelect.innerHTML = `<option value="0">Select City</option>`;
        cityList.forEach(city => {
            const option = document.createElement("option");
            option.value = city.id;
            option.textContent = city.name;
            citySelect.appendChild(option);
        });

        /* ------------------ CHECK EMPTY CART ------------------ */
        if (!cartList || cartList.length === 0) {
            showEmptyCart();
            return;
        }

        /* ------------------ Load Current Address ------------------ */
        const checkbox = document.getElementById("checkbox1");
        if (checkbox && userAddress) {
            checkbox.addEventListener("change", () => {
                const firstName = document.getElementById("first-name");
                const lastName = document.getElementById("last-name");
                const lineOne = document.getElementById("line-one");
                const lineTwo = document.getElementById("line-two");
                const postalCode = document.getElementById("postal-code");
                const mobile = document.getElementById("mobile");

                if (checkbox.checked) {
                    firstName.value = userAddress.user.firstName;
                    lastName.value = userAddress.user.lastName;
                    citySelect.value = userAddress.city.id;
                    citySelect.disabled = true;
                    citySelect.dispatchEvent(new Event("change"));
                    lineOne.value = userAddress.lineOne;
                    lineTwo.value = userAddress.lineTwo;
                    postalCode.value = userAddress.postalCode;
                    mobile.value = userAddress.mobile;
                } else {
                    firstName.value = "";
                    lastName.value = "";
                    citySelect.value = "0";
                    citySelect.disabled = false;
                    citySelect.dispatchEvent(new Event("change"));
                    lineOne.value = "";
                    lineTwo.value = "";
                    postalCode.value = "";
                    mobile.value = "";
                }
            });
        }

        /* ------------------ Render Order Summary ------------------ */
        renderOrderSummary(cartList, deliveryTypes);

    } catch (error) {
        console.error("Error in loadCheckoutData:", error);
        Notiflix.Notify.failure("Something went wrong while loading checkout");
    }
}

// Function to render order summary and calculate totals
function renderOrderSummary(cartList, deliveryTypes) {
    const orderItems = document.getElementById("orderItems");
    orderItems.innerHTML = "";

    let subtotal = 0;
    cartList.forEach(item => {
        const itemTotal = item.qty * item.price;
        subtotal += itemTotal;

        const div = document.createElement("div");
        div.className = "summary-item";
        div.innerHTML = `
            <div class="summary-item-image">
                <img src="${item.image || 'assets/images/no-image.png'}" alt="${item.title}">
            </div>
            <div class="summary-item-info">
                <div class="summary-item-name">${item.title}</div>
                <div class="summary-item-details">Quantity: ${item.qty}</div>
                <div class="summary-item-price">Rs. ${itemTotal.toFixed(2)}</div>
            </div>
        `;
        orderItems.appendChild(div);
    });

    /* ------------------ Totals ------------------ */
    const subtotalEl = document.getElementById("subtotal");
    const shippingEl = document.getElementById("shipping");
    const taxEl = document.getElementById("tax");
    const totalEl = document.getElementById("total");

    subtotalEl.textContent = `Rs. ${subtotal.toFixed(2)}`;

    const citySelect = document.getElementById("city-select");

    const calculateTotals = () => {
        let shippingCharge = 0;
        const cityName = citySelect.options[citySelect.selectedIndex]?.text || "";

        if (!Array.isArray(deliveryTypes) || deliveryTypes.length === 0) {
            if (cityName === "Colombo") shippingCharge = 500;
            else if (cityName !== "Select City") shippingCharge = 1000;
        } else if (cityName === "Colombo") {
            shippingCharge = Number(deliveryTypes[0]?.price) || 0;
        } else if (cityName !== "Select City") {
            shippingCharge = Number(deliveryTypes[1]?.price) || 0;
        }

        const taxAmount = subtotal * TAX_RATE;
        shippingEl.textContent = `Rs. ${shippingCharge.toFixed(2)}`;
        taxEl.textContent = `Rs. ${taxAmount.toFixed(2)}`;
        totalEl.textContent = `Rs. ${(subtotal + shippingCharge + taxAmount).toFixed(2)}`;
    };

    calculateTotals();
    citySelect.addEventListener("change", calculateTotals);
}

// Function to handle empty cart
function showEmptyCart() {
    const orderItems = document.getElementById("orderItems");
    orderItems.innerHTML = `<div class="alert-info">Your cart is empty.</div>`;

    // Disable all inputs & buttons
    document.querySelectorAll("input, select, button").forEach(el => {
        el.disabled = true;
    });

    // Set totals to zero
    document.getElementById("subtotal").textContent = `Rs. 0.00`;
    document.getElementById("tax").textContent = `Rs. 0.00`;
    document.getElementById("shipping").textContent = `Rs. 0.00`;
    document.getElementById("total").textContent = `Rs. 0.00`;

    Notiflix.Notify.info("Your cart is empty");
}

async function checkout() {
    const checkbox1 = document.getElementById("checkbox1").checked;
    const first_name = document.getElementById("first-name");
    const last_name = document.getElementById("last-name");
    const city_select = document.getElementById("city-select");
    const line_one = document.getElementById("line-one");
    const line_two = document.getElementById("line-two");
    const postal_code = document.getElementById("postal-code");
    const mobile = document.getElementById("mobile");

    const checkoutData = {
        isCurrentAddress: checkbox1,
        firstName: first_name.value.trim(),
        lastName: last_name.value.trim(),
        citySelect: city_select.value,
        lineOne: line_one.value.trim(),
        lineTwo: line_two.value.trim(),
        postalCode: postal_code.value.trim(),
        mobile: mobile.value.trim()
    };

    try {
        const response = await fetch("api/checkout/checkout-process", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(checkoutData)
        });

        const data = await response.json();
        if (data.status) {
            console.log(data);
            Notiflix.Notify.success("Checkout success:", data.message, { position: 'center-top' });
            payhere.startPayment(data.PayHere);
            // window.location.href = "index.html";
        } else {
            Notiflix.Notify.failure(data.message || "Checkout failed", { position: 'center-top' });
        }
    } catch (error) {
        Notiflix.Notify.failure("Something went wrong. Please try again.", { position: 'center-top' });
    }
}

// PayHere handlers
payhere.onCompleted = function(orderId) {
    console.log("Payment completed. OrderID:", orderId);

    // Redirect main page manually
    window.location.href = "invoice.html?orderId=" + orderId;
};
payhere.onDismissed = function() {
    console.log("Payment dismissed");
};
payhere.onError = function(error) {
    console.log("Error:" + error);
};
