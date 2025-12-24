// ================= LOADER =================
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

// ================= SECTION SWITCH =================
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

// ================= LOAD USER =================
async function loadUserData() {
    try {
        const response = await fetch("api/profiles/user-profile", {
            credentials: "include"
        });
        if (!response.ok) throw new Error("Failed to load profile");
        const data = await response.json();
        console.log("PROFILE RESPONSE:", data);

        // Header user info
        document.getElementById("userName").innerText =
            `${data.user.firstName} ${data.user.lastName}`;
        document.getElementById("userEmail").innerText = data.user.email;
        document.getElementById("userAvatar").innerText =
            data.user.firstName.charAt(0) + data.user.lastName.charAt(0);

        // Form fields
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

// ================= SAVE PROFILE =================
async function saveChanges() {
    const choice = await new Promise(resolve => {
        Notiflix.Confirm.show(
            'Address Change',
            'Do you want to update the current address or add this as a new address?',
            'Update Current',
            'Add New',
            () => resolve(false), // update
            () => resolve(true)   // add new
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
                    'SmartTrade',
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
    }finally {
        Notiflix.Loading.remove(1000);
    }
}

// ================= CITIES =================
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

// ================= ADDRESSES =================
// async function loadAddress() {
//     try {
//         const response = await fetch("api/profiles/addresses");
//         if (!response.ok) throw new Error("Address load failed");
//
//         const data = await response.json();
//         renderAddresses(data.addresses);
//
//     } catch (e) {
//         Notiflix.Notify.failure(e.message);
//     }
// }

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


// ================= LOGOUT =================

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
                'SmartTrade',
                "Logout successful",
                'Okay', // button title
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