async function checkout() {
    try {
        // Show loading alert
        Swal.fire({
            title: 'Processing...',
            text: 'Please wait while we process your order',
            allowOutsideClick: false,
            didOpen: () => {
                Swal.showLoading()
            }
        });

        let first_name = document.getElementById("firstName").value;
        let Last_name = document.getElementById("lastName").value;
        let email = document.getElementById("email").value;
        let mobile = document.getElementById("mobile").value;
        let address = document.getElementById("address").value;
        let state = document.getElementById("state").value;
        let zipCode = document.getElementById("zipcode").value;
        let city = document.getElementById("city").value;
        let Delivery = document.getElementById("devtype").value;

        // Get subtotal and total from display elements
        let subtotalElement = document.getElementById("order-total-amount");
        let subtotalText = subtotalElement ? (subtotalElement.textContent || subtotalElement.innerHTML) : "0";
        let subtotal = parseFloat(subtotalText.replace(/[^0-9.-]+/g, "")) || 0;

        let totalElement = document.getElementById("order-fintotal-amount");
        let totalText = totalElement ? (totalElement.textContent || totalElement.innerHTML) : "0";
        let total = parseFloat(totalText.replace(/[^0-9.-]+/g, "")) || 0;

        // Validation with SweetAlert
        if (!first_name || !Last_name || !email || !mobile || !address || !city || !Delivery) {
            Swal.fire({
                icon: 'error',
                title: 'Validation Error',
                text: 'Please fill in all required fields',
                confirmButtonColor: '#3085d6'
            });
            return;
        }

        if (!email.includes("@")) {
            Swal.fire({
                icon: 'error',
                title: 'Invalid Email',
                text: 'Please enter a valid email address',
                confirmButtonColor: '#3085d6'
            });
            return;
        }

        if (mobile.length < 10) {
            Swal.fire({
                icon: 'error',
                title: 'Invalid Mobile Number',
                text: 'Please enter a valid mobile number',
                confirmButtonColor: '#3085d6'
            });
            return;
        }

        if (Delivery == "" || Delivery == "0") {
            Swal.fire({
                icon: 'error',
                title: 'Delivery Method Required',
                text: 'Please select a delivery method',
                confirmButtonColor: '#3085d6'
            });
            return;
        }

        let Data = {
            firstname: first_name,
            lastname: Last_name,
            email: email,
            mobile: mobile,
            address: address,
            state: state,
            zipCode: zipCode,
            city: city,
            delivery: Delivery,
            subtotal: subtotal,
            total: total
        };

        console.log("Sending data:", Data);
        let dataJSON = JSON.stringify(Data);

        const response = await fetch("Checkout", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: dataJSON
        });

        if (response.ok) {
            const result = await response.json();
            console.log("Checkout response:", result);

            if (result.status) {
                console.log("Order prepared successfully!");

                // Close loading alert
                Swal.close();

                // Show success message
                await Swal.fire({
                    icon: 'success',
                    title: 'Order Prepared!',
                    text: 'Your order is ready. Proceeding to payment...',
                    timer: 2000,
                    showConfirmButton: false
                });

                // Check if PayHere data is available
                if (result.payhereJson) {
                    console.log("PayHere data received:", result.payhereJson);

                    // Check if PayHere is loaded before starting payment
                    if (typeof payhere !== 'undefined') {
                        console.log("Starting PayHere payment...");
                        payhere.startPayment(result.payhereJson);
                    } else {
                        console.error("PayHere is not loaded");
                        Swal.fire({
                            icon: 'warning',
                            title: 'Payment System Loading',
                            text: 'Payment system is loading. Please wait and try again.',
                            confirmButtonColor: '#3085d6'
                        });

                        // Try to wait for PayHere to load
                        setTimeout(() => {
                            if (typeof payhere !== 'undefined') {
                                payhere.startPayment(result.payhereJson);
                            } else {
                                Swal.fire({
                                    icon: 'error',
                                    title: 'Payment System Error',
                                    text: 'Payment system unavailable. Please contact support.',
                                    confirmButtonColor: '#3085d6'
                                });
                            }
                        }, 2000);
                    }
                } else {
                    console.warn("No PayHere data in response");
                    Swal.fire({
                        icon: 'warning',
                        title: 'Payment Setup Failed',
                        text: 'Order prepared but payment setup failed. Please contact support.',
                        confirmButtonColor: '#3085d6'
                    });
                }
            } else {
                Swal.fire({
                    icon: 'error',
                    title: 'Checkout Failed',
                    text: result.message || "Unknown error occurred",
                    confirmButtonColor: '#3085d6'
                });
            }
        } else {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

    } catch (error) {
        console.error("Checkout error:", error);
        Swal.fire({
            icon: 'error',
            title: 'Checkout Error',
            text: 'An error occurred during checkout. Please try again.',
            confirmButtonColor: '#3085d6'
        });
    }
}

function initializePayHere() {
    if (typeof payhere !== 'undefined') {
        payhere.onCompleted = function (orderId) {
            console.log("Payment completed. OrderID:" + orderId);

            Swal.fire({
                icon: 'success',
                title: 'Payment Successful!',
                text: `Payment completed successfully! Order ID: ${orderId}`,
                confirmButtonColor: '#3085d6',
                confirmButtonText: 'Continue Shopping'
            }).then((result) => {
                updateCartCount();
                window.location.href = "index.html"; // or wherever you want to redirect
            });
        };

        payhere.onDismissed = function () {
            console.log("Payment dismissed");

            Swal.fire({
                icon: 'warning',
                title: 'Payment Cancelled',
                text: 'Payment was cancelled. Your items are still in your cart.',
                showCancelButton: true,
                confirmButtonColor: '#3085d6',
                cancelButtonColor: '#d33',
                confirmButtonText: 'Try Again',
                cancelButtonText: 'Continue Shopping'
            }).then((result) => {
                if (result.isConfirmed) {
                    location.reload();
                } else {

                    window.location.href = "index.html";
                }
            });
        };
        
        

        payhere.onError = function (error) {
            console.log("Payment error:" + error);

            Swal.fire({
                icon: 'error',
                title: 'Payment Failed',
                text: `Payment failed: ${error}`,
                showCancelButton: true,
                confirmButtonColor: '#3085d6',
                cancelButtonColor: '#d33',
                confirmButtonText: 'Try Again',
                cancelButtonText: 'Contact Support'
            }).then((result) => {
                if (result.isConfirmed) {
                    // Reload page for retry
                    location.reload();
                } else {
                    // Redirect to support or contact page
                    window.location.href = "contact.html";
                }
            });
        };

        console.log("PayHere event handlers initialized");
    } else {
        console.error("PayHere not available for initialization");
    }
}

// Function to refresh cart count after successful order
function updateCartCount() {
    // Update cart badge/counter to 0 after successful checkout
    const cartBadge = document.querySelector('.cart-badge');
    const cartCount = document.querySelector('.cart-count');

    if (cartBadge) {
        cartBadge.textContent = '0';
    }
    if (cartCount) {
        cartCount.textContent = '0';
    }
}

// Initialize PayHere when document is ready
document.addEventListener('DOMContentLoaded', function () {
    initializePayHere();
});