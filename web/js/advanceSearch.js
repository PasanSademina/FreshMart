// Main function to load product data and populate brand filters

async function loadProductData() {
    try {
        const response = await fetch("loadAdvanceProductData");
        if (response.ok) {
            const json = await response.json();
            console.log(json);
            if (json.status) {
                if (Array.isArray(json.productList)) {
                    const uniqueBrands = extractUniqueBrands(json.productList);
                    const uniqueCategories = extractUniqueCategories(json.productList);
                    const uniqueTypes = extractUniqueTypes(json.productList);

                    console.log('Extracted brands:', uniqueBrands);
                    console.log('Extracted categories:', uniqueCategories);
                    console.log('Extracted types:', uniqueTypes);

                    loadBrandFilter("brandOptions", uniqueBrands);
                    loadCategoryFilter("categoryOptions", uniqueCategories);
                    loadTypeFilter("typeOptions", uniqueTypes);
                }

                if (Array.isArray(json.brandList)) {
                    loadBrandFilter("brandOptions", json.brandList);
                }
                if (Array.isArray(json.categoryList)) {
                    loadCategoryFilter("categoryOptions", json.categoryList);
                }
                if (Array.isArray(json.typeList)) {
                    loadTypeFilter("typeOptions", json.typeList);
                }
                checkAllFilters();


            } else {
                showError("Unable to get product data! Please try again later.");
            }
        } else {
            showError("Unable to get product data! Please try again later.");
        }
    } catch (error) {
        console.error("Fetch error:", error);
        showError("Something went wrong! Please check your connection or try again later.");
    }
}

function extractUniqueBrands(productList) {
    const brandMap = new Map();

    productList.forEach(product => {
        if (product.brand && product.brand.brand_id) {
            const brandId = product.brand.brand_id;
            if (!brandMap.has(brandId)) {
                brandMap.set(brandId, {
                    brand_id: product.brand.brand_id,
                    brand_name: product.brand.brand_name,
                    product_count: 1
                });
            } else {
                brandMap.get(brandId).product_count++;
            }
        }
    });

    return Array.from(brandMap.values());
}

function extractUniqueTypes(productList) {
    const typeMap = new Map();

    productList.forEach(product => {
        
        let typeObj = null;
        let typeId = null;
        let typeName = null;

        if (product.type) {
            if (product.type.id) {
           
                typeId = product.type.id;
                typeName = product.type.name;
                typeObj = product.type;
            } else if (product.type.type_id) {
                
                typeId = product.type.type_id;
                typeName = product.type.type_name;
                typeObj = product.type;
            }
        } else if (product.product_type) {
            // Alternative structure: product.product_type
            if (product.product_type.id) {
                typeId = product.product_type.id;
                typeName = product.product_type.name;
                typeObj = product.product_type;
            } else if (product.product_type.type_id) {
                typeId = product.product_type.type_id;
                typeName = product.product_type.type_name;
                typeObj = product.product_type;
            }
        }

        if (typeId && typeName) {
            if (!typeMap.has(typeId)) {
                typeMap.set(typeId, {
                    id: typeId,
                    name: typeName,
                    product_count: 1
                });
            } else {
                typeMap.get(typeId).product_count++;
            }
        }
    });

    return Array.from(typeMap.values());
}

function extractUniqueCategories(productList) {
    const categoryMap = new Map();

    productList.forEach(product => {
        // Handle different possible data structures for category
        let categoryId = null;
        let categoryName = null;

        if (product.categories) {
            if (product.categories.category_id) {
                // Structure: product.categories.category_id and product.categories.category_name
                categoryId = product.categories.category_id;
                categoryName = product.categories.category_name;
            } else if (product.categories.id) {
                // Structure: product.categories.id and product.categories.name
                categoryId = product.categories.id;
                categoryName = product.categories.name;
            }
        } else if (product.category) {
            // Alternative structure: product.category
            if (product.category.category_id) {
                categoryId = product.category.category_id;
                categoryName = product.category.category_name;
            } else if (product.category.id) {
                categoryId = product.category.id;
                categoryName = product.category.name;
            }
        }

        if (categoryId && categoryName) {
            if (!categoryMap.has(categoryId)) {
                categoryMap.set(categoryId, {
                    category_id: categoryId,
                    category_name: categoryName,
                    product_count: 1
                });
            } else {
                categoryMap.get(categoryId).product_count++;
            }
        }
    });

    return Array.from(categoryMap.values());
}

