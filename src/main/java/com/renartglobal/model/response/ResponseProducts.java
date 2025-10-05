package com.renartglobal.model.response;

import com.renartglobal.model.dto.Product;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Builder
@Getter
public class ResponseProducts {
    private List<Product> products;
}
