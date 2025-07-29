package com.ssafy.carline.domain.localstat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LocalStatResponseDto {
    private Integer newCount;
    private Integer completeCount;
    private Integer incompleteCount;
}