function loadBrandFilter(containerId, brandList) {
    const container = document.getElementById(containerId);
    if (!container) {
        console.warn(`Container element with id '${containerId}' not found.`);
        return;
    }

    container.innerHTML = '';

    if (!Array.isArray(brandList) || brandList.length === 0) {
        console.warn('Brand list is empty or not an array');
        return;
    }

    brandList.forEach(brand => {
        const listItem = createBrandCheckboxItem(brand);
        container.appendChild(listItem);
    });

    console.log(`Loaded ${brandList.length} brands into ${containerId}`);
}

function loadCategoryFilter(containerId, categoryList) {
    const container = document.getElementById(containerId);
    if (!container) {
        console.warn(`Container element with id '${containerId}' not found.`);
        return;
    }

    container.innerHTML = '';

    if (!Array.isArray(categoryList) || categoryList.length === 0) {
        console.warn('Category list is empty or not an array');
        return;
    }

    categoryList.forEach(category => {
        const listItem = createCategoryCheckboxItem(category);
        container.appendChild(listItem);
    });

    console.log(`Loaded ${categoryList.length} categories into ${containerId}`);
}

function loadTypeFilter(containerId, typeList) {
    const container = document.getElementById(containerId);
    if (!container) {
        console.warn(`Container element with id '${containerId}' not found.`);
        return;
    }

    // Clear existing content
    container.innerHTML = '';

    if (!Array.isArray(typeList) || typeList.length === 0) {
        console.warn('Type list is empty or not an array');
        return;
    }

    typeList.forEach(type => {
        const listItem = createTypeCheckboxItem(type);
        container.appendChild(listItem);
    });

    console.log(`Loaded ${typeList.length} types into ${containerId}`);
}

function createBrandCheckboxItem(brand) {
    const li = document.createElement('li');
    li.id = `brand-${brand.brand_id}`;

    li.innerHTML = `
        <label class="check">
            <span class="custom-checkbox">
                <input type="checkbox" value="${brand.brand_id}" name="brand" data-brand-name="${brand.brand_name}">
                <span class="checkmark"></span>
            </span>
            <a>${brand.brand_name} <span class="quantity"></span></a>
        </label>
    `;

    return li;
}


function createCategoryCheckboxItem(category) {
    const li = document.createElement('li');
    li.id = `category-${category.category_id}`;

    li.innerHTML = `
        <label class="check">
            <span class="custom-checkbox">
                <input type="checkbox" value="${category.category_id}" name="category" data-category-name="${category.category_name}">
                <span class="checkmark"></span>
            </span>
            <a>${category.category_name} <span class="quantity"></span></a>
        </label>
    `;

    return li;
}


function createTypeCheckboxItem(type) {
    const li = document.createElement('li');
    li.id = `type-${type.id}`;

    li.innerHTML = `
        <label class="check">
            <span class="custom-checkbox">
                <input type="checkbox" value="${type.id}" name="type" data-type-name="${type.name}">
                <span class="checkmark"></span>
            </span>
            <a>${type.name} <span class="quantity"></span></a>
        </label>
    `;

    return li;
}

// Function to get selected brand IDs
function getSelectedBrands() {
    const checkedBoxes = document.querySelectorAll('#brandOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => ({
            id: checkbox.value,
            name: checkbox.dataset.brandName
        }));
}

// Function to get selected category IDs
function getSelectedCategories() {
    const checkedBoxes = document.querySelectorAll('#categoryOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => ({
            id: checkbox.value,
            name: checkbox.dataset.categoryName
        }));
}

// Function to get selected type IDs
function getSelectedTypes() {
    const checkedBoxes = document.querySelectorAll('#typeOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => ({
            id: checkbox.value,
            name: checkbox.dataset.typeName
        }));
}

