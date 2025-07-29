package com.ssafy.carline.domain.localstat.repository;

import com.ssafy.carline.domain.entity.Carline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocalStatRepository extends JpaRepository<Carline, Long> {
    List<Carline> findBy();
}
