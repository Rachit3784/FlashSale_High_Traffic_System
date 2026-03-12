package com.heavytrafficsale.system.service;


import com.heavytrafficsale.system.model.dto.ShowCreationDTO;
import com.heavytrafficsale.system.model.entity.Show;
import com.heavytrafficsale.system.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowRepository showRepository;
    private final AdminService adminService;
    private final StringRedisTemplate redisTemplate;

    @Transactional
    public Show createShow(ShowCreationDTO dto, String adminUserId) {
        try {
            // 1. DTO to Entity Mapping
            Show show = Show.builder()
                    .movieName(dto.getMovieName())
                    .theaterName(dto.getTheaterName())
                    .timing(dto.getTiming())
                    .price(dto.getPrice())
                    .totalTickets(dto.getTotalTickets())
                    .availableTickets(dto.getTotalTickets())

                    .status("AVAILABLE")
                    .createdByAdminId(adminUserId)
                    .build();

            // 2. MongoDB Save
            Show savedShow = showRepository.save(show);

            // 3. Redis Stock Push
            String redisKey = "show_stock:" + savedShow.getId().toString();
            // Null check for Redis (Safety first!)
            if (redisTemplate.getConnectionFactory() != null) {
                redisTemplate.opsForValue().set(redisKey, String.valueOf(dto.getTotalTickets()));
            } else {
                throw new RuntimeException("Redis connection is down!");
            }

            // 4. Update Admin Stats
            adminService.updateAdminStatsOnShowCreation(adminUserId, savedShow.getId().toString());

            return savedShow;
        } catch (Exception e) {
            // Yahan se error throw hogi Controller ke paas
            throw new RuntimeException("Service Error: " + e.getMessage());
        }
    }

}