class GaraHeader extends HTMLElement {
    connectedCallback() {
        this.innerHTML = `
<!-- Search Overlay -->
<div class="search-overlay" id="searchOverlay">
    <button class="search-close-btn" onclick="window.garaSearch.close()">
        <i class="bi bi-x"></i>
    </button>

    <div class="search-overlay-content">
        <!-- Search Header -->
        <div class="search-header">
            <h2 class="search-title">Find Your Perfect Piece</h2>
            <p class="search-subtitle">Search our exclusive collection</p>
        </div>

        <!-- Main Search Bar -->
        <div class="main-search-wrapper">
            <i class="bi bi-search main-search-icon"></i>
            <input 
    type="text" 
    class="main-search-input" 
    id="searchInput"
    placeholder="Search for rings, necklaces, bracelets..."
>

            <button class="main-search-btn" onclick="window.garaSearch.performSearch()">Search</button>
        </div>

        <!-- Filters Section -->
        <div class="filters-section">
            <h3 class="filters-title">Refine Your Search</h3>
            
            <div class="filters-grid">
                <!-- Category Filter -->
                <div class="filter-group">
                    <label class="filter-label">Category</label>
                    <select class="filter-select" id="categoryFilter">
                        <option value="">All Categories</option>
                        <option value="rings">Rings</option>
                        <option value="necklaces">Necklaces</option>
                        <option value="bracelets">Bracelets</option>
                        <option value="earrings">Earrings</option>
                        <option value="pendants">Pendants</option>
                        <option value="anklets">Anklets</option>
                    </select>
                </div>

                <!-- Metal Type Filter -->
                <div class="filter-group">
                    <label class="filter-label">Metal Type</label>
                    <select class="filter-select" id="metalTypeFilter">
                        <option value="">All Metals</option>
                        <option value="gold">Gold</option>
                        <option value="silver">Silver</option>
                        <option value="platinum">Platinum</option>
                        <option value="rose-gold">Rose Gold</option>
                        <option value="white-gold">White Gold</option>
                    </select>
                </div>

                <!-- Stone Type Filter -->
                <div class="filter-group">
                    <label class="filter-label">Stone Type</label>
                    <select class="filter-select" id="stoneTypeFilter">
                        <option value="">All Stones</option>
                        <option value="diamond">Diamond</option>
                        <option value="ruby">Ruby</option>
                        <option value="sapphire">Sapphire</option>
                        <option value="emerald">Emerald</option>
                        <option value="pearl">Pearl</option>
                        <option value="topaz">Topaz</option>
                        <option value="amethyst">Amethyst</option>
                    </select>
                </div>

                <!-- Karat Filter -->
                <div class="filter-group">
                    <label class="filter-label">Karat</label>
                    <select class="filter-select" id="karatFilter">
                        <option value="">All Karats</option>
                        <option value="10k">10K</option>
                        <option value="14k">14K</option>
                        <option value="18k">18K</option>
                        <option value="22k">22K</option>
                        <option value="24k">24K</option>
                    </select>
                </div>

                <!-- Price Range -->
                <div class="filter-group price-range-wrapper">
                    <label class="filter-label">Price Range</label>
                    <div class="price-values">
                        <span>Min: $<span id="minPriceDisplay">0</span></span>
                        <span>Max: $<span id="maxPriceDisplay">10000</span></span>
                    </div>
                    <div class="price-slider-container">
                        <div class="price-slider-track" id="priceSliderTrack"></div>
                        <input 
                            type="range" 
                            id="minPriceSlider" 
                            min="0" 
                            max="10000" 
                            value="0" 
                            step="100"
                        >
                        <input 
                            type="range" 
                            id="maxPriceSlider" 
                            min="0" 
                            max="10000" 
                            value="10000" 
                            step="100"
                        >
                    </div>
                    <div class="price-inputs">
                        <div class="price-input-group">
                            <label class="filter-label" style="font-size: 11px;">Min Price</label>
                            <input 
                                type="number" 
                                class="price-input" 
                                id="minPriceInput"
                                value="0"
                                min="0"
                                max="10000"
                                step="100"
                            >
                        </div>
                        <div class="price-input-group">
                            <label class="filter-label" style="font-size: 11px;">Max Price</label>
                            <input 
                                type="number" 
                                class="price-input" 
                                id="maxPriceInput"
                                value="10000"
                                min="0"
                                max="10000"
                                step="100"
                            >
                        </div>
                    </div>
                </div>
            </div>

            <!-- Filter Actions -->
            <div class="filter-actions">
                <button class="filter-btn filter-btn-secondary" onclick="window.garaSearch.resetFilters()">
                    Reset Filters
                </button>
                <button class="filter-btn filter-btn-primary" onclick="window.garaSearch.applyFilters()">
                    Apply Filters
                </button>
            </div>
        </div>

        <!-- Quick Links -->
        <div class="quick-links">
            <h4 class="quick-links-title">Popular Searches</h4>
            <div class="quick-links-list">
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('engagement rings'); return false;">Engagement Rings</a>
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('diamond necklace'); return false;">Diamond Necklace</a>
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('gold bracelet'); return false;">Gold Bracelet</a>
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('pearl earrings'); return false;">Pearl Earrings</a>
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('wedding bands'); return false;">Wedding Bands</a>
                <a href="#" class="quick-link" onclick="window.garaSearch.quickSearch('silver chains'); return false;">Silver Chains</a>
            </div>
        </div>
    </div>
</div>

<nav class="navbar navbar-expand-lg navbar-custom">
    <div class="container-fluid">
        <a class="logo-text" href="index.html">GA•RA JEWELRY</a>

        <!-- Mobile Icons -->
        <div class="d-flex d-lg-none align-items-center gap-3">
            <button class="icon-btn" id="mobileSearchBtn">
                <i class="bi bi-search"></i>
            </button>
            <button class="icon-btn" id="mobileWishlistBtn">
                <i class="bi bi-heart"></i>
            </button>
            <div style="position: relative;">
                <button class="icon-btn" id="mobileCartBtn">
                    <i class="bi bi-bag"></i>
                    <span class="cart-badge">3</span>
                </button>
                <!-- Cart Dropdown -->
                <div class="cart-dropdown" id="mobileCartDropdown">
                    <div class="cart-header">
                        <span class="cart-title">Shopping Cart</span>
                        <span class="cart-count">3 Items</span>
                    </div>
                    <div class="cart-items">
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1605100804763-247f67b3557e?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Eternal Diamond Ring</div>
                                <div class="cart-item-details">Size 7, White Gold</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$2,450</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Luxe Gold Pendant</div>
                                <div class="cart-item-details">18k Yellow Gold</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$1,890</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1611591437281-460bfbe1220a?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Pearl Elegance</div>
                                <div class="cart-item-details">Natural Pearls</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$890</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="cart-footer">
                        <div class="cart-subtotal">
                            <span class="cart-subtotal-label">Subtotal:</span>
                            <span class="cart-subtotal-amount">$5,230</span>
                        </div>
                        <div class="cart-actions">
                            <a href="#" class="cart-btn cart-btn-primary">View Cart</a>
                            <a href="#" class="cart-btn cart-btn-secondary">Checkout</a>
                        </div>
                    </div>
                </div>
            </div>
            <div style="position: relative;">
                <button class="icon-btn" id="mobileUserBtn">
                    <i class="bi bi-person"></i>
                </button>
                <!-- User Dropdown -->
                <div class="user-dropdown" id="mobileUserDropdown">
                    <div class="user-welcome">Welcome Back!</div>
                    <div class="user-subtitle">Sign in to access your account</div>
                    <div class="user-actions">
                        <a href="sign-in.html" class="user-btn user-btn-primary">
                            <i class="bi bi-box-arrow-in-right"></i>
                            Sign In
                        </a>
                        <a href="sign-up.html" class="user-btn user-btn-secondary">
                            <i class="bi bi-person-plus"></i>
                            Create Account
                        </a>
                    </div>
                    <div class="user-divider"></div>
                    <div class="user-links">
                        <a href="#" class="user-link">
                            <i class="bi bi-box-seam"></i>
                            Track Order
                        </a>
                        <a href="#" class="user-link">
                            <i class="bi bi-headset"></i>
                            Customer Support
                        </a>
                        <a href="#" class="user-link">
                            <i class="bi bi-info-circle"></i>
                            Help Center
                        </a>
                    </div>
                </div>
            </div>
            <button class="navbar-toggler border-0" type="button" data-bs-toggle="offcanvas" data-bs-target="#mobileMenu">
                <i class="bi bi-list" style="font-size: 28px;"></i>
            </button>
        </div>

        <!-- Desktop Menu -->
        <div class="collapse navbar-collapse justify-content-center d-none d-lg-flex">
            <ul class="navbar-nav mb-0">
                <li class="nav-item"><a class="nav-link" href="#">New Arrivals</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Collections</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Rings</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Necklaces</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Bracelets</a></li>
                <li class="nav-item"><a class="nav-link" href="#">Earrings</a></li>
            </ul>
        </div>

        <!-- Desktop Icons -->
        <div class="d-none d-lg-flex align-items-center gap-4">
            <button class="icon-btn" id="searchBtn">
                <i class="bi bi-search"></i>
            </button>
            <button class="icon-btn" id="wishlistBtn">
                <i class="bi bi-heart"></i>
            </button>
            <div style="position: relative;">
                <button class="icon-btn" id="userBtn">
                    <i class="bi bi-person"></i>
                </button>
                <!-- User Dropdown -->
                <div class="user-dropdown" id="userDropdown">
                    <div class="user-welcome">Welcome Back!</div>
                    <div class="user-subtitle">Sign in to access your account</div>
                    <div class="user-actions">
                        <a href="sign-in.html" class="user-btn user-btn-primary">
                            <i class="bi bi-box-arrow-in-right"></i>
                            Sign In
                        </a>
                        <a href="account.html" class="user-btn user-btn-secondary">
                            <i class="bi bi-person-plus"></i>
                            Go to Account
                        </a>
                    </div>
                </div>
            </div>
            <div style="position: relative;">
                <button class="icon-btn" id="cartBtn">
                    <i class="bi bi-bag"></i>
                    <span class="cart-badge">3</span>
                </button>
                <!-- Cart Dropdown -->
                <div class="cart-dropdown" id="cartDropdown">
                    <div class="cart-header">
                        <span class="cart-title">Shopping Cart</span>
                        <span class="cart-count">3 Items</span>
                    </div>
                    <div class="cart-items">
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1605100804763-247f67b3557e?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Eternal Diamond Ring</div>
                                <div class="cart-item-details">Size 7, White Gold</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$2,450</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1599643478518-a784e5dc4c8f?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Luxe Gold Pendant</div>
                                <div class="cart-item-details">18k Yellow Gold</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$1,890</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <img src="https://images.unsplash.com/photo-1611591437281-460bfbe1220a?w=200" alt="Product">
                            </div>
                            <div class="cart-item-info">
                                <div class="cart-item-name">Pearl Elegance</div>
                                <div class="cart-item-details">Natural Pearls</div>
                                <div class="cart-item-bottom">
                                    <span class="cart-item-price">$890</span>
                                    <button class="cart-item-remove" onclick="removeCartItem(this)">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="cart-footer">
                        <div class="cart-subtotal">
                            <span class="cart-subtotal-label">Subtotal:</span>
                            <span class="cart-subtotal-amount">$5,230</span>
                        </div>
                        <div class="cart-actions">
                            <a href="#" class="cart-btn cart-btn-primary">View Cart</a>
                            <a href="#" class="cart-btn cart-btn-secondary">Checkout</a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</nav>
        `;

        this.initEvents();
        this.initSearchFunctionality();
    }

