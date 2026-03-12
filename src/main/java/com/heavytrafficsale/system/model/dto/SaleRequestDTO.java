package com.heavytrafficsale.system.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleRequestDTO {
    private String saleName;
    private String saleDescription;
    private String bannerImageUrl;
    private String showId;
    private LocalDateTime saleStartTime;
    private LocalDateTime saleEndTime;
    private String saleStatus;

}