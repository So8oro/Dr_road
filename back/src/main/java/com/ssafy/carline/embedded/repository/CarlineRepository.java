package com.ssafy.carline.embedded.repository;

import com.ssafy.carline.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarlineRepository extends JpaRepository<Carline, Long> {

}
