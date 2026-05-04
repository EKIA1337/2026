package com.pcstore.service;

import com.pcstore.dto.AddressRequest;
import com.pcstore.entity.Address;
import com.pcstore.entity.User;
import com.pcstore.repository.AddressRepository;
import com.pcstore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public List<Address> getAddresses(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDesc(userId);
    }

    @Transactional
    public Address addAddress(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = Address.builder()
                .user(user)
                .name(request.getName())
                .phone(request.getPhone())
                .province(request.getProvince())
                .city(request.getCity())
                .district(request.getDistrict())
                .street(request.getStreet())
                .detailAddress(request.getDetailAddress())
                .isDefault(request.getIsDefault())
                .build();

        address = addressRepository.save(address);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.clearDefaultExcept(userId, address.getId());
        }
        return address;
    }

    @Transactional
    public Address updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        address.setName(request.getName());
        address.setPhone(request.getPhone());
        address.setProvince(request.getProvince());
        address.setCity(request.getCity());
        address.setDistrict(request.getDistrict());
        address.setStreet(request.getStreet());
        address.setDetailAddress(request.getDetailAddress());
        address.setIsDefault(request.getIsDefault());

        address = addressRepository.save(address);

        if (Boolean.TRUE.equals(request.getIsDefault())) {
            addressRepository.clearDefaultExcept(userId, address.getId());
        }
        return address;
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new RuntimeException("Address not found"));
        addressRepository.delete(address);
    }
}
