let allProducts = []; // Store all products
let currentPage = 0; // Current page (0-based)
const itemsPerPage = 8; // Show 4 products per page
let isLoading = false; // Prevent multiple calls
let fakePrice = 0;
let allDlsProducts = [];
let currentDlsPage =0;
let dlsItemsPerPage =8;

async function loadData() {
    // Prevent multiple simultaneous calls
    if (isLoading) {
        return;
    }
    isLoading = true;
    try {
        const response = await fetch("loadIndexData");
        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                console.log("index");
                NewLoadData();
                console.log(json);
                if (json.products && json.products.length > 0) {
                    // Store all products only if not already loaded
                    if (allProducts.length === 0) {
                        allProducts = json.products;
                        currentPage = 0;
                    }
                    
                    // Also populate DLS products with the same data
                    if (allDlsProducts.length === 0) {
                        allDlsProducts = json.products;
                        currentDlsPage = 0;
                    }
                    
                    // Hide template
                    let productTemplate = document.getElementById("srp-product-card");
                    if (productTemplate) {
                        productTemplate.style.display = "none";
                    }
                   
                    // Show current page
                    showCurrentPage();
                    showCurrentDlsPage();
                    
                    addNavigationArrows();
                   
                }
            }
        } else {
            console.error("Failed to load data");
        }
    } catch (error) {
        console.error("Error loading data:", error);
    } finally {
        isLoading = false;
    }
}

function showCurrentPage() {
    const container = document.getElementById("srp-card-container");

    // Clear container (except template)
    const template = document.getElementById("srp-product-card");
    container.innerHTML = "";
    if (template) {
        container.appendChild(template);
    }

    // Calculate start and end indices
    const startIndex = currentPage * itemsPerPage;
    const endIndex = Math.min(startIndex + itemsPerPage, allProducts.length);

    // Show products for current page

    for (let i = startIndex; i < endIndex; i++) {
        const item = allProducts[i];
        let fakePrice1 = item.productPrice / 20;

        const fakePrice = item.productPrice + fakePrice1;
        const productCardHtml = `<div class="srp-product-card" style="display: block;">
                                    <div class="srp-product-img">
                                        <img src="${item.productImage || 'img/default.jpg'}" alt="${item.productName || 'Product'}" class="similar-product-image">
                                        <div class="srp-hover-overlay">
                                            <button class="btn btn-primary" onclick="handleAddToCart(${item.productId})" ${item.productPrice <= 0 ? 'disabled' : ''}>
                                                ${item.productPrice <= 0 ? 'Sold Out' : 'Add to Cart'}
                                            </button>
                                            <br>
                                            <a href="product-detail-full-width-2.html?id=${item.productId}" class="btn btn-primaryn">View Product</a>
                                        </div>
                                    </div>
                                    <div class="srp-product-info">
                                        <h4 class="srp-product-title">${item.productName || 'Product Name'}</h4>
                                        <h4 class="srp-product-title">QTY : <span class="srp-price">${item.productQty}<span></h4>
                                        <p class="srp-price ${item.productPrice <= 0 ? 'sold-out' : ''}">
                                            ${item.productPrice <= 0 ? 'Sold Out' : 'Rs. ' + formatPrice(item.productPrice)}
                                        </p>
        
                                       
                                    </div>
                                </div>`;

        container.innerHTML += productCardHtml;
    }

    console.log(`Showing page ${currentPage + 1}, products ${startIndex + 1}-${endIndex} of ${allProducts.length}`);
}

// Helper function for price formatting
function formatPrice(price) {
    return new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(price || 0);
}

// Add to cart handler
function handleAddToCart(productId) {
    if (typeof addToCart === 'function') {
        addToCart(productId, 1);
    } else {
        console.log('Add to cart:', productId);
    }
}

// Navigation functions - call these from your arrow buttons
function goToNextPage() {
    const totalPages = Math.ceil(allProducts.length / itemsPerPage);
    if (currentPage < totalPages - 1) {
        currentPage++;
        showCurrentPage();
        updateArrowButtons();
    }
    console.log(`Current page: ${currentPage + 1} of ${totalPages}`);
}

