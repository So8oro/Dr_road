package com.ssafy.carline.domain.address.repository;

import com.ssafy.carline.domain.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;


public interface AddressRepository extends JpaRepository<Address, Long> {

}
