package com.bookworm.store.mapper;

import com.bookworm.store.dto.AddressDto;
import com.bookworm.store.dto.UserDto;
import com.bookworm.store.entity.Address;
import com.bookworm.store.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto toUser(User u) {
        return new UserDto(u.getId(), u.getEmail(), u.getFirstName(), u.getLastName(), u.getPhone(), u.getRole(),
                u.getGiftPoints(), u.getCreatedAt());
    }

    public AddressDto toAddress(Address a) {
        return new AddressDto(a.getId(), a.getFirstName(), a.getLastName(), a.getEmail(), a.getAddressLine(),
                a.getCity(), a.getState(), a.getPin(), a.getCountry(), a.getPhoneCountryCode(), a.getPhoneNumber(),
                a.isDefault());
    }
}