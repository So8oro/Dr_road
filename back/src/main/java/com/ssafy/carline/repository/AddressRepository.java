package com.ssafy.carline.repository;

import com.ssafy.carline.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AddressRepository extends JpaRepository<Address, Long> {
}
