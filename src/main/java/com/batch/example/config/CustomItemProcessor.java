package com.batch.example.config;

import com.batch.example.model.Product;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class CustomItemProcessor implements ItemProcessor<Product, Product> {

    @Override
    public @Nullable Product process(Product item) throws Exception {
        // write your transform login here...
        // Calculate the discounted price
        int discountPercentage = Integer.parseInt(item.getDiscount().trim());
        double originalPrice = Double.parseDouble(item.getPrice().trim());
        double discount = ((double) discountPercentage / 100)*originalPrice;
        double finalPrice = originalPrice - discount;
        double finalFinalPrice = Math.round(finalPrice * 100.0) / 100.0;
        item.setDiscounted_price(String.valueOf(finalFinalPrice));


        String saleFlag = item.getSale(); // "true" / "false" from CSV
        if (saleFlag != null && saleFlag.trim().equalsIgnoreCase("true")) {
            double saleBase = originalPrice * 1.30; // 30% higher original price
            double saleDiscount = ((double) discountPercentage / 100) * saleBase;
            double saleFinal = saleBase - saleDiscount;

            // extra 30% off
            double extraDiscount = saleFinal * 0.30;
            double finalSalePrice = saleFinal - extraDiscount;

            // round to 2 decimals
            double saleRounded = Math.round(finalSalePrice * 100.0) / 100.0;
            item.setSale_price(saleRounded);
        } else {
            item.setSale_price(0.0);
        }


        return item;

    }
}
