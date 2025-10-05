package com.renartglobal.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.renartglobal.model.dto.Product;
import com.renartglobal.model.response.ResponseProducts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class APIService {

    ObjectMapper mapper = new ObjectMapper();
    private final GoldPriceService goldPriceService;

    public ResponseProducts getProducts() throws IOException {
        // fetch products from json file (classpath)
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("products.json")) {
            if (is == null) throw new IOException("products.json not found on classpath");
            List<Product> productList = mapper.readValue(is, new TypeReference<List<Product>>() {});

            var usdPerGram = goldPriceService.getUsdPerGram().doubleValue();
            for (Product product : productList) {
                double price = (product.getPopularityScore() + 1) * product.getWeight() * usdPerGram;
                product.setPrice(roundToTwo(price));
            }
            return ResponseProducts.builder()
                    .products(productList)
                    .build();
        }
    }

    private double roundToTwo(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
