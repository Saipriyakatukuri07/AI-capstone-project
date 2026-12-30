package com.bookworm.store.service;

import com.bookworm.store.dto.AddressDto;
import com.bookworm.store.dto.AddressRequest;
import com.bookworm.store.entity.Address;
import com.bookworm.store.exception.ConflictException;
import com.bookworm.store.exception.NotFoundException;
import com.bookworm.store.mapper.UserMapper;
import com.bookworm.store.repository.AddressRepository;
import com.bookworm.store.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AddressService {

    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final UserMapper userMapper;

    public AddressService(AddressRepository addressRepository, OrderRepository orderRepository,
            UserMapper userMapper) {
        this.addressRepository = addressRepository;
        this.orderRepository = orderRepository;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public List<AddressDto> list(Long userId) {
        return addressRepository.findByUserIdOrderById(userId).stream().map(userMapper::toAddress).toList();
    }

    public AddressDto create(Long userId, AddressRequest request) {
        Address address = new Address();
        address.setUserId(userId);
        return save(address, request);
    }

    public AddressDto update(Long userId, Long id, AddressRequest request) {
        Address address = find(userId, id);
        if (orderRepository.existsByAddressId(id)) {
            throw new ConflictException("Address is used by an order and cannot be changed");
        }
        return save(address, request);
    }

    public void delete(Long userId, Long id) {
        Address address = find(userId, id);
        if (orderRepository.existsByAddressId(id)) {
            throw new ConflictException("Address is used by an order and cannot be deleted");
        }
        addressRepository.delete(address);
    }

    private AddressDto save(Address address, AddressRequest r) {
        address.setFirstName(r.firstName());
        address.setLastName(r.lastName());
        address.setEmail(r.email());
        address.setAddressLine(r.addressLine());
        address.setCity(r.city());
        address.setState(r.state());
        address.setPin(r.pin());
        address.setCountry(r.country());
        address.setPhoneCountryCode(r.phoneCountryCode());
        address.setPhoneNumber(r.phoneNumber());
        boolean makeDefault = Boolean.TRUE.equals(r.isDefault());
        address.setDefault(makeDefault);
        Address saved = addressRepository.saveAndFlush(address);
        if (makeDefault) {
            addressRepository.findByUserIdOrderById(saved.getUserId()).stream()
                    .filter(a -> !a.getId().equals(saved.getId()) && a.isDefault())
                    .forEach(a -> a.setDefault(false));
        }
        return userMapper.toAddress(saved);
    }

    private Address find(Long userId, Long id) {
        return addressRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Address not found"));
    }
}