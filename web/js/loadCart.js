
async function loadCartItems() {
    const popup = new Notification();
    const response = await fetch("LoadCart");

    if (response.ok) {
        const json = await response.json();
        if (json.status) {
            console.log(json.cartItems);

            const cart_item_container = document.getElementById("cart_item_container");
            cart_item_container.innerHTML = "";

            let total = 0;
            let totalQty = 0;

            json.cartItems.forEach(cart => {
                let productSubTotal = cart.stock.price * cart.quantity;

                total += productSubTotal;
                totalQty += cart.quantity;

                console.log(total);
                console.log(totalQty);

                let tabelData = `<tr id="cart-item-row">
										<td class="product-remove">
											<a title="Remove this item" class="remove" href="#" onclick="removeItem(${cart.product.productId})">
												<i class="fa fa-times"></i>
											</a>
										</td>
										<td>
											<a href="product-detail-left-sidebar.html">
												<img width="80" alt="Product Image" class="img-responsive" src="product-images//${cart.product.productId }//1.jpg">
											</a>
										</td>
										<td>
											<a href="product-detail-left-sidebar.html" class="product-name">${cart.product.productName }</a>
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

        } else {
        }
    } else {
    }
}

async function removeItem(productId) {
    console.log(productId + " ");
    // Show confirmation dialog before removing
    const result = await Swal.fire({
        title: 'Remove Item?',
        text: "Are you sure you want to remove this item from your cart?",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Yes, remove it!',
        cancelButtonText: 'Cancel'
    });

    if (!result.isConfirmed) {
        return; // User cancelled, exit function
    }

    try {
        // Show loading alert
        Swal.fire({
            title: 'Removing Item...',
            text: 'Please wait while we remove the item from your cart',
            icon: 'info',
            allowOutsideClick: false,
            showConfirmButton: false,
            willOpen: () => {
                Swal.showLoading();
            }
        });

        // Create FormData to send the productId
        const formData = new FormData();
        formData.append("productId", productId);

        const response = await fetch("RemoveCart", {
            method: "POST",
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({productId: productId})
        });

        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                // Item successfully removed
                console.log("Item removed successfully");

                // Reload the cart items to reflect the changes
                await loadCartItems();

                // Show success alert
                Swal.fire({
                    title: 'Removed!',
                    text: 'Item has been removed from your cart.',
                    icon: 'success',
                    timer: 2000,
                    showConfirmButton: false
                });

            } else {
                console.error("Failed to remove item:", json.message || "Unknown error");
                // Show error alert
                Swal.fire({
                    title: 'Error!',
                    text: json.message || 'Failed to remove item from cart',
                    icon: 'error',
                    confirmButtonText: 'OK'
                });
            }
        } else {
            console.error("HTTP Error:", response.status, response.statusText);
            // Show network error alert
            Swal.fire({
                title: 'Network Error!',
                text: 'Unable to connect to server. Please try again.',
                icon: 'error',
                confirmButtonText: 'OK'
            });
        }

    } catch (error) {
        console.error("Error removing item:", error);
        // Show error alert
        Swal.fire({
            title: 'Oops!',
            text: 'An unexpected error occurred. Please try again.',
            icon: 'error',
            confirmButtonText: 'OK'
        });
    }
}