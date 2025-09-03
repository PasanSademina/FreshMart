const  popup = new Notification();

async  function  saveStock() {
    const pId = document.getElementById("Sproduct").value;
    const mfd = document.getElementById("Smfd").value;
    const exp = document.getElementById("Sexp").value;
    const price = document.getElementById("Sprice").value;
    const qty = document.getElementById("SQty").value;
    const SUnit = document.getElementById("SUnit").value;

    const form = new FormData();
    form.append("pId", pId);
    form.append("mfd", mfd);
    form.append("exp", exp);
    form.append("price", price);
    form.append("qty", qty);
    form.append("SUnit", SUnit);


    const response = await fetch("SaveStock", {
        method: "POST",
        body: form
    });

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            popup.success({message: json.message});

            document.getElementById("Sprice").value = "";      // Not " "
            document.getElementById("SQty").value = "";        // Not " "
            document.getElementById("Sproduct").value = "0";       // Assuming "0" is your default value
            document.getElementById("SUnit").value = "0";     // Same here
            document.getElementById("Smfd").value = "";        // Works for <input type="date">
            document.getElementById("Sexp").value = "";        // Same
            document.getElementById("Sprice").value = "";      // Not " "
        } else {
            popup.error({message: json.message});
        }
    } else {
        popup.error({message: "Failed to save product"});
    }

}
function reset() {
    document.getElementById("product_name").value = "";      // Not " "
    document.getElementById("description").value = "";        // Not " "
    document.getElementById("img1").value = "";
    document.getElementById("img2").value = "";
    document.getElementById("img3").value = "";
    document.getElementById("img4").value = "";
    document.getElementById("img5").value = "";
   

}
async function saveProduct() {

    const brand_id = document.getElementById("brand").value;
    const category_id = document.getElementById("categorie").value;
    const type_id = document.getElementById("type").value;
    const product_name = document.getElementById("product_name").value;
    const description = document.getElementById("description").value;

    const image1 = document.getElementById("img1").files[0];
    const image2 = document.getElementById("img2").files[0];
    const image3 = document.getElementById("img3").files[0];
    const image4 = document.getElementById("img4").files[0];
    const image5 = document.getElementById("img5").files[0];

    const form = new FormData();
    form.append("brand_id", brand_id);
    form.append("category_id", category_id);
    form.append("type_id", type_id);
    form.append("description", description);
    form.append("product_name", product_name);
    form.append("image1", image1);
    form.append("image2", image2);
    form.append("image3", image3);
    form.append("image4", image4);
    form.append("image5", image5);

    const response = await fetch("SaveProduct", {
        method: "POST",
        body: form
    });

    // Handle response
    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            Swal.fire({
                icon: 'success',
                title: 'Product Added!',
                text: json.message,
                timer: 3000,
                showConfirmButton: true
            });
            loadProductData();
            reset();
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Oops...',
                text: json.message
            });
        }
    } else {
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: json.message
        });
        reset();
    }
}

let allOrdersData = [];

async function loadOrderData() {
    //console.log("Loading order data ");
    try {
        const response = await fetch("loadOrderData");

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const json = await response.json();
        console.log(json);

        if (json.status) {

            if (Array.isArray(json.orderItems)) {
                allOrdersData = json.orderItems;
                displayOrders(allOrdersData); // Display al orders 
            }

            // rder status dro
            if (Array.isArray(json.orderStatuses)) {
                loadSelect("orderStatus", json.orderStatuses, "statusName", "statusId");
                setupOrderStatusFilter(); // Set up the filter event listener
            }
            if (Array.isArray(json.orderStatuses)) {
                loadSelect("orderStatuson", json.orderStatuses, "statusName", "statusId");
                setupOrderStatusFilter(); // Set up the filter event listener
            }
        } else {
            console.warn("Invalid data");
        }
    } catch (error) {
        console.error("Failed to load order data:", error);
    }
}

function setupOrderStatusFilter() {
    const orderStatusSelect = document.getElementById("orderStatus");
    if (orderStatusSelect) {
        orderStatusSelect.addEventListener("change", function () {
            const selectedStatusId = parseInt(this.value);
            filterOrdersByStatus(selectedStatusId);
        });
    }
}


function filterOrdersByStatus(statusId) {
    let filteredOrders = allOrdersData;

    if (statusId && statusId !== 0) {
        filteredOrders = allOrdersData.filter(orderItem => {
            return orderItem.orders &&
                    orderItem.orders.OrderStatus &&
                    orderItem.orders.OrderStatus.statusId === statusId;
        });
    }

    console.log(`Filtered ${filteredOrders.length} orders for status ID: ${statusId}`);
    displayOrders(filteredOrders);
}

function displayOrders(orders) {
    const tableBody = document.querySelector(".cart-summary tbody");
    if (!tableBody) {
        console.error("Table bodynot found");
        return;
    }


    tableBody.innerHTML = "";

    if (orders.length === 0) {
        tableBody.innerHTML = `
            <tr>
                <td colspan="5" class="text-center">No orders found for the selected status.</td>
            </tr>
        `;
        return;
    }


    orders.forEach(orderItem => {
        const row = createOrderRow(orderItem);
        tableBody.appendChild(row);
    });
}

