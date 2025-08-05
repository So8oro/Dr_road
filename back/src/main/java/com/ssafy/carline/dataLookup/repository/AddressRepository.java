package com.ssafy.carline.dataLookup.repository;

import com.ssafy.carline.dataLookup.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
