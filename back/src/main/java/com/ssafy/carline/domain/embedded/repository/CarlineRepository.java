package com.ssafy.carline.domain.embedded.repository;

import com.ssafy.carline.domain.embedded.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarlineRepository extends JpaRepository<Carline, Long> {

}