function createOrderRow(orderItem) {
    const row = document.createElement("tr");

    const order = orderItem.orders;
    const product = orderItem.product;


    const imageUrl = getProductImageUrl(product.product_id);
    const orderstste = orderItem.orderItemId;
    row.innerHTML = `
        <td>
            <a href="product-detail-left-sidebar.html">
                <img width="80" alt="${product.product_name}" 
                     class="img-responsive" src="${imageUrl}">
            </a>
        </td>
        <td>
            <a href="product-detail-full-width-2.html?id=${product.product_id}" class="product-name">
                ${product.product_name}
            </a>
            <br>
            <small class="text-muted">
                Order #${order.orderid} - ${order.OrderStatus.statusName}
                <br>
                Customer: ${order.user.first_name} ${order.user.last_name}
                <br>
                Date: ${order.orderdate}
            </small>
        </td>
        <td class="text-center">
            ${orderItem.unitprice}
        </td>
        <td class="text-center">
            ${orderItem.qty}
        </td>
        <td class="text-center">
            ${orderItem.totalprice}
        </td>
        <td>
        <select class="form-control" id="orderStatuson${orderstste}" onchange="updateOrderStatusFilter(${order.orderid},${orderstste});">
            <option value="0">Change Status</option>
            <option value="1">pending</option>
            <option value="2">confirmed</option>
            <option value="5">delivered</option>
            <option value="6">cancelled</option>
        </select>
        </td>
    `;

    return row;
}
async function updateOrderStatusFilter(orderID, orderitemID) {
    const updatadetState = document.getElementById("orderStatuson" + orderitemID).value;
    const order = orderID;

    console.log(updatadetState);
    console.log(order);

    const ststus = {
        updatadetState: updatadetState,
        order: order
    };

    const ststusJson = JSON.stringify(ststus);

    const response = await fetch(
            "mangeStatus",
            {
                method: "POST",
                body: ststusJson,
                header: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            Swal.fire({
                icon: 'success',
                title: 'StatUS Changed!',
                text: json.message,
                timer: 3000,
                showConfirmButton: true
            });
            loadOrderData();
        } else {
            Swal.fire({
                icon: 'error',
                title: 'Oops...',
                text: 'Cant Change Status!',
            });
        }
    } else {
        Swal.fire({
            icon: 'error',
            title: 'Network Error',
            text: 'Failed to Change Status. Please try again.',
        });
    }

}

// Helper function to get product image URL
function getProductImageUrl(productId) {
    return `product-images/${productId}/1.jpg`;
}

function loadSelect(selectId, options, textField, valueField, includeAllOption = true) {
    const selectElement = document.getElementById(selectId);
    if (!selectElement) {
        console.error(`Select element with ID '${selectId}' not found`);
        return;
    }

    // Clear existing options
    selectElement.innerHTML = "";

    // Add "All" option for filtering (optional)
    if (includeAllOption && selectId === "orderStatus") {
        const allOption = document.createElement("option");
        allOption.value = "0";
        allOption.textContent = "All Statuses";
        selectElement.appendChild(allOption);
    }

    // Add options from data
    options.forEach(option => {
        const optionElement = document.createElement("option");
        optionElement.value = option[valueField];
        optionElement.textContent = option[textField];
        selectElement.appendChild(optionElement);
    });
}

// Utility function to show error messages
function showErrorMessage(message) {
    const errorContainer = document.getElementById("errorContainer");
    if (errorContainer) {
        errorContainer.innerHTML = `<div class="error-message">${message}</div>`;
        errorContainer.style.display = "block";

        // Auto-hide after 5 seconds
        setTimeout(() => {
            errorContainer.style.display = "none";
        }, 5000);
    } else {
        console.error(message);
        alert(message); // Fallback to alert if no error container
    }
}

// Search functionality (bonus feature)
function setupOrderSearch() {
    const searchInput = document.getElementById("orderSearch");
    if (searchInput) {
        searchInput.addEventListener("input", function () {
            const searchTerm = this.value.toLowerCase();
            const currentStatusId = parseInt(document.getElementById("orderStatus").value) || 0;

            // Start with status-filtered orders
            let filteredOrders = currentStatusId === 0 ?
                    allOrdersData :
                    allOrdersData.filter(item => item.orders.OrderStatus.statusId === currentStatusId);

            // Apply search filter
            if (searchTerm) {
                filteredOrders = filteredOrders.filter(orderItem => {
                    const order = orderItem.orders;
                    const product = orderItem.product;

                    return (
                            order.orderid.toString().includes(searchTerm) ||
                            order.user.first_name.toLowerCase().includes(searchTerm) ||
                            order.user.last_name.toLowerCase().includes(searchTerm) ||
                            order.user.email.toLowerCase().includes(searchTerm) ||
                            product.product_name.toLowerCase().includes(searchTerm)
                            );
                });
            }

            displayOrders(filteredOrders);
        });
    }
}

// Initialize everything when DOM is loaded
document.addEventListener("DOMContentLoaded", function () {
    loadOrderData();
    setupOrderSearch(); // Optional: set up search functionality
});

