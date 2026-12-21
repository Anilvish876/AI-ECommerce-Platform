package com.anil.ecommerce.userservice.service;

import com.anil.ecommerce.userservice.dto.UserAddressRequest;
import com.anil.ecommerce.userservice.dto.UserAddressResponse;
import com.anil.ecommerce.userservice.entity.UserAddress;
import com.anil.ecommerce.userservice.exception.UserAddressNotFoundException;
import com.anil.ecommerce.userservice.exception.UserProfileNotFoundException;
import com.anil.ecommerce.userservice.repository.UserAddressRepository;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

@Service
public class UserAddressService {

    private final UserAddressRepository userAddressRepository;

    public UserAddressService(
            UserAddressRepository userAddressRepository) {
        this.userAddressRepository = userAddressRepository;
    }

    // Create a new address
    @Transactional
    public UserAddressResponse createAddress(
            UUID userId,
            UserAddressRequest request) {

        UserAddress address = new UserAddress();
        mapRequestToEntity(request, address);
        address.setUserId(userId);

        boolean hasDefaultAddress =
                userAddressRepository.existsByUserIdAndDefaultAddressTrue(userId);

        boolean shouldBeDefault =
                request.defaultAddress() || !hasDefaultAddress;

        // Clear the previous default if this address will become default
        if (shouldBeDefault && hasDefaultAddress) {
            userAddressRepository
                    .findByUserIdAndDefaultAddressTrue(userId)
                    .ifPresent(existingDefaultAddress -> {
                        existingDefaultAddress.setDefaultAddress(false);
                        userAddressRepository.save(existingDefaultAddress);
                    });
        }

        address.setDefaultAddress(shouldBeDefault);

        UserAddress savedAddress = userAddressRepository.save(address);

        return mapToResponse(savedAddress);
    }
    // Retrieve all addresses belonging to a user
    @Transactional(readOnly = true)
    public Page<UserAddressResponse> getAllAddresses(
            UUID userId,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        // Allow sorting only by supported entity fields
        List<String> allowedSortFields =
                List.of("createdAt", "updatedAt", "city", "fullName");

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortBy);
        }

        Sort.Direction direction =
                Sort.Direction.fromString(sortDir);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        return userAddressRepository.findAllByUserId(userId, pageable)
                .map(this::mapToResponse);
    }
    // Update an existing address
    @Transactional
    public UserAddressResponse updateAddress(
            UUID userId,
            UUID addressId,
            UserAddressRequest request) {

        UserAddress address = userAddressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new UserProfileNotFoundException(
                        "Address not found"
                ));

        mapRequestToEntity(request, address);

        // Preserve the existing default-address status.
        // Default-address changes will be handled separately.

        UserAddress updatedAddress =
                userAddressRepository.save(address);

        return mapToResponse(updatedAddress);
    }

    // Delete an existing address
    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {

        UserAddress address = userAddressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new UserAddressNotFoundException(
                        "Address not found"
                ));

        boolean wasDefaultAddress = address.isDefaultAddress();

        userAddressRepository.delete(address);

        // If the deleted address was default, select another address
        if (wasDefaultAddress) {

            List<UserAddress> remainingAddresses =
                    userAddressRepository.findAllByUserIdOrderByCreatedAtAsc(userId);

            if (!remainingAddresses.isEmpty()) {

                UserAddress newDefaultAddress = remainingAddresses.get(0);

                newDefaultAddress.setDefaultAddress(true);

                userAddressRepository.save(newDefaultAddress);
            }
        }
    }

    // Set an address as the default address
    @Transactional
    public UserAddressResponse setDefaultAddress(
            UUID userId,
            UUID addressId) {

        UserAddress newDefaultAddress = userAddressRepository
                .findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new UserAddressNotFoundException(
                        "Address not found"
                ));

        // Find the existing default address
        userAddressRepository
                .findByUserIdAndDefaultAddressTrue(userId)
                .ifPresent(existingDefaultAddress -> {
                    existingDefaultAddress.setDefaultAddress(false);
                    userAddressRepository.save(existingDefaultAddress);
                });

        // Set the requested address as default
        newDefaultAddress.setDefaultAddress(true);

        UserAddress savedAddress =
                userAddressRepository.save(newDefaultAddress);

        return mapToResponse(savedAddress);
    }


    // Map request DTO to entity
    private void mapRequestToEntity(
            UserAddressRequest request,
            UserAddress address) {

        address.setFullName(request.fullName());
        address.setPhoneNumber(request.phoneNumber());
        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setCity(request.city());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());
        address.setAddressType(request.addressType());
    }

    // Map entity to response DTO
    private UserAddressResponse mapToResponse(UserAddress address) {

        return new UserAddressResponse(
                address.getId(),
                address.getUserId(),
                address.getFullName(),
                address.getPhoneNumber(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}