// Function to get selected brand IDs only (for API calls)
function getSelectedBrandIds() {
    const checkedBoxes = document.querySelectorAll('#brandOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => checkbox.value);
}

// Function to get selected category IDs only (for API calls)
function getSelectedCategoryIds() {
    const checkedBoxes = document.querySelectorAll('#categoryOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => checkbox.value);
}

// Function to get selected type IDs only (for API calls)
function getSelectedTypeIds() {
    const checkedBoxes = document.querySelectorAll('#typeOptions input[type="checkbox"]:checked');
    return Array.from(checkedBoxes).map(checkbox => checkbox.value);
}

// Function to clear all brand selections
function clearBrandSelection() {
    const checkboxes = document.querySelectorAll('#brandOptions input[type="checkbox"]');
    checkboxes.forEach(checkbox => {
        checkbox.checked = false;
    });
}

// Function to clear all category selections
function clearCategorySelection() {
    const checkboxes = document.querySelectorAll('#categoryOptions input[type="checkbox"]');
    checkboxes.forEach(checkbox => {
        checkbox.checked = false;
    });
}

// Function to clear all type selections
function clearTypeSelection() {
    const checkboxes = document.querySelectorAll('#typeOptions input[type="checkbox"]');
    checkboxes.forEach(checkbox => {
        checkbox.checked = false;
    });
}

// Function to clear all filter selections
function clearAllFilters() {
    clearBrandSelection();
    clearCategorySelection();
    clearTypeSelection();
}

// Function to set brand selections programmatically
function setBrandSelection(brandIds) {
    // Clear all first
    clearBrandSelection();

    // Set selected brands
    brandIds.forEach(brandId => {
        const checkbox = document.querySelector(`#brandOptions input[value="${brandId}"]`);
        if (checkbox) {
            checkbox.checked = true;
        }
    });
}

// Function to set category selections programmatically
function setCategorySelection(categoryIds) {
    // Clear all first
    clearCategorySelection();

    // Set selected categories
    categoryIds.forEach(categoryId => {
        const checkbox = document.querySelector(`#categoryOptions input[value="${categoryId}"]`);
        if (checkbox) {
            checkbox.checked = true;
        }
    });
}

// Function to set type selections programmatically
function setTypeSelection(typeIds) {
    // Clear all first
    clearTypeSelection();

    // Set selected types
    typeIds.forEach(typeId => {
        const checkbox = document.querySelector(`#typeOptions input[value="${typeId}"]`);
        if (checkbox) {
            checkbox.checked = true;
        }
    });
}

// Event listener for brand filter changes
function setupBrandFilterEvents() {
    const brandContainer = document.getElementById('brandOptions');
    if (brandContainer) {
        brandContainer.addEventListener('change', function (e) {
            if (e.target.type === 'checkbox') {
                // Handle brand filter change
                console.log('Brand filter changed:', getSelectedBrands());

                // Automatically apply filters when changed
                applyFilters();
            }
        });
    }
}

// Event listener for category filter changes
function setupCategoryFilterEvents() {
    const categoryContainer = document.getElementById('categoryOptions');
    if (categoryContainer) {
        categoryContainer.addEventListener('change', function (e) {
            if (e.target.type === 'checkbox') {
                // Handle category filter change
                console.log('Category filter changed:', getSelectedCategories());

                // Automatically apply filters when changed
                applyFilters();
            }
        });
    }
}

// Event listener for type filter changes
function setupTypeFilterEvents() {
    const typeContainer = document.getElementById('typeOptions');
    if (typeContainer) {
        typeContainer.addEventListener('change', function (e) {
            if (e.target.type === 'checkbox') {
                // Handle type filter change
                console.log('Type filter changed:', getSelectedTypes());

                // Automatically apply filters when changed
                applyFilters();
            }
        });
    }
}

// Setup all filter events
function setupAllFilterEvents() {
    setupBrandFilterEvents();
    setupCategoryFilterEvents();
    setupTypeFilterEvents();
}

// Function to create comprehensive filter JSON object
function createFilterJsonObject() {
    const selectedBrands = getSelectedBrands();
    const selectedCategories = getSelectedCategories();
    const selectedTypes = getSelectedTypes();

    const filterData = {
        // Brand filters
        brandFilters: {
            brandIds: selectedBrands.map(brand => brand.id),
            brandNames: selectedBrands.map(brand => brand.name),
            brands: selectedBrands
        },

        // Category filters
        categoryFilters: {
            categoryIds: selectedCategories.map(category => category.id),
            categoryNames: selectedCategories.map(category => category.name),
            categories: selectedCategories
        },

        // Type filters
        typeFilters: {
            typeIds: selectedTypes.map(type => type.id),
            typeNames: selectedTypes.map(type => type.name),
            types: selectedTypes
        },

        // Additional filter criteria (you can extend this)
        filterCriteria: {
            hasFilters: selectedBrands.length > 0 || selectedCategories.length > 0 || selectedTypes.length > 0,
            filterCount: selectedBrands.length + selectedCategories.length + selectedTypes.length,
            timestamp: new Date().toISOString()
        },

        // Pagination and sorting (optional)
        pagination: {
            page: 1,
            limit: 10,
            sortBy: 'name',
            sortOrder: 'asc'
        }
    };

    return filterData;
}

// Function to send filter data to SearchProducts.java
async function sendFilterDataToServer() {
    const filterJsonObject = createFilterJsonObject();

    console.log('Sending filter data to server:', filterJsonObject);

    try {
        const response = await fetch('SearchProducts', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Accept': 'application/json'
            },
            body: JSON.stringify(filterJsonObject)
        });

        if (response.ok) {
            const result = await response.json();
            console.log('Server response:', result);

            if (result.status) {
                // Handle successful response
                handleSearchSuccess(result);
                return result;
            } else {
                // Handle server error
                handleSearchError(result.message || 'Search failed');
                return null;
            }
        } else {
            // Handle HTTP error
            const errorText = await response.text();
            console.error('HTTP Error:', response.status, errorText);
            handleSearchError(`Server error: ${response.status}`);
            return null;
        }
    } catch (error) {
        console.error('Network error:', error);
        handleSearchError('Network error occurred. Please check your connection.');
        return null;
    }
}


