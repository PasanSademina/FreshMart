async function loadData() {
    console.log("oke11");
    getUserData();
    getCityData();
    getDevData();
}

function disableField(fieldId) {
    const field = document.getElementById(fieldId);
    if (field) {

        field.readOnly = true;
        field.style.backgroundColor = "#f0f0f0"; // Greyed-out look
        field.style.cursor = "not-allowed";      // Pointer change
    }
}

function disableMobile() {
    disableField("mobile");
}

function disabFirstName() {
    disableField("firstName");
}

function disableLastName() {
    disableField("lastName");

}
function disabDevFee() {
    disableField("devFee");
}
function disableDevDesc() {
    disableField("devDes");
}


function disableEmailField() {
    const emailField = document.getElementById("email");


    if (emailField) {
        emailField.readOnly = true;
        emailField.style.backgroundColor = "#f0f0f0";
        emailField.style.cursor = "not-allowed";
    }
}

function setElementValue(elementId, value) {
    const element = document.getElementById(elementId);
    if (element) {
        element.value = value || "";
    } else {
        console.warn(`Element with ID '${elementId}' not found`);
    }
}

async function getUserData() {
    try {
        const response = await fetch("LoadCardData");
        if (!response.ok) {
            throw new Error("Failed to fetch user data");
        }
        const json = await response.json();
        console.log("Loaded JSON:", json);

        // Set basic user info with null checks
        setElementValue("firstName", json.firstName);
        setElementValue("lastName", json.lastName);
        setElementValue("email", json.email);
        setElementValue("mobile", json.mobile);
        setElementValue("since", json.since);

        disableEmailField();
        loadCartItems();
        disableMobile();
        disabFirstName();
        disableLastName();
        getDevData();

        // Get address
        const address = (json.addressList && json.addressList.length > 0) ? json.addressList[0] : null;
        if (address) {
            console.log("Address found:", address);
            setElementValue("address", address.street_address);
            setElementValue("state", address.state?.trim());
            setElementValue("zipcode", address.postalCode);

            // Set city dropdown by value if city data exists
            document.getElementById("city").value = address.city?.id || "";
        } else {
            console.warn("No address found in addressList");
        }
    } catch (error) {
        console.error("Error loading user data:", error);
    }
}

async function getCityData() {
    try {
        console.log("Loading city data...");
        const response = await fetch("CityData");
        if (!response.ok) {
            throw new Error("Failed to fetch city data");
        }

        const json = await response.json();
        const citySelect = document.getElementById("city");

        if (!citySelect) {
            console.warn("City select element not found");
            return;
        }

        // Clear existing options first
        citySelect.innerHTML = '<option value="">Select a city</option>';

        json.forEach(city => {
            const option = document.createElement("option");
            option.textContent = city.name;
            option.value = city.id;
            citySelect.appendChild(option);
        });

        console.log(`Loaded ${json.length} cities`);
    } catch (error) {
        console.error("Error loading city data:", error);
    }
}

async function getDevData() {
    try {
        const response = await fetch("DeliveryData");
        if (!response.ok) {
            throw new Error("Failed to fetch Delivery data");
        }

        const json = await response.json();
        const DevSelect = document.getElementById("devtype");

        if (!DevSelect) {
            return;
        }
        // Clear existing options first
        DevSelect.innerHTML = '<option value="">Select a Delivery</option>';

        json.forEach(city => {
            const option = document.createElement("option");
            option.textContent = city.name;
            option.value = city.id;
            DevSelect.appendChild(option);
        });

        console.log(`Loaded ${json.length} Delivery`);
    } catch (error) {
        console.error("Error loading delivery data:", error);
    }
}

function setDevFee() {
    let DevFee = document.getElementById("devtype").value;
    console.log(DevFee);
    
    if (DevFee == 1) {
        setElementValue("devFee", "320.00");
        setElementValue("devDes", "Reliable doorstep delivery within 24 hours. within 6 km of your nearest branch.");
        document.getElementById("DeleveryFees").innerHTML = new Intl.NumberFormat(
                "en-US",
                {
                    minimumFractionDigits: 2
                })
                .format("320");

                loadCartItems();
    } else if (DevFee == 2) {
        setElementValue("devFee", "520.00");
        setElementValue("devDes", "Get your fresh fruits and veggies delivered within 6hours. within 6 km of your nearest branch.");
        document.getElementById("DeleveryFees").innerHTML = new Intl.NumberFormat(
                "en-US",
                {
                    minimumFractionDigits: 2
                })
                .format("520"); // Fixed: was "52-"
                loadCartItems();
    } else if (DevFee == 3) {
        setElementValue("devFee", "0.00");
        setElementValue("devDes", "Order online and collect from your nearest branch at your convenience.");
        document.getElementById("DeleveryFees").innerHTML = new Intl.NumberFormat(
                "en-US",
                {
                    minimumFractionDigits: 2
                })
                .format("0");
        loadCartItems();
    } else {
        setElementValue("devFee", "");
        setElementValue("devDes", "");
        document.getElementById("DeleveryFees").innerHTML = "Select Delivery Method";
        loadCartItems();
    }
}

async function loadCartItems() {
    const response = await fetch("LoadCart");

    if (response.ok) {
        const json = await response.json();
        // Fixed: Changed from 'doucemt' to 'document' and get value from correct element
        const deliveryFeeElement = document.getElementById("devFee");
        const deliveryFee = deliveryFeeElement ? deliveryFeeElement.value : "0";
        
        if (json.status) {
            //console.log(json.cartItems);

            const cart_item_container = document.getElementById("cart_item_container");
            cart_item_container.innerHTML = "";

            let total = 0;
            let totalQty = 0;

            json.cartItems.forEach(cart => {
                let productSubTotal = cart.stock.price * cart.quantity;
                total += productSubTotal;
                totalQty += cart.quantity;

                let tabelData = `<tr id="cart-item-row">
                    <td>
                        <a href="product-detail-left-sidebar.html">
                        <img width="80" alt="Product Image" class="img-responsive" src="product-images//${cart.product.productId}//1.jpg">
                        </a>
                    </td>
                    <td>
                        <a href="product-detail-left-sidebar.html" class="product-name">${cart.product.productName}</a>
                    </td>
                    <td class="text-center">
                        Rs : ${cart.stock.price}
                    </td>
                    <td class="text-center">
                        ${cart.quantity}
                    </td>
                    <td class="text-center">
                        ${productSubTotal}
                    </td>
                </tr>`;

                cart_item_container.innerHTML += tabelData;
            });
            
            document.getElementById("order-total-quantity").innerHTML = totalQty;
            document.getElementById("order-total-amount").innerHTML = new Intl.NumberFormat(
                    "en-US",
                    {
                        minimumFractionDigits: 2
                    })
                    .format(total);
            
            // Fixed: Proper validation and variable declaration
            if (!isNaN(deliveryFee) && deliveryFee !== "" && deliveryFee !== "0") {
                const deliveryFeeAmount = parseFloat(deliveryFee);
                let finalTotal = total + deliveryFeeAmount; // Fixed: declared variable properly
                document.getElementById("order-fintotal-amount").innerHTML = new Intl.NumberFormat(
                    "en-US",
                    {
                        minimumFractionDigits: 2
                    })
                    .format(finalTotal);
                console.log("Final total with delivery:", finalTotal);
            }

            disabDevFee();
            disableDevDesc();

        } else {
            console.warn("Cart status is false");
        }
    } else {
        console.error("Failed to load cart items");
    }
}