package com.renartglobal.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.http.ResponseEntity;
import com.renartglobal.model.response.ResponseProducts;
import com.renartglobal.service.APIService;

import java.io.IOException;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"https://renart-gold.vercel.app"})
public class APIController {

    private final APIService apiService;

    public APIController(APIService apiService) {
        this.apiService = apiService;
    }

    @GetMapping("/products")
    public ResponseEntity<ResponseProducts> getProducts() throws IOException {
        return ResponseEntity.ok(apiService.getProducts());
    }
}