function handleSearchSuccess(result) {
    let count2 = 0; 
    
    if (result.products && Array.isArray(result.products)) {
        count2 = result.products.length; 
        console.log(`Found ${count2} products`);
        
        
        displaySearchResults(result.products);
        // Update result count
        updateResultCount(count2, result.totalCount || count2);
       
        // Show success message (optional)
        showSuccessMessage(`Found ${count2} products matching your filters`);
        
        
    } else {
        console.warn('No products found or invalid response structure');
        displaySearchResults([]);
        updateResultCount(0, 0);
        showInfoMessage('No products found matching your filters');
        // count2 remains 0
    }
    
    
    console.log('Total result count stored in variable:', count2);
    document.getElementById("count2").innerHTML = count2;
    
    // Return the count if needed elsewhere
    return count2;
}

// Function to handle search errors
function handleSearchError(errorMessage) {
    console.error('Search error:', errorMessage);
    showError(errorMessage);

    // Optionally clear results or show empty state
    displaySearchResults([]);
    updateResultCount(0, 0);
}

// Function to update product search with automatic server call
async function updateProductSearch() {
    const result = await sendFilterDataToServer();
    return result;
}

// Function to trigger search when filters change
async function applyFilters() {
    const filterData = createFilterJsonObject();

    // Show loading state
    showLoadingState(true);

    try {
        const result = await sendFilterDataToServer();
        if (result) {
            console.log('Filters applied successfully');
        }
    } finally {
        // Hide loading state
        showLoadingState(false);
    }
}

// Function to get simple filter object (backward compatibility)
function getFilterObject() {
    return {
        brandIds: getSelectedBrandIds(),
        categoryIds: getSelectedCategoryIds(),
        typeIds: getSelectedTypeIds()
    };
}

// Utility functions for UI feedback
function showLoadingState(isLoading) {
    const loadingElement = document.getElementById('searchLoading');
    if (loadingElement) {
        loadingElement.style.display = isLoading ? 'block' : 'none';
    }

    // Disable/enable filter controls
    const filterControls = document.querySelectorAll('#brandOptions input, #categoryOptions input, #typeOptions input');
    filterControls.forEach(control => {
        control.disabled = isLoading;
    });
}

