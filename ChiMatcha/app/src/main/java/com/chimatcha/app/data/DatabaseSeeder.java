package com.chimatcha.app.data;

import android.content.Context;
import com.chimatcha.app.data.db.AppDatabase;
import com.chimatcha.app.data.entity.Branch;
import com.chimatcha.app.data.entity.Order;
import com.chimatcha.app.data.entity.Product;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;

public class DatabaseSeeder {

    public static void clearPreparingOrders(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);
            db.orderDao().deleteByStatus("Preparing");
        });
    }

    public static void seedIfEmpty(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getInstance(context);

            if (db.productDao().count() == 0) {
                List<Product> products = Arrays.asList(
                    new Product("Signature Matcha Latte",
                        "Our signature blend of ceremonial-grade matcha with steamed oat milk",
                        32000, "signature_matcha_latte", "Signature", 4.9f, 1243),
                    new Product("Strawberry Matcha Latte",
                        "Vibrant layers of fresh strawberry puree with our signature matcha",
                        38000, "strawberry_matcha_latte", "Latte", 4.8f, 876),
                    new Product("Sakura Matcha Latte",
                        "Limited seasonal blend of cherry blossom and premium matcha",
                        39000, "sakura_matcha_latte", "Seasonal", 4.9f, 654),
                    new Product("Ice Pure Matcha",
                        "Pure ceremonial-grade matcha served over ice, unadulterated",
                        28000, "ice_pure_matcha", "Pure Tea", 4.7f, 432),
                    new Product("Matcha Frappe",
                        "Blended matcha frappe with whipped cream topping",
                        36000, "matcha_frappe", "Frappe", 4.6f, 789),
                    new Product("Hojicha Latte",
                        "Roasted green tea latte with a rich, toasty flavor profile",
                        34000, "hojicha_latte", "Latte", 4.7f, 523),
                    new Product("Matcha Cheesecake",
                        "Creamy New York-style cheesecake with premium matcha swirl",
                        55000, "matcha_cheesecake", "Dessert", 4.8f, 312),
                    new Product("Matcha Mochi",
                        "Soft and chewy mochi filled with sweet matcha cream",
                        24000, "matcha_mochi", "Dessert", 4.6f, 198)
                );
                db.productDao().insertAll(products);
            }

            if (db.branchDao().count() == 0) {
                List<Branch> branches = Arrays.asList(
                    new Branch("Chi Matcha Central Park",
                        "Central Park Mall, Jakarta Barat",
                        "0.5 km", "Open until 22:00", "Short Queue", "success",
                        "branch1", -6.1781, 106.7909),
                    new Branch("Chi Matcha Grand Indonesia",
                        "Grand Indonesia, Jakarta Pusat",
                        "2.3 km", "Open until 22:00", "Busy - 15m", "gold",
                        "branch2", -6.1944, 106.8229),
                    new Branch("Chi Matcha Senayan",
                        "Senayan City, Jakarta Selatan",
                        "4.1 km", "Closed - opens 08:00", "Pre-order only", "error",
                        "branch3", -6.2272, 106.7997)
                );
                db.branchDao().insertAll(branches);
            }

            if (db.orderDao().countAll() == 0) {
                long now = System.currentTimeMillis();
                long day = 86400000L;

                List<Order> orders = Arrays.asList(
                    makeOrder("CHI-4089", 1, "Chi Matcha Central Park", "Completed", 4,
                        "ASAP", now - day, now - day + (15*60*1000L),
                        "E-Wallet", 108000, 0, 11880, 119880, now - day,
                        "sakura_matcha_latte,signature_matcha_latte",
                        "Sakura Matcha Latte", "sakura_matcha_latte",
                        "Large - Less Ice - 75% - Oat Milk", 44000, 3,
                        "Picked up successfully",
                        "[" +
                            detail(3, "Sakura Matcha Latte", "sakura_matcha_latte", 1, "Large", "Less Ice", "75%", "Oat Milk", "", 44000) + "," +
                            detail(1, "Signature Matcha Latte", "signature_matcha_latte", 2, "Regular", "Normal Ice", "50%", "Fresh Milk", "", 64000) +
                        "]"),

                    makeOrder("CHI-3821", 2, "Chi Matcha Grand Indonesia", "Completed", 4,
                        "ASAP", now - day, now - day + (15*60*1000L),
                        "E-Wallet", 62000, 6200, 6138, 61938, now - day,
                        "strawberry_matcha_latte,matcha_mochi",
                        "Strawberry Matcha Latte", "strawberry_matcha_latte",
                        "Regular - Less Ice - 75% - Oat Milk", 38000, 2,
                        "Picked up successfully",
                        "[" +
                            detail(2, "Strawberry Matcha Latte", "strawberry_matcha_latte", 1, "Regular", "Less Ice", "75%", "Oat Milk", "", 38000) + "," +
                            detail(8, "Matcha Mochi", "matcha_mochi", 1, "Regular", "Normal Ice", "75%", "Fresh Milk", "", 24000) +
                        "]"),

                    makeOrder("CHI-3756", 2, "Chi Matcha Grand Indonesia", "Completed", 4,
                        "Schedule", now - (2*day), now - (2*day) + (20*60*1000L),
                        "Cash", 44000, 0, 4840, 48840, now - (2*day),
                        "sakura_matcha_latte",
                        "Sakura Matcha Latte", "sakura_matcha_latte",
                        "Large - Normal Ice - 50% - Fresh Milk", 44000, 1,
                        "Picked up successfully",
                        "[" +
                            detail(3, "Sakura Matcha Latte", "sakura_matcha_latte", 1, "Large", "Normal Ice", "50%", "Fresh Milk", "", 44000) +
                        "]"),

                    makeOrder("CHI-3694", 3, "Chi Matcha Senayan", "Cancelled", 0,
                        "ASAP", now - (3*day), now - (3*day) + (15*60*1000L),
                        "Card", 34000, 0, 3740, 37740, now - (3*day),
                        "hojicha_latte",
                        "Hojicha Latte", "hojicha_latte",
                        "Regular - No Ice - 25% - Almond Milk", 34000, 1,
                        "Cancelled before preparation",
                        "[" +
                            detail(6, "Hojicha Latte", "hojicha_latte", 1, "Regular", "No Ice", "25%", "Almond Milk", "", 34000) +
                        "]")
                );
                for (Order o : orders) db.orderDao().insert(o);
            }
        });
    }

    private static Order makeOrder(String number, int branchId, String branchName,
                                   String status, int step, String pickupType,
                                   long createdAt, long pickupTime,
                                   String payment, int subtotal, int discount,
                                   int tax, int total, long timestamp, String itemsJson,
                                   String primaryProductName, String primaryImage,
                                   String customization, int primaryPrice, int itemCount,
                                   String etaText, String itemsDetailJson) {
        Order o = new Order();
        o.orderNumber    = number;
        o.branchId       = branchId;
        o.branchName     = branchName;
        o.status         = status;
        o.currentStep    = step;
        o.pickupType     = pickupType;
        o.createdAt      = timestamp;
        o.pickupTimeMillis = pickupTime;
        o.paymentMethod  = payment;
        o.subtotalIdr    = subtotal;
        o.discountIdr    = discount;
        o.taxIdr         = tax;
        o.totalIdr       = total;
        o.itemsJson      = itemsJson;
        o.primaryProductName = primaryProductName;
        o.primaryProductImageResName = primaryImage;
        o.primaryItemCustomization = customization;
        o.primaryItemPriceIdr = primaryPrice;
        o.itemCount = itemCount;
        o.etaText = etaText;
        o.itemsDetailJson = itemsDetailJson;
        return o;
    }

    private static String detail(int productId, String name, String image, int qty,
                                 String size, String ice, String sugar, String milk,
                                 String addons, int priceTotal) {
        return "{\"productId\":" + productId
            + ",\"productName\":\"" + name + "\""
            + ",\"productImageResName\":\"" + image + "\""
            + ",\"qty\":" + qty
            + ",\"size\":\"" + size + "\""
            + ",\"iceLevel\":\"" + ice + "\""
            + ",\"sugarLevel\":\"" + sugar + "\""
            + ",\"milkOption\":\"" + milk + "\""
            + ",\"addonsCsv\":\"" + addons + "\""
            + ",\"specialRequest\":\"\""
            + ",\"priceTotalIdr\":" + priceTotal
            + "}";
    }
}