function goToPreviousPage() {
    if (currentPage > 0) {
        currentPage--;
        showCurrentPage();
        updateArrowButtons();
    }
    console.log(`Current page: ${currentPage + 1} of ${Math.ceil(allProducts.length / itemsPerPage)}`);
}

// Check if navigation is possible
function canGoNext() {
    const totalPages = Math.ceil(allProducts.length / itemsPerPage);
    return currentPage < totalPages - 1;
}

function canGoPrevious() {
    return currentPage > 0;
}

// Add navigation arrows dynamically
function addNavigationArrows() {
    // Check if arrows already exist
    if (document.getElementById("product-nav-arrows")) {
        updateArrowButtons();
        return;
    }

    const container = document.getElementById("srp-card-container");
    if (!container)
        return;

    const navigationHtml = `
        <div id="product-nav-arrows" style="display: flex; justify-content: center; align-items: center; margin-top: 20px; gap: 0; z-index: 100;">
            <button id="prev-arrow" onclick="goToPreviousPage()" style="background: #28a745; color: white; border: none; border-radius: 25px 0 0 25px; width: 50px; height: 35px; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: bold;">
                ←
            </button>
            <button id="next-arrow" onclick="goToNextPage()" style="background: #28a745; color: white; border: none; border-radius: 0 25px 25px 0; width: 50px; height: 35px; cursor: pointer; display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: bold;">
                →
            </button>
        </div>
    `;

    container.parentElement.style.position = "relative";
    container.parentElement.insertAdjacentHTML('afterend', navigationHtml);

    updateArrowButtons();
}

// Update arrow button states
function updateArrowButtons() {
    const prevBtn = document.getElementById("prev-arrow");
    const nextBtn = document.getElementById("next-arrow");

    if (prevBtn) {
        prevBtn.disabled = !canGoPrevious();
        prevBtn.style.opacity = canGoPrevious() ? "1" : "0.5";
        prevBtn.style.cursor = canGoPrevious() ? "pointer" : "not-allowed";
        prevBtn.style.background = canGoPrevious() ? "#28a745" : "#6c757d";
    }

    if (nextBtn) {
        nextBtn.disabled = !canGoNext();
        nextBtn.style.opacity = canGoNext() ? "1" : "0.5";
        nextBtn.style.cursor = canGoNext() ? "pointer" : "not-allowed";
        nextBtn.style.background = canGoNext() ? "#28a745" : "#6c757d";
    }
}


//ned
//async function loadData() {
//    const response = await fetch("loadIndexData");
//    console.log("index");
//    NewLoadData();
//    if (response.ok) {
//        const josn = await response.json();
//        console.log(josn);
//
//        if (josn.products && josn.products.length > 0) {
//            let container = document.getElementById("similar-products-container");
//
//            let similar_product_main = document.getElementById("srp-card-container");
//            let productHtml = document.getElementById("srp-product-card");
//            similar_product_main.innerHTML = "";
//
//            josn.products.forEach(item => {
//                let productCloneHtml = productHtml.cloneNode(true);
//                productCloneHtml.style.display = "block";
//
//                // Replace content in cloned template
//                productCloneHtml.querySelector("#similar-product-image").src = item.productImage;
//                //productCloneHtml.querySelector("#similar-product-image").alt = item.productName;
//                productCloneHtml.querySelector("#similar-product-image").src = item.productImage;
//
//                if (item.productPrice == 0) {
//                    productCloneHtml.querySelector("#similar-product-price").innerHTML = "Sold Out";
//                } else {
//                    productCloneHtml.querySelector("#similar-product-price").innerHTML = "Rs. " +
//                            new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.productPrice);
//                }
//
//
//                productCloneHtml.querySelector("#similar-product-view").href = "product-detail-full-width-2.html?id=" + item.productId;
//
//                productCloneHtml.querySelector("#similar-product-add-to-cart").addEventListener("click", (e) => {
//                    addToCart(item.productId, 1);
//                    e.preventDefault();
//                });
//
//                similar_product_main.appendChild(productCloneHtml);
//            });
//
//        }
//        ;
//
//    }
//}

