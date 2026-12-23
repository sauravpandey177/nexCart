/* Shared NexCart frontend helpers (pure vanilla JS) */

function getToken() {
    return localStorage.getItem("nexcart_token") || "";
}

function getUser() {
    return {
        token: getToken(),
        email: localStorage.getItem("nexcart_email") || "",
        role: localStorage.getItem("nexcart_role") || ""
    };
}

function saveAuth(data) {
    localStorage.setItem("nexcart_token", data.token);
    localStorage.setItem("nexcart_email", data.email);
    localStorage.setItem("nexcart_role", data.role);
}

function clearAuth() {
    localStorage.removeItem("nexcart_token");
    localStorage.removeItem("nexcart_email");
    localStorage.removeItem("nexcart_role");
}

function isLoggedIn() {
    return Boolean(getToken());
}

function isAdmin() {
    return getUser().role === "ADMIN";
}

function authHeaders(extra = {}) {
    const headers = { "Content-Type": "application/json", ...extra };
    const token = getToken();
    if (token) headers["Authorization"] = "Bearer " + token;
    return headers;
}

function formatINR(value) {
    const num = Number(value || 0);
    return "Rs. " + num.toLocaleString("en-IN", { maximumFractionDigits: 2 });
}

function escapeHtml(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

/* Crisp inline SVG artwork per category (zero broken external URLs) */
function getCategoryStyle(categoryName) {
    const key = String(categoryName || "").toLowerCase();
    if (key.includes("laptop")) {
        return {
            icon: "💻",
            bg: "linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%)",
            color: "#1e40af",
            svg: `<svg width="74" height="58" viewBox="0 0 74 58" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="11" y="6" width="52" height="34" rx="4" fill="#1e3a8a"/><rect x="15" y="10" width="44" height="26" rx="2" fill="#60a5fa"/><path d="M4 44H70L66 51H8L4 44Z" fill="#1e40af"/></svg>`
        };
    }
    if (key.includes("mobile") || key.includes("phone")) {
        return {
            icon: "📱",
            bg: "linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%)",
            color: "#5b21b6",
            svg: `<svg width="46" height="62" viewBox="0 0 46 62" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="7" y="4" width="32" height="54" rx="6" fill="#4c1d95"/><rect x="11" y="10" width="24" height="40" rx="2" fill="#a78bfa"/><circle cx="23" cy="54" r="2" fill="#ede9fe"/></svg>`
        };
    }
    if (key.includes("earphone") || key.includes("audio") || key.includes("head")) {
        return {
            icon: "🎧",
            bg: "linear-gradient(135deg, #fce7f3 0%, #fbcfe8 100%)",
            color: "#9d174d",
            svg: `<svg width="64" height="58" viewBox="0 0 64 58" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 34V28C12 16.954 20.954 8 32 8C43.046 8 52 16.954 52 28V34" stroke="#9d174d" stroke-width="6" stroke-linecap="round"/><rect x="8" y="30" width="12" height="20" rx="5" fill="#be185d"/><rect x="44" y="30" width="12" height="20" rx="5" fill="#be185d"/></svg>`
        };
    }
    if (key.includes("tv") || key.includes("television")) {
        return {
            icon: "📺",
            bg: "linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%)",
            color: "#166534",
            svg: `<svg width="74" height="58" viewBox="0 0 74 58" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="7" y="8" width="60" height="36" rx="4" fill="#14532d"/><rect x="11" y="12" width="52" height="28" rx="2" fill="#4ade80"/><rect x="28" y="46" width="18" height="4" rx="2" fill="#166534"/></svg>`
        };
    }
    if (key.includes("watch")) {
        return {
            icon: "⌚",
            bg: "linear-gradient(135deg, #fef3c7 0%, #fde68a 100%)",
            color: "#92400e",
            svg: `<svg width="48" height="62" viewBox="0 0 48 62" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="16" y="4" width="16" height="12" rx="3" fill="#b45309"/><rect x="16" y="46" width="16" height="12" rx="3" fill="#b45309"/><rect x="9" y="14" width="30" height="34" rx="8" fill="#78350f"/><rect x="13" y="18" width="22" height="26" rx="5" fill="#fcd34d"/></svg>`
        };
    }
    if (key.includes("accessor")) {
        return {
            icon: "⌨️",
            bg: "linear-gradient(135deg, #cffafe 0%, #a5f3fc 100%)",
            color: "#155e75",
            svg: `<svg width="72" height="54" viewBox="0 0 72 54" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="6" y="12" width="60" height="30" rx="5" fill="#155e75"/><rect x="12" y="18" width="7" height="6" rx="1" fill="#a5f3fc"/><rect x="22" y="18" width="7" height="6" rx="1" fill="#a5f3fc"/><rect x="32" y="18" width="7" height="6" rx="1" fill="#a5f3fc"/><rect x="42" y="18" width="7" height="6" rx="1" fill="#a5f3fc"/><rect x="52" y="18" width="8" height="6" rx="1" fill="#a5f3fc"/><rect x="18" y="29" width="36" height="6" rx="1.5" fill="#67e8f9"/></svg>`
        };
    }
    return {
        icon: "🛍️",
        bg: "linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%)",
        color: "#334155",
        svg: `<svg width="56" height="56" viewBox="0 0 56 56" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="10" y="18" width="36" height="30" rx="5" fill="#334155"/><path d="M19 18V15C19 10.029 23.029 6 28 6C32.971 6 37 10.029 37 15V18" stroke="#334155" stroke-width="4"/></svg>`
    };
}

function getProductArtHtml(product) {
    const style = getCategoryStyle(product.categoryName);
    if (product.imageUrl) {
        return `<img src="${escapeHtml(product.imageUrl)}" alt="${escapeHtml(product.name)}">`;
    }
    return `<div style="display:flex; flex-direction:column; align-items:center; gap:0.35rem;">
                ${style.svg}
                <span style="font-size:0.78rem; letter-spacing:0.06em;">${escapeHtml(product.brand || product.categoryName || "NexCart")}</span>
            </div>`;
}

/* Wishlist (client-side localStorage, scoped per user/guest) */
function getWishlistKey() {
    const u = getUser();
    return "nexcart_wishlist_" + (u.email || "guest");
}

function getWishlistIds() {
    try {
        const raw = localStorage.getItem(getWishlistKey());
        return raw ? JSON.parse(raw) : [];
    } catch {
        return [];
    }
}

function isWishlisted(productId) {
    return getWishlistIds().includes(Number(productId));
}

function toggleWishlist(productId, btnEl = null) {
    const id = Number(productId);
    let ids = getWishlistIds();
    const exists = ids.includes(id);
    if (exists) {
        ids = ids.filter(x => x !== id);
        showToast("Removed from wishlist.", "info");
    } else {
        ids.push(id);
        showToast("Saved to wishlist!", "success");
    }
    localStorage.setItem(getWishlistKey(), JSON.stringify(ids));
    if (btnEl) {
        btnEl.classList.toggle("active", !exists);
        if (btnEl.classList.contains("wish-btn")) {
            btnEl.textContent = !exists ? "♥" : "♡";
        } else {
            btnEl.textContent = !exists ? "♥ Saved" : "♡ Wishlist";
        }
        btnEl.title = !exists ? "Remove from Wishlist" : "Save to Wishlist";
    }
    refreshWishlistBadge();
    return !exists;
}

function refreshWishlistBadge() {
    const badge = document.getElementById("navWishBadge");
    if (!badge) return;
    const count = getWishlistIds().length;
    badge.textContent = String(count);
    badge.classList.toggle("hidden", count === 0);
}

/* Product Reviews (client-side localStorage, friendly demo ratings) */
function getReviewsKey(productId) {
    return "nexcart_reviews_" + Number(productId);
}

function getProductReviews(productId) {
    try {
        const raw = localStorage.getItem(getReviewsKey(productId));
        return raw ? JSON.parse(raw) : [];
    } catch {
        return [];
    }
}

function addProductReview(productId, author, rating, comment) {
    const list = getProductReviews(productId);
    list.unshift({
        author: author || "NexCart Customer",
        rating: Number(rating),
        comment: comment.trim(),
        date: new Date().toLocaleDateString("en-IN")
    });
    localStorage.setItem(getReviewsKey(productId), JSON.stringify(list));
}

function getProductRatingSummary(productId) {
    const reviews = getProductReviews(productId);
    if (reviews.length > 0) {
        const avg = reviews.reduce((s, r) => s + Number(r.rating), 0) / reviews.length;
        return { avg: avg.toFixed(1), count: reviews.length };
    }
    // Deterministic baseline rating when no custom reviews yet
    const base = 4.1 + ((Number(productId) * 3) % 8) * 0.1;
    return { avg: base.toFixed(1), count: 12 + ((Number(productId) * 17) % 85) };
}

async function extractError(res) {
    try {
        const text = await res.text();
        if (!text) return "Request failed (" + res.status + ")";
        const json = JSON.parse(text);
        if (json.errors && Object.keys(json.errors).length > 0) {
            return Object.values(json.errors).join(", ");
        }
        return json.message || text;
    } catch {
        return "Request failed (" + res.status + ")";
    }
}

function showToast(message, type = "info") {
    let el = document.getElementById("nexcart-toast");
    if (!el) {
        el = document.createElement("div");
        el.id = "nexcart-toast";
        document.body.appendChild(el);
    }
    el.textContent = message;
    el.className = "toast show " + type;
    clearTimeout(window.__toastTimer);
    window.__toastTimer = setTimeout(() => {
        el.classList.remove("show");
    }, 2800);
}

async function refreshCartBadge() {
    const badge = document.getElementById("navCartBadge");
    if (!badge) return;
    if (!isLoggedIn()) {
        badge.textContent = "0";
        badge.classList.add("hidden");
        return;
    }
    try {
        const res = await fetch("/api/cart", { headers: authHeaders() });
        if (!res.ok) return;
        const cart = await res.json();
        const count = cart.totalItems || 0;
        badge.textContent = String(count);
        badge.classList.toggle("hidden", count === 0);
    } catch {
        // Ignore badge refresh failures
    }
}

async function addProductToCart(productId, quantity = 1) {
    if (!isLoggedIn()) {
        showToast("Please login first to add items to cart.", "error");
        setTimeout(() => {
            window.location.href = "/auth.html?redirect=" + encodeURIComponent(window.location.pathname + window.location.search);
        }, 700);
        return false;
    }
    const res = await fetch("/api/cart/items", {
        method: "POST",
        headers: authHeaders(),
        body: JSON.stringify({ productId, quantity })
    });
    if (!res.ok) {
        showToast(await extractError(res), "error");
        return false;
    }
    showToast("Added to cart!", "success");
    refreshCartBadge();
    return true;
}

async function logoutUser() {
    try {
        if (isLoggedIn()) {
            await fetch("/api/auth/logout", { method: "POST", headers: authHeaders() });
        }
    } catch {
        // Ignore network errors on logout
    }
    clearAuth();
    showToast("Logged out successfully.", "success");
    setTimeout(() => {
        window.location.href = "/index.html";
    }, 450);
}

function handleGlobalSearch(event) {
    event.preventDefault();
    const q = (document.getElementById("globalSearchInput")?.value || "").trim();
    window.location.href = q ? `/index.html?q=${encodeURIComponent(q)}` : "/index.html";
}

function toggleMobileMenu() {
    const nav = document.getElementById("mainNavLinks");
    if (nav) nav.classList.toggle("open");
}

function renderProductCard(p) {
    const style = getCategoryStyle(p.categoryName);
    const stockClass = p.quantity === 0 ? "out" : (p.quantity <= 5 ? "low" : "");
    const stockText = p.quantity === 0 ? "Out of stock" : `${p.quantity} in stock`;
    const wished = isWishlisted(p.id);
    const rating = getProductRatingSummary(p.id);

    return `
        <article class="product-card">
            <div>
                <div class="product-img-wrap">
                    <button class="wish-btn ${wished ? "active" : ""}" title="${wished ? "Remove from Wishlist" : "Save to Wishlist"}" onclick="toggleWishlist(${p.id}, this)">
                        ${wished ? "♥" : "♡"}
                    </button>
                    <a href="/product.html?id=${p.id}" class="product-image" style="background:${style.bg}; color:${style.color};">
                        ${getProductArtHtml(p)}
                    </a>
                </div>
                <div class="product-body">
                    <div class="product-meta">
                        <span class="cat-pill">${escapeHtml(p.categoryName || "General")}</span>
                        <span class="rating-row">★ ${rating.avg} <span>(${rating.count})</span></span>
                    </div>
                    <h3><a href="/product.html?id=${p.id}">${escapeHtml(p.name)}</a></h3>
                    <p class="product-desc">${escapeHtml(p.description || "Click Details to view full product specifications.")}</p>
                </div>
            </div>
            <div class="product-footer">
                <div class="price-stock">
                    <span class="price">${formatINR(p.price)}</span>
                    <span class="stock-badge ${stockClass}">${stockText}</span>
                </div>
                <div class="btn-row">
                    <button style="flex:1;" onclick="addProductToCart(${p.id}, 1)" ${p.quantity === 0 ? "disabled" : ""}>
                        ${p.quantity === 0 ? "Out of Stock" : "Add to Cart"}
                    </button>
                    <a href="/product.html?id=${p.id}" class="btn btn-ghost btn-auto">Details</a>
                </div>
            </div>
        </article>
    `;
}

function renderLayout(activePage) {
    const user = getUser();
    const loggedIn = Boolean(user.token);
    const admin = user.role === "ADMIN";
    const initialQ = new URLSearchParams(window.location.search).get("q") || "";

    const header = document.getElementById("siteHeader");
    if (header) {
        header.className = "site-header";
        header.innerHTML = `
            <div class="nav-inner">
                <a href="/index.html" class="brand">
                    <span class="brand-mark">N</span>
                    <span>NexCart</span>
                    <span class="brand-tag">AI Store</span>
                </a>

                <form class="nav-search" onsubmit="handleGlobalSearch(event)">
                    <input id="globalSearchInput" type="text" placeholder="Search phones, laptops..." value="${escapeHtml(initialQ)}">
                    <button type="submit">Go</button>
                </form>

                <button class="menu-toggle" onclick="toggleMobileMenu()" aria-label="Toggle Menu">☰</button>

                <nav id="mainNavLinks" class="nav-links">
                    <a href="/index.html" class="nav-link ${activePage === "home" ? "active" : ""}">Catalog</a>
                    <a href="/categories.html" class="nav-link ${activePage === "categories" ? "active" : ""}">Categories</a>
                    <a href="/deals.html" class="nav-link ${activePage === "deals" ? "active" : ""}">Deals</a>
                    <a href="/ai.html" class="nav-link ${activePage === "ai" ? "active" : ""}">AI</a>
                    <a href="/wishlist.html" class="nav-link ${activePage === "wishlist" ? "active" : ""}">
                        Wishlist <span id="navWishBadge" class="cart-pill hidden">0</span>
                    </a>
                    <a href="/cart.html" class="nav-link ${activePage === "cart" ? "active" : ""}">
                        Cart <span id="navCartBadge" class="cart-pill hidden">0</span>
                    </a>
                    <a href="/orders.html" class="nav-link ${activePage === "orders" ? "active" : ""}">Orders</a>
                    <a href="/profile.html" class="nav-link ${activePage === "profile" ? "active" : ""}">Profile</a>
                    ${admin ? `<a href="/admin.html" class="nav-link ${activePage === "admin" ? "active" : ""}">Admin</a>` : ""}
                </nav>

                <div class="nav-auth">
                    ${loggedIn
                        ? `<button class="secondary nav-btn" onclick="logoutUser()">Logout</button>`
                        : `<a href="/auth.html" class="btn nav-btn">Login</a>`}
                </div>
            </div>
        `;
    }

    const footer = document.getElementById("siteFooter");
    if (footer) {
        footer.className = "site-footer";
        footer.innerHTML = `
            <div class="footer-grid">
                <div class="footer-col">
                    <h4>NexCart AI Store</h4>
                    <p style="font-size:0.82rem; line-height:1.55;">AI-powered e-commerce web application built with Java, Spring Boot, Spring Security (JWT + RBAC), Spring AI (Ollama), MySQL, Redis, Docker, HTML &amp; CSS.</p>
                </div>
                <div class="footer-col">
                    <h4>Shop</h4>
                    <a href="/index.html">Product Catalog</a>
                    <a href="/categories.html">All Categories</a>
                    <a href="/deals.html">Budget Deals (Rs.)</a>
                    <a href="/ai.html">AI Shopping Assistant</a>
                </div>
                <div class="footer-col">
                    <h4>Account</h4>
                    <a href="/auth.html">Login / Register</a>
                    <a href="/profile.html">My Profile</a>
                    <a href="/wishlist.html">My Wishlist</a>
                    <a href="/cart.html">Shopping Cart</a>
                    <a href="/orders.html">My Orders</a>
                </div>
                <div class="footer-col">
                    <h4>Help &amp; Docs</h4>
                    <a href="/help.html">FAQ &amp; Contact</a>
                    <a href="/about.html">About NexCart</a>
                    <a href="/swagger-ui/index.html" target="_blank">Swagger API Docs</a>
                    <a href="/actuator/health" target="_blank">System Health</a>
                </div>
            </div>
            <div class="footer-bottom">
                © ${new Date().getFullYear()} <strong>NexCart</strong> — Built with Spring Boot, Redis, MySQL &amp; Ollama AI.
            </div>
        `;
    }

    refreshCartBadge();
    refreshWishlistBadge();
}
