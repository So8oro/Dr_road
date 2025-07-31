package com.ssafy.carline.domain.localstat.repository;

import com.ssafy.carline.domain.entity.Carline;
import com.ssafy.carline.domain.localstat.dto.LocalStatResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LocalStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    
    """, nativeQuery = true)
    LocalStatResponseDto findStat(
            @Param("locType") String locType,
            @Param("location") String location
    );
}