    initEvents() {
        // USER
        const userBtn = this.querySelector("#userBtn");
        const userDropdown = this.querySelector("#userDropdown");
        const cartDropdown = this.querySelector("#cartDropdown");

        if (userBtn) {
            userBtn.addEventListener("click", () => {
                userDropdown.classList.toggle("show");
                cartDropdown?.classList.remove("show");
            });
        }

        // CART
        const cartBtn = this.querySelector("#cartBtn");
        if (cartBtn) {
            cartBtn.addEventListener("click", () => {
                cartDropdown.classList.toggle("show");
                userDropdown?.classList.remove("show");
            });
        }

        // MOBILE USER
        const mUserBtn = this.querySelector("#mobileUserBtn");
        const mUserDropdown = this.querySelector("#mobileUserDropdown");
        if (mUserBtn) {
            mUserBtn.addEventListener("click", () => {
                mUserDropdown.classList.toggle("show");
            });
        }

        // MOBILE CART
        const mCartBtn = this.querySelector("#mobileCartBtn");
        const mCartDropdown = this.querySelector("#mobileCartDropdown");
        if (mCartBtn) {
            mCartBtn.addEventListener("click", () => {
                mCartDropdown.classList.toggle("show");
            });
        }

        // AUTO CLOSE WHEN CLICK OUTSIDE
        document.addEventListener("click", (e) => {
            if (!this.contains(e.target)) {
                userDropdown?.classList.remove("show");
                cartDropdown?.classList.remove("show");
                mUserDropdown?.classList.remove("show");
                mCartDropdown?.classList.remove("show");
            }
        });

        // Search button functionality - OPEN SEARCH OVERLAY
        this.querySelector('#searchBtn')?.addEventListener('click', () => {
            window.garaSearch.open();
        });

        this.querySelector('#mobileSearchBtn')?.addEventListener('click', () => {
            window.garaSearch.open();
        });

        // Wishlist button functionality
        this.querySelector('#wishlistBtn')?.addEventListener('click', () => {
            alert('Wishlist - coming soon!');
        });

        this.querySelector('#mobileWishlistBtn')?.addEventListener('click', () => {
            alert('Wishlist - coming soon!');
        });
    }

