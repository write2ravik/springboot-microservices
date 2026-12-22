package com.learning.libraryservice.dto;

import com.learning.libraryservice.entity.Address;
import jakarta.validation.constraints.Size;

public record AddressDto(
    @Size(max = 100) String street,
    @Size(max = 50) String city,
    @Size(max = 10) String postalCode) {

  public static AddressDto from(Address address) {
    // Hibernate returns a null embeddable when all its columns are null
    return address == null ? null
        : new AddressDto(address.getStreet(), address.getCity(), address.getPostalCode());
  }

  public Address toEntity() {
    Address address = new Address();
    address.setStreet(street);
    address.setCity(city);
    address.setPostalCode(postalCode);
    return address;
  }
}
