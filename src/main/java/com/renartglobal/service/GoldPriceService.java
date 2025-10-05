package com.renartglobal.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class GoldPriceService {

    @Value("${gold.api.url:https://api.metals.live/v1/spot}")
    private String goldApiUrl;

    @Value("${gold.api.usd_key_path:gold}")
    private String usdKeyPath;

    @Value("${gold.fallback.usd_per_gram:75.0}")
    private BigDecimal fallbackUsdPerGram;

    @Value("${gold.provider:metalslive}")
    private String provider; // metalslive | goldapi

    @Value("${gold.goldapi.url:https://www.goldapi.io/api/XAU/USD}")
    private String goldApiIoUrl;

    @Value("${gold.goldapi.api_key:}")
    private String goldApiIoKey;

    private final RestClient restClient = RestClient.create();

    public BigDecimal getUsdPerGram() {
        // Provider selection with graceful fallback
        if ("goldapi".equalsIgnoreCase(provider)) {
            BigDecimal fromGoldApi = fetchFromGoldApiIo();
            if (fromGoldApi != null) return fromGoldApi;
        }

        BigDecimal fromMetalsLive = fetchFromMetalsLive();
        if (fromMetalsLive != null) return fromMetalsLive;

        return fallbackUsdPerGram;
    }

    private BigDecimal fetchFromGoldApiIo() {
        try {
            ResponseEntity<Map> response = restClient.get()
                    .uri(goldApiIoUrl)
                    .header("x-access-token", goldApiIoKey == null ? "" : goldApiIoKey)
                    .retrieve()
                    .toEntity(Map.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) return null;
            Map body = response.getBody();

            Object gram = body.get("price_gram_24k");
            if (gram instanceof Number n) return scale2(BigDecimal.valueOf(n.doubleValue()));
            if (gram instanceof String s && !s.isEmpty()) return scale2(new BigDecimal(s));

            Object ounce = body.get("price"); // typically per troy ounce
            if (ounce instanceof Number n2) return scale2(BigDecimal.valueOf(n2.doubleValue()).divide(TROY_OUNCE_IN_GRAMS, 6, RoundingMode.HALF_UP));
            if (ounce instanceof String s2 && !s2.isEmpty()) return scale2(new BigDecimal(s2).divide(TROY_OUNCE_IN_GRAMS, 6, RoundingMode.HALF_UP));
        } catch (Exception ignored) { }
        return null;
    }

    private BigDecimal fetchFromMetalsLive() {
        try {
            ResponseEntity<Object> response = restClient.get()
                    .uri(goldApiUrl)
                    .retrieve()
                    .toEntity(Object.class);

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) return null;
            Object body = response.getBody();

            // metals.live can respond as list of [ ["gold", price], ... ]
            if (body instanceof Iterable<?> iterable) {
                for (Object item : iterable) {
                    if (item instanceof Iterable<?> pair) {
                        Object[] arr = toArray(pair);
                        if (arr.length >= 2 && "gold".equalsIgnoreCase(String.valueOf(arr[0])) && arr[1] instanceof Number num) {
                            // price is per troy ounce; convert to gram
                            return scale2(BigDecimal.valueOf(((Number) arr[1]).doubleValue()).divide(TROY_OUNCE_IN_GRAMS, 6, RoundingMode.HALF_UP));
                        }
                    }
                    if (item instanceof Map<?, ?> itemMap) {
                        Object gold = itemMap.get("gold");
                        if (gold instanceof Number number) return scale2(BigDecimal.valueOf(number.doubleValue()));
                    }
                }
            }

            if (body instanceof Map<?, ?> map) {
                Object goldValue = map.get(usdKeyPath);
                if (goldValue instanceof Number number) return scale2(BigDecimal.valueOf(number.doubleValue()));
                if (goldValue instanceof String s && !s.isEmpty()) return scale2(new BigDecimal(s));
            }
        } catch (Exception ignored) { }
        return null;
    }

    private static final BigDecimal TROY_OUNCE_IN_GRAMS = new BigDecimal("31.1034768");

    private BigDecimal scale2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private Object[] toArray(Iterable<?> iterable) {
        return iterable == null ? new Object[0] : java.util.stream.StreamSupport.stream(iterable.spliterator(), false).toArray();
    }
}