    initSearchFunctionality() {
        // Create global search object
        window.garaSearch = {
            open: () => {
                const overlay = document.getElementById('searchOverlay');
                overlay.classList.add('active');
                document.body.style.overflow = 'hidden';

                setTimeout(() => {
                    document.getElementById('searchInput')?.focus();
                }, 100);
            },


            close: () => {
                const overlay = document.getElementById('searchOverlay');
                overlay.classList.remove('active');
                document.body.style.overflow = '';
            },

            performSearch: () => {
                const keyword = document.getElementById('searchInput').value.trim();

                if (!keyword) {
                    alert("Please enter a search keyword");
                    return;
                }

                // Call your existing frontend search function
                if (typeof window.searchProducts === "function") {
                    window.searchProducts(keyword);
                } else {
                    console.error("searchProducts() not found");
                }

                window.garaSearch.close();
            },



            quickSearch: (query) => {
                const input = document.getElementById('searchInput');
                input.value = query;
                searchProducts(query);
                window.garaSearch.close();
            },


            applyFilters: () => {
                window.garaSearch.performSearch();
            },

            resetFilters: () => {
                document.getElementById('categoryFilter').value = '';
                document.getElementById('metalTypeFilter').value = '';
                document.getElementById('stoneTypeFilter').value = '';
                document.getElementById('karatFilter').value = '';
                document.getElementById('minPriceSlider').value = 0;
                document.getElementById('maxPriceSlider').value = 10000;
                window.garaSearch.updatePriceRange();
            },

            updatePriceRange: () => {
                const minSlider = document.getElementById('minPriceSlider');
                const maxSlider = document.getElementById('maxPriceSlider');
                const minInput = document.getElementById('minPriceInput');
                const maxInput = document.getElementById('maxPriceInput');
                const minDisplay = document.getElementById('minPriceDisplay');
                const maxDisplay = document.getElementById('maxPriceDisplay');
                const track = document.getElementById('priceSliderTrack');

                let minVal = parseInt(minSlider.value);
                let maxVal = parseInt(maxSlider.value);

                // Prevent sliders from crossing
                if (minVal > maxVal - 100) {
                    minVal = maxVal - 100;
                    minSlider.value = minVal;
                }
                if (maxVal < minVal + 100) {
                    maxVal = minVal + 100;
                    maxSlider.value = maxVal;
                }

                // Update displays and inputs
                minDisplay.textContent = minVal.toLocaleString();
                maxDisplay.textContent = maxVal.toLocaleString();
                minInput.value = minVal;
                maxInput.value = maxVal;

                // Update track position
                const percent1 = (minVal / 10000) * 100;
                const percent2 = (maxVal / 10000) * 100;
                track.style.left = percent1 + '%';
                track.style.width = (percent2 - percent1) + '%';
            },

            updatePriceFromInput: (type) => {
                const minInput = document.getElementById('minPriceInput');
                const maxInput = document.getElementById('maxPriceInput');
                const minSlider = document.getElementById('minPriceSlider');
                const maxSlider = document.getElementById('maxPriceSlider');

                if (type === 'min') {
                    let val = parseInt(minInput.value) || 0;
                    val = Math.max(0, Math.min(val, 10000));
                    minSlider.value = val;
                } else {
                    let val = parseInt(maxInput.value) || 10000;
                    val = Math.max(0, Math.min(val, 10000));
                    maxSlider.value = val;
                }

                window.garaSearch.updatePriceRange();
            }
        };

        // Price range sliders
        const minPriceSlider = document.getElementById('minPriceSlider');
        const maxPriceSlider = document.getElementById('maxPriceSlider');
        const minPriceInput = document.getElementById('minPriceInput');
        const maxPriceInput = document.getElementById('maxPriceInput');
        const mainSearchInput = document.getElementById('searchInput');

        if (minPriceSlider) {
            minPriceSlider.addEventListener('input', () => window.garaSearch.updatePriceRange());
        }
        if (maxPriceSlider) {
            maxPriceSlider.addEventListener('input', () => window.garaSearch.updatePriceRange());
        }
        if (minPriceInput) {
            minPriceInput.addEventListener('input', () => window.garaSearch.updatePriceFromInput('min'));
        }
        if (maxPriceInput) {
            maxPriceInput.addEventListener('input', () => window.garaSearch.updatePriceFromInput('max'));
        }

        // Enter key to search
        if (mainSearchInput) {
            mainSearchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') {
                    window.garaSearch.performSearch();
                }
            });
        }

        // Close on Escape key
        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape') {
                window.garaSearch.close();
            }
        });

        // Initialize price range
        window.garaSearch.updatePriceRange();
    }
}

customElements.define("gara-header", GaraHeader);