// Initialize dashboard when page loads
document.addEventListener('DOMContentLoaded', function() {
    loadAllData();
});

// Main function to load all dashboard data
function loadAllData() {
    console.log("Loading dashboard data...");
    
    fetch("AdminDashboardServlet") // Adjust path as needed for your project structure
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(data => {
            console.log("Data loaded successfully:", data);
            
            if (data.status) {
                // Load all sections with the received data
                loadUsers(data.users);
                loadProducts(data.products);
                loadCategories(data.categories);
                loadBrands(data.brands);
                loadTypes(data.types);
                loadStock(data.stock);
            } else {
                console.error("Server error:", data.message);
                showError("Failed to load dashboard data: " + (data.message || "Unknown error"));
            }
        })
        .catch(error => {
            console.error('Error loading dashboard data:', error);
            showError("Error connecting to server. Please check your connection and try again.");
        });
}

// Load users data into the table
function loadUsers(users) {
    const tbody = document.getElementById('users-tbody');
    const loading = document.getElementById('users-loading');
    const table = document.getElementById('users-table');
    
    if (!users || users.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="no-data">No users found</td></tr>';
    } else {
        tbody.innerHTML = '';
        users.forEach(user => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${user.id}</td>
                <td>${user.first_name}</td>
                <td>${user.last_name}</td>
                <td>${user.mobile}</td>
                <td>${user.email}</td>
                <td class="date">${formatDate(user.created_at)}</td>
                <td><span class="status-${user.is_active ? 'Admin' : 'Client'}">${user.is_active ? 'Admin' : 'Client'}</span></td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Load products data into the table
function loadProducts(products) {
    const tbody = document.getElementById('products-tbody');
    const loading = document.getElementById('products-loading');
    const table = document.getElementById('products-table');
    
    if (!products || products.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="no-data">No products found</td></tr>';
    } else {
        tbody.innerHTML = '';
        products.forEach(product => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${product.product_id}</td>
                <td>${product.product_name}</td>
                <td>${product.category}</td>
                <td>${product.brand}</td>
                <td>${product.description}</td>
                <td>${product.type}</td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Load categories data into the table
function loadCategories(categories) {
    const tbody = document.getElementById('categories-tbody');
    const loading = document.getElementById('categories-loading');
    const table = document.getElementById('categories-table');
    
    if (!categories || categories.length === 0) {
        tbody.innerHTML = '<tr><td colspan="2" class="no-data">No categories found</td></tr>';
    } else {
        tbody.innerHTML = '';
        categories.forEach(category => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${category.id}</td>
                <td>${category.name}</td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Load brands data into the table
function loadBrands(brands) {
    const tbody = document.getElementById('brands-tbody');
    const loading = document.getElementById('brands-loading');
    const table = document.getElementById('brands-table');
    
    if (!brands || brands.length === 0) {
        tbody.innerHTML = '<tr><td colspan="2" class="no-data">No brands found</td></tr>';
    } else {
        tbody.innerHTML = '';
        brands.forEach(brand => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${brand.id}</td>
                <td>${brand.name}</td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Load types data into the table
function loadTypes(types) {
    const tbody = document.getElementById('types-tbody');
    const loading = document.getElementById('types-loading');
    const table = document.getElementById('types-table');
    
    if (!types || types.length === 0) {
        tbody.innerHTML = '<tr><td colspan="2" class="no-data">No types found</td></tr>';
    } else {
        tbody.innerHTML = '';
        types.forEach(type => {
            const row = tbody.insertRow();
            row.innerHTML = `
                <td>${type.id}</td>
                <td>${type.name}</td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Load stock data into the table
function loadStock(stock) {
    const tbody = document.getElementById('stock-tbody');
    const loading = document.getElementById('stock-loading');
    const table = document.getElementById('stock-table');
    
    if (!stock || stock.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="no-data">No stock found</td></tr>';
    } else {
        tbody.innerHTML = '';
        stock.forEach(item => {
            const row = tbody.insertRow();
            const isExpiringSoon = isExpiring(item.exp);
            const isLowStock = item.qty <= 10; // Assuming 10 or less is low stock
            const isOutOfStock = item.qty === 0;
            
            if (isExpiringSoon) {
                row.className = 'expiring-soon';
            }
            
            const qtyClass = isOutOfStock ? 'out-of-stock' : (isLowStock ? 'low-stock' : '');
            
            row.innerHTML = `
                <td>${item.id}</td>
                <td class="${qtyClass}">${item.qty}${isLowStock && !isOutOfStock ? ' ⚠️' : ''}${isOutOfStock ? ' ❌' : ''}</td>
                <td class="date">${formatDate(item.mfd)}</td>
                <td class="date ${isExpiringSoon ? 'expiring' : ''}">${formatDate(item.exp)}${isExpiringSoon ? ' ⏰' : ''}</td>
                <td>${item.product}</td>
                <td class="price">LKR ${parseFloat(item.price).toFixed(2)}</td>
                <td>${item.unit}</td>
            `;
        });
    }
    
    loading.style.display = 'none';
    table.style.display = 'table';
}

// Utility function to format dates
function formatDate(dateStr) {
    try {
        const date = new Date(dateStr);
        if (isNaN(date.getTime())) {
            return dateStr; // Return original string if invalid date
        }
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    } catch (error) {
        return dateStr;
    }
}

// Check if item is expiring soon (within 7 days)
function isExpiring(expDateStr) {
    try {
        const expDate = new Date(expDateStr);
        const today = new Date();
        const diffTime = expDate - today;
        const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
        return diffDays <= 7 && diffDays >= 0;
    } catch (error) {
        return false;
    }
}

// Show error message
function showError(message) {
    // Create error message element
    const errorDiv = document.createElement('div');
    errorDiv.className = 'error-message';
    errorDiv.innerHTML = `
        <div class="error-content">
            <h3>⚠️ Error</h3>
            <p>${message}</p>
            <button onclick="this.parentElement.parentElement.remove(); loadAllData();">Retry</button>
        </div>
    `;
    
    // Insert at the beginning of container
    const container = document.querySelector('.container');
    container.insertBefore(errorDiv, container.firstChild);
    
    // Hide all loading indicators and show error state
    hideAllLoadingIndicators();
}

// Hide all loading indicators
function hideAllLoadingIndicators() {
    const loadingElements = document.querySelectorAll('[id$="-loading"]');
    loadingElements.forEach(element => {
        element.style.display = 'none';
    });
}

// Print functionality
function printDashboard() {
    window.print();
}

// Go back functionality
function goBack() {
    if (window.history.length > 1) {
        window.history.back();
    } else {
        // If no history, redirect to a default page
        window.location.href = '/'; // Adjust as needed
    }
}

// Refresh data function
function refreshData() {
    // Show loading indicators again
    document.querySelectorAll('[id$="-loading"]').forEach(element => {
        element.style.display = 'block';
    });
    
    // Hide tables
    document.querySelectorAll('[id$="-table"]').forEach(table => {
        table.style.display = 'none';
    });
    
    // Remove any existing error messages
    document.querySelectorAll('.error-message').forEach(error => {
        error.remove();
    });
    
    // Reload data
    loadAllData();
}

// Add keyboard shortcuts
document.addEventListener('keydown', function(event) {
    // Ctrl+R or F5 to refresh
    if ((event.ctrlKey && event.key === 'r') || event.key === 'F5') {
        event.preventDefault();
        refreshData();
    }
    
    // Ctrl+P to print
    if (event.ctrlKey && event.key === 'p') {
        event.preventDefault();
        printDashboard();
    }
});

// Optional: Auto-refresh every 5 minutes
// Uncomment the following lines if you want auto-refresh
/*
setInterval(function() {
    console.log("Auto-refreshing dashboard data...");
    refreshData();
}, 300000); // 5 minutes
*/