// Optional: Add some CSS styles for better order information display
const orderTableStyles = `
    <style>
        .cart-summary .text-muted {
            font-size: 0.85em;
            color: #666;
            line-height: 1.3;
        }
        .cart-summary .product-name {
            font-weight: bold;
            text-decoration: none;
            color: #333;
        }
        .cart-summary .product-name:hover {
            color: #007bff;
        }
        .cart-summary img {
            border-radius: 4px;
        }
    </style>
`;

// Add styles to document head
document.addEventListener("DOMContentLoaded", function () {
    document.head.insertAdjacentHTML('beforeend', orderTableStyles);
    loadOrderData();
    setupOrderSearch();
});


async function loadProductData() {
    loadOrderData();
    try {
        const response = await fetch("LoadProductData");

        if (response.ok) {
            const json = await response.json();
            //console.log(json);
            if (json.status) {

                if (Array.isArray(json.brandList)) {
                    loadSelect("brand2", json.brandList, "brand_name", "brand_id");
                }

                if (Array.isArray(json.categoriesList)) {
                    loadSelect("categories2", json.categoriesList, "category_name", "category_id");
                }

                if (Array.isArray(json.brandList)) {
                    loadSelect("brand", json.brandList, "brand_name", "brand_id");
                }

                if (Array.isArray(json.categoriesList)) {
                    loadSelect("categorie", json.categoriesList, "category_name", "category_id");
                }

                if (Array.isArray(json.typeList)) {
                    loadSelect("type", json.typeList, "name", "id");
                }

                if (Array.isArray(json.cityList)) {
                    loadSelect("city", json.cityList, "name", "id");
                }
                if (Array.isArray(json.prductList)) {
                    loadSelect("Sproduct", json.prductList, "product_name", "product_id")
                }
                if (Array.isArray(json.unitList)) {
                    loadSelect("SUnit", json.unitList, "name", "id")
                }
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

function loadSelect(selectId, list, property, idProperty = 'id') {
    const select = document.getElementById(selectId);
    if (!select) {

        return;
    }
    // Clear existing options except the first
    select.length = 1;

    list.forEach(item => {

        const option = document.createElement("option");
        option.value = item[idProperty]; // Use the correct ID property
        option.innerHTML = item[property];
        select.appendChild(option);
    });
}

function showError(message) {
    const messageDiv = document.getElementById("message");
    if (messageDiv) {
        messageDiv.innerHTML = message;
    }

    if (typeof popup !== "undefined" && popup.error) {
        popup.error({message});
    } else {
        alert(message); // Fallback if popup is not defined
    }
}




async function Brandreg() {

    const brand_name = document.getElementById("Nbrand").value;



    const brand = {
        brand_name: brand_name
    };



    const brandJson = JSON.stringify(brand);

    const  response = await fetch(
            "BrandReg",
            {
                method: "POST",
                body: brandJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) { // success (status code 200 )

        const json = await response.json();

        if (json.status) {
            document.getElementById("message").className = "text-successs";
            document.getElementById("message").innerHTML = json.message;
            document.getElementById("Nbrand").value = "";
            popup.success({
                message: json.message

            });
            loadProductData();
        } else {

            document.getElementById("message").innerHTML = json.message;
            popup.error({
                message: json.message
            });
        }
    } else {
        document.getElementById("message").innerHTML = "Registration Failed. Please Try Again";
    }
}

async function Catreg() {
    const cat_name = document.getElementById("NCat").value;



    const cat = {
        cat_name: cat_name
    };



    const catJson = JSON.stringify(cat);

    const  response = await fetch(
            "CatReg",
            {
                method: "POST",
                body: catJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) { // success

        const json = await response.json();

        if (json.status) {
            document.getElementById("message").className = "text-successs";
            document.getElementById("message").innerHTML = json.message;
            document.getElementById("NCat").value = "";
            popup.success({
                message: json.message

            });
            loadProductData();
        } else {

            document.getElementById("message").innerHTML = json.message;
            popup.error({
                message: json.message

            });
            //custom message
            // console.log(json.message);  

        }

    } else {
        document.getElementById("message").innerHTML = "Registration Failed. Please Try Again";
    }

}

async function CityReg() {
    const city_name = document.getElementById("Ncity").value;



    const city = {
        city_name: city_name
    };



    const cityJson = JSON.stringify(city);

    const  response = await fetch(
            "CityReg",
            {
                method: "POST",
                body: cityJson,
                headers: {
                    "Content-Type": "application/json"
                }
            }
    );

    if (response.ok) { // success (status code 200 )

        const json = await response.json();

        if (json.status) {
            document.getElementById("message").className = "text-successs";
            document.getElementById("message").innerHTML = json.message;

            // Clear the input field on success
            document.getElementById("Ncity").value = "";

            popup.success({
                message: json.message

            });
            loadProductData();

        } else {

            document.getElementById("message").innerHTML = json.message;
            popup.error({
                message: json.message

            });

        }

    } else {
        document.getElementById("message").innerHTML = "Registration Failed. Please Try Again";
    }

}

