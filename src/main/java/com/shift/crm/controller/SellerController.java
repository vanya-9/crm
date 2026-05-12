package com.shift.crm.controller;

import com.shift.crm.dto.SellerRequest;
import com.shift.crm.dto.SellerResponse;
import com.shift.crm.service.SellerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sellers")
public class SellerController {
    private final SellerService sellerService;

    public SellerController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    @GetMapping
    public List<SellerResponse> getAll() { return sellerService.getAllSellers(); }

    @GetMapping("/{id}")
    public SellerResponse getById(@PathVariable Long id) { return sellerService.getSellerById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SellerResponse create(@Valid @RequestBody SellerRequest req) { return sellerService.createSeller(req); }

    @PutMapping("/{id}")
    public SellerResponse update(@PathVariable Long id, @Valid @RequestBody SellerRequest req) { return sellerService.updateSeller(id, req); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { sellerService.deleteSeller(id); }
}