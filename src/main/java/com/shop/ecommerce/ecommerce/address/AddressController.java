package com.shop.ecommerce.ecommerce.address;

import com.shop.ecommerce.ecommerce.address.dto.AddressRequest;
import com.shop.ecommerce.ecommerce.address.dto.AddressResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/addresses")
@PreAuthorize("hasRole('CUSTOMER')")
public class AddressController {

    private final AddressService service;

    public AddressController(AddressService service) {
        this.service = service;
    }

    @GetMapping
    public List<AddressResponse> list(@AuthenticationPrincipal Long userId) {
        return service.list(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse create(@AuthenticationPrincipal Long userId,
                                  @Valid @RequestBody AddressRequest req) {
        return service.create(userId, req);
    }

    @PutMapping("/{id}")
    public AddressResponse update(@AuthenticationPrincipal Long userId, @PathVariable Long id,
                                  @Valid @RequestBody AddressRequest req) {
        return service.update(userId, id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        service.delete(userId, id);
    }

    @PatchMapping("/{id}/default")
    public AddressResponse makeDefault(@AuthenticationPrincipal Long userId, @PathVariable Long id) {
        return service.setDefault(userId, id);
    }
}