async function NewLoadData() {
    const response = await fetch("loadIndexData");
    console.log("index");

    if (response.ok) {
        const josn = await response.json();
        console.log(josn);

        if (josn.products && josn.products.length > 0) {
            const container = document.getElementById("container");

            let psn_container = document.getElementById("psn-container");
            let productHtml = document.getElementById("psn-product-grid");
            psn_container.innerHTML = " ";

            josn.products.forEach(item => {
                let productCloneHtml = productHtml.cloneNode(true);
                productCloneHtml.style.display = "block";

                // Replace content in cloned template
                productCloneHtml.querySelector("#NewImg").alt = item.productName;
                productCloneHtml.querySelector("#NewImg").src = item.productImage;

                if (item.productPrice == 0) {
                    productCloneHtml.querySelector("#NewPrice").innerHTML = "Sold Out";
                } else {
                    productCloneHtml.querySelector("#NewPrice").innerHTML = "Rs. " +
                            new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.productPrice);
                }


                productCloneHtml.querySelector("#NewView").href = "product-detail-full-width-2.html?id=" + item.productId;

                productCloneHtml.querySelector("#NewCart").addEventListener("click", (e) => {
                    addToCart(item.productId, 1);
                    e.preventDefault();
                });

                psn_container.appendChild(productCloneHtml);
            });

        }
        ;

    }
}




async function addToCart(productId, qty) {
    console.log(productId + " " + qty);

    const response = await fetch("AddToCart?prId=" + productId + "&qty=" + qty);

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            Swal.fire({
                icon: 'success',
                title: 'Added to Cart!',
                text: json.message,
                timer: 3000,
                showConfirmButton: true
            });
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Oops...',
                text: 'No stocks above quantity!',
            });
        }
    } else {
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: 'Failed to add item to cart. Please try again.',
        });
    }
}

//dls 
function showCurrentDlsPage() {
    const container = document.getElementById("dls-card-container");

    // Clear container (except template if exists)
    const template = document.getElementById("dls-product-card");
    container.innerHTML = "";
    if (template) {
        container.appendChild(template);
    }

    // Filter products to show only in-stock items
    const inStockProducts = allDlsProducts.filter(product => product.inStock === true);

    // Calculate start and end indices for pagination
    const startIndex = currentDlsPage * dlsItemsPerPage;
    const endIndex = Math.min(startIndex + dlsItemsPerPage, inStockProducts.length);

    // Show products for current page
    for (let i = startIndex; i < endIndex; i++) {
        const item = inStockProducts[i];
        let fakePrice1 = item.productPrice / 20;
        const fakePrice = item.productPrice + fakePrice1;

        const productCardHtml = `<div class="srp-product-card" style="display: block;">
                                    <div class="srp-product-img">
                                        <img src="${item.productImage || 'img/default.jpg'}" alt="${item.productName || 'Product'}" class="similar-product-image">
                                        <div class="srp-hover-overlay">
                                            <button class="btn btn-primary" onclick="handleAddToCart(${item.productId})">
                                                Add to Cart
                                            </button>
                                            <br>
                                            <a href="product-detail-full-width-2.html?id=${item.productId}" class="btn btn-primaryn">View Product</a>
                                        </div>
                                    </div>
                                    <div class="srp-product-info">
                                        <h4 class="srp-product-title">${item.productName || 'Product Name'}</h4>
                                        <p class="srp-price">Rs. ${formatPrice(item.productPrice)}</p>
                                        <p class="srp-fprice">Rs. ${formatPrice(fakePrice)}</p>
                                    </div>
                                </div>`;

        container.innerHTML += productCardHtml;
    }

    console.log(`Showing DLS page ${currentDlsPage + 1}, products ${startIndex + 1}-${endIndex} of ${inStockProducts.length} in-stock items`);
}

// Navigation functions for DLS products
function dlsGoToNextPage() {
    const inStockProducts = allDlsProducts.filter(product => product.inStock === true);
    const totalPages = Math.ceil(inStockProducts.length / dlsItemsPerPage);
    
    if (currentDlsPage < totalPages - 1) {
        currentDlsPage++;
        showCurrentDlsPage();
    }
}

function dlsGoToPreviousPage() {
    if (currentDlsPage > 0) {
        currentDlsPage--;
        showCurrentDlsPage();
    }
}