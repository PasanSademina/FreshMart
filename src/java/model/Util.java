package model;

import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.Product;
import hibernate.Stock;

public class Util {

    public static String genarateCode() {
        int r = (int) (Math.random() * 1000000);
        return String.format("%06d", r);
    }

    public static boolean isEmailValid(String email) {
        return email.matches("^[a-zA-Z0-9_!#$%&’*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$");
    }

    public static boolean isPasswordValid(String password) {
    return password.length() >= 6;  // Just check minimum length
}
    public static boolean isSriLankanMobileValid(String mobile) {
        System.out.println(mobile);
        return mobile.matches("^(?:\\+94|94|0)?7[01245678]\\d{7}$");

    }

    public static boolean isCodeValid(String code) {

        return code.matches("^\\d{4,5}$");

    }

    public static boolean isInteger(String value) {
        return value.matches("^\\d+$");
    }

    public static JsonObject createCartItemJson(Cart cart) {
        JsonObject cartItem = new JsonObject();
        try {
            // Basic cart info
            cartItem.addProperty("cartId", cart.getCartid());
            cartItem.addProperty("quantity", cart.getQuantity());
            if (cart.getAdded_at() != null) {
                cartItem.addProperty("addedAt", cart.getAdded_at().toString());
            }

            // Product info
            JsonObject productInfo = new JsonObject();
            Product product = cart.getProduct();
            if (product != null) {
                productInfo.addProperty("productId", product.getProduct_id());
                productInfo.addProperty("productName", product.getProduct_name());
                productInfo.addProperty("description", product.getDescription());

                // Brand info
                try {
                    if (product.getBrand() != null) {
                        JsonObject brandInfo = new JsonObject();
                        brandInfo.addProperty("brandId", product.getBrand().getBrand_id());
                        brandInfo.addProperty("brandName", product.getBrand().getBrand_name());
                        productInfo.add("brand", brandInfo);
                    }
                } catch (Exception e) {
                    productInfo.addProperty("brandName", "Unknown");
                }

                // Category info
                try {
                    if (product.getCategories() != null) {
                        JsonObject categoryInfo = new JsonObject();
                        categoryInfo.addProperty("categoryId", product.getCategories().getCategory_id());
                        categoryInfo.addProperty("categoryName", product.getCategories().getCategory_name());
                        productInfo.add("category", categoryInfo);
                    }
                } catch (Exception e) {
                    productInfo.addProperty("categoryName", "Unknown");
                }

                // Type info
                try {
                    if (product.getType() != null) {
                        JsonObject typeInfo = new JsonObject();
                        typeInfo.addProperty("typeId", product.getType().getId());
                        typeInfo.addProperty("typeName", product.getType().getName());
                        productInfo.add("type", typeInfo);
                    }
                } catch (Exception e) {
                    productInfo.addProperty("typeName", "Unknown");
                }
            }
            cartItem.add("product", productInfo);

            // Stock info
            JsonObject stockInfo = new JsonObject();
            Stock stock = cart.getStock();
            if (stock != null) {
                stockInfo.addProperty("stockId", stock.getStockId());
                stockInfo.addProperty("availableQty", stock.getQty());
                stockInfo.addProperty("price", stock.getPrice());

                if (stock.getMfd() != null) {
                    stockInfo.addProperty("mfd", stock.getMfd().toString());
                }
                if (stock.getExp() != null) {
                    stockInfo.addProperty("exp", stock.getExp().toString());
                }

                // Unit info
                try {
                    if (stock.getUnits() != null) {
                        JsonObject unitInfo = new JsonObject();
                        unitInfo.addProperty("unitId", stock.getUnits().getId());
                        unitInfo.addProperty("unitName", stock.getUnits().getName());
                        stockInfo.add("unit", unitInfo);
                    }
                } catch (Exception e) {
                    stockInfo.addProperty("unitName", "Unknown");
                }
            }
            cartItem.add("stock", stockInfo);

        } catch (Exception e) {
            System.err.println("Error creating cart item JSON: " + e.getMessage());
            e.printStackTrace();
        }

        return cartItem;
    }

}
