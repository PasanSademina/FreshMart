async function loadData() {
    const searchParams = new URLSearchParams(window.location.search);

    if (searchParams.has("id")) {
        const productId = searchParams.get("id");
        const response = await fetch("LoadSingleProduct?id=" + productId);

        if (response.ok) {
            const json = await response.json();
            if (json.status) {
                console.log(json);
                if (json.status && json.data && json.data.length > 0) {
                    const product = json.data[0];

                    document.getElementById("name").innerHTML = product.productName;
                    document.getElementById("product-title1").innerHTML = product.productName;
                    document.getElementById("name1").innerHTML = product.productName;
                    document.getElementById("product-price").innerHTML = new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(product.price);
                    document.getElementById("brand-name").innerHTML = product.brandName;
                    document.getElementById("product-cat").innerHTML = product.categoryName;
                    document.getElementById("cat").innerHTML = product.categoryName;
                    document.getElementById("product-stock").innerHTML = product.stockQty;
                    document.getElementById("product-unit").innerHTML = product.unitName;
                    document.getElementById("mfd").innerHTML = product.mfd;
                    document.getElementById("exp").innerHTML = product.exp;
                    document.getElementById("product-description").innerHTML = product.description;
                    document.getElementById("image1").src = "product-images/" + productId + "/1.jpg";
                    document.getElementById("image2").src = "product-images/" + productId + "/2.jpg";
                    document.getElementById("image3").src = "product-images/" + productId + "/3.jpg";
                    document.getElementById("image4").src = "product-images/" + productId + "/4.jpg";
                    document.getElementById("image5").src = "product-images/" + productId + "/5.jpg";
                    const addToCartMain = document.getElementById("add-to-cart-main");
                    addToCartMain.addEventListener(
                            "click", (e) => {
                        addToCart(productId, document.getElementById("add-to-cart-qty").value);
                        e.preventDefault();
                    });
                } else {
                    console.error("Invalid JSON structure or no data available");
                }

                if (json.similarProducts && json.similarProducts.length > 0) {
                    const container = document.getElementById("similar-products-container");
                    // container.innerHTML = ""; 

                    let similar_product_main = document.getElementById("srp-card-container");
                    let productHtml = document.getElementById("srp-product-card");
                    similar_product_main.innerHTML = "";

                    json.similarProducts.forEach(item => {
                        let productCloneHtml = productHtml.cloneNode(true);
                        productCloneHtml.style.display = "block";

                        // Replace content in cloned template
                        productCloneHtml.querySelector("#similar-product-image").src = "product-images/" + item.productId + "/1.jpg";
                        //productCloneHtml.querySelector("#similar-product-image").alt = item.productName;

                        productCloneHtml.querySelector("#similar-product-title").innerHTML = item.productName;
                        productCloneHtml.querySelector("#similar-product-price").innerHTML = "Rs. " +
                                new Intl.NumberFormat("en-US", {minimumFractionDigits: 2}).format(item.price);

                        productCloneHtml.querySelector("#similar-product-view").href = "product-detail-full-width-2.html?id=" + item.productId;

                        productCloneHtml.querySelector("#similar-product-add-to-cart").addEventListener("click", (e) => {
                            addToCart(item.productId, 1);
                            e.preventDefault();
                        });

                        similar_product_main.appendChild(productCloneHtml);
                    });

                }
                ;

            } else {
                window.location = "index.html";
            }
        } else {
            window.location = "index.html";
        }
    } else {
        window.location = "page-404.html";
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