package com.shop.ecommerce.ecommerce.address;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    // default address first, then newest
    List<Address> findByUserIdOrderByDefaultAddressDescCreatedAtDesc(Long userId);

    // ownership check is part of the query: other users' ids simply return nothing
    Optional<Address> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    Optional<Address> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Address a set a.defaultAddress = false "
            + "where a.user.id = :userId and a.defaultAddress = true")
    int clearDefault(@Param("userId") Long userId);
}