function updateResultCount(currentCount, totalCount) {
    const countElement = document.getElementById('resultCount');
    if (countElement) {
        countElement.textContent = `Showing ${currentCount} of ${totalCount} products`;
    }
}

function showSuccessMessage(message) {
    console.log('Success:', message);
}

function showInfoMessage(message) {
    console.log('Info:', message);
}

function displaySearchResults(products) {
    console.log('Displaying products:', products);

    const resultsContainer = document.getElementById('searchResults');
    if (!resultsContainer) {
        console.warn('Search results container not found');
        return;
    }

    resultsContainer.innerHTML = '';

    if (products.length === 0) {
        resultsContainer.innerHTML = '<div class="no-results">No products found matching your filters</div>';
        return;
    }

    // Create product elements for each product
    products.forEach(product => {
        const productElement = createProductElement(product);
        resultsContainer.appendChild(productElement);
    });
}

function createProductElement(product) {
    const productDiv = document.createElement('div');
    productDiv.className = 'product-item';
    

    
    const productId = product.productId || 0;
    const productName = product.productName || 'Product Name';
    const productPrice = product.price ? `${product.price.toFixed(2)}` : 'Price not available';
    const productDescription = product.description || 'No description available';
    const stockQty = product.stock && product.stock.qty ? product.stock.qty : 0;
    const brandName = product.brand && product.brand.brand_name ? product.brand.brand_name : '';
    const categoryName = product.categories && product.categories.category_name ? product.categories.category_name : '';

    // Create the HTML structure
    productDiv.innerHTML = `
        <div class="row">
            <div class="col-lg-4 col-md-4 col-sm-6 col-xs-12">
                <div class="product-image">
                    <a href="product-detail-full-width-2.html?id=${productId}">
                        <img class="img-responsive" src="product-images/${productId}/1.jpg" alt="${productName}">
    
                    </a>
                </div>
            </div>

            <div class="col-lg-8 col-md-8 col-sm-6 col-xs-12">
                <div class="product-info">
                    <div class="product-title">
                        <a href="product-detail-full-width-2.html?id=${productId}" id="productName-${productId}">
                            ${productName}
                        </a>
                    </div>
                    <div class="product-price">
                        <span class="sale-price" id="productPrice-${productId}">${productPrice}</span>
                    </div>

                    <div class="product-stock">
                        <i class="fa fa-check-square-o"></i>
                        <span class="sale-price" id="StockQty-${productId}">${stockQty}</span> In stock  
                    </div>

                    <div class="product-description">
                        <p id="productDescription-${productId}">${productDescription}</p>
                    </div>

                    ${brandName || categoryName ? `
                    <div class="product-meta">
                        ${brandName ? `<span class="brand-info">Brand: ${brandName}</span>` : ''}
                        <br>
                        ${categoryName ? `<span class="category-info">Category: ${categoryName}</span>` : ''}
                    </div>` : ''}

                    <div class="product-buttons">
                        <a class="add-to-cart" href="#" onclick="handleAddToCart(${productId})">
                            <i class="fa fa-shopping-basket" aria-hidden="true"></i>
                            <span>Add To Cart</span>
                        </a>         
                    </div>
                </div>
            </div>
        </div>
    `;
    return productDiv;
}

document.addEventListener('DOMContentLoaded', function () {
    loadProductData();
    setupAllFilterEvents();
});

function handleAddToCart(productId) {
    if (typeof addToCart === 'function') {
        addToCart(productId, 1);
    } else {
        console.log('Add to cart:', productId);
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


function formatCurrency(amount) {
    if (amount === null || amount === undefined) {
        return 'Price not available';
    }
    return `${parseFloat(amount).toFixed(2)}`;
}

function truncateText(text, maxLength = 100) {
    if (!text)
        return 'No description available';
    if (text.length <= maxLength)
        return text;
    return text.substring(0, maxLength) + '...';
}

function checkAllFilters() {
    document.querySelectorAll('input[type="checkbox"]').forEach(cb => cb.checked = true);
    updateProductSearch();
}