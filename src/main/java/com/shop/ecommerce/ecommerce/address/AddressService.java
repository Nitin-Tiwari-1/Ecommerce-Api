package com.shop.ecommerce.ecommerce.address;

import com.shop.ecommerce.ecommerce.address.dto.AddressRequest;
import com.shop.ecommerce.ecommerce.address.dto.AddressResponse;
import com.shop.ecommerce.ecommerce.common.exception.ResourceNotFoundException;
import com.shop.ecommerce.ecommerce.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addresses;
    private final UserRepository users;

    public AddressService(AddressRepository addresses, UserRepository users) {
        this.addresses = addresses;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long userId) {
        return addresses.findByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
                .stream().map(AddressResponse::from).toList();
    }

    @Transactional
    public AddressResponse create(Long userId, AddressRequest req) {
        // the first address a user adds is always the default
        boolean makeDefault = req.makeDefault() || addresses.countByUserId(userId) == 0;
        if (makeDefault) {
            addresses.clearDefault(userId);
        }
        Address a = new Address();
        a.setUser(users.getReferenceById(userId));
        apply(a, req);
        a.setDefaultAddress(makeDefault);
        return AddressResponse.from(addresses.save(a));
    }

    @Transactional
    public AddressResponse update(Long userId, Long addressId, AddressRequest req) {
        requireOwned(userId, addressId);
        if (req.makeDefault()) {
            addresses.clearDefault(userId);          // must run BEFORE loading the entity (see note)
        }
        Address a = findOwned(userId, addressId);
        apply(a, req);
        if (req.makeDefault()) {
            a.setDefaultAddress(true);
        }
        return AddressResponse.from(a);
    }

    @Transactional
    public AddressResponse setDefault(Long userId, Long addressId) {
        requireOwned(userId, addressId);
        addresses.clearDefault(userId);
        Address a = findOwned(userId, addressId);
        a.setDefaultAddress(true);
        return AddressResponse.from(a);
    }

    @Transactional
    public void delete(Long userId, Long addressId) {
        Address a = findOwned(userId, addressId);
        boolean wasDefault = a.isDefaultAddress();
        addresses.delete(a);
        addresses.flush();
        if (wasDefault) {
            // promote the newest remaining address so the user still has a default
            addresses.findFirstByUserIdOrderByCreatedAtDesc(userId)
                    .ifPresent(next -> next.setDefaultAddress(true));
        }
    }

    // ---- helpers ----

    private Address findOwned(Long userId, Long addressId) {
        return addresses.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
    }

    private void requireOwned(Long userId, Long addressId) {
        if (!addresses.existsByIdAndUserId(addressId, userId)) {
            throw new ResourceNotFoundException("Address not found");
        }
    }

    private void apply(Address a, AddressRequest r) {
        a.setFullName(r.fullName().trim());
        a.setPhone(r.phone().trim());
        a.setLine1(r.line1().trim());
        a.setLine2(r.line2() == null || r.line2().isBlank() ? null : r.line2().trim());
        a.setCity(r.city().trim());
        a.setState(r.state().trim());
        a.setPostalCode(r.postalCode().trim());
    }
}