package com.ssafy.carline.domain.statusstat.repository;

import com.ssafy.carline.domain.entity.Carline;
import com.ssafy.carline.domain.statusstat.dto.StatusStatResponseDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface StatusStatRepository extends JpaRepository<Carline, Long> {
    @Query(value = """
    
    """, nativeQuery = true)
    List<StatusStatResponseDto> findStat(
            @Param("locType") String locType,
            @Param("location") String location,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}
