package com.heavytrafficsale.system.service;


import com.heavytrafficsale.system.model.dto.SaleRequestDTO;
import com.heavytrafficsale.system.model.entity.Sale;
import com.heavytrafficsale.system.model.entity.Show;
import com.heavytrafficsale.system.repository.SaleRepository;
import com.heavytrafficsale.system.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaleService {
    private final SaleRepository saleRepository;
    private final ShowRepository showRepository;
    private final AdminService adminService;
    private final StringRedisTemplate redisTemplate;
    // 1. Create Sale (Upcoming)
    public Sale createSale(SaleRequestDTO dto, String adminUserId) {
        Sale sale = Sale.builder()
                .saleName(dto.getSaleName())
                .saleDescription(dto.getSaleDescription())
                .bannerImageUrl(dto.getBannerImageUrl())
                .showId(dto.getShowId())
                .saleStartTime(dto.getSaleStartTime())
                .saleEndTime(dto.getSaleEndTime())
                .createdByAdminId(adminUserId)
                .status("UPCOMING")
                .totalUserRequest(0)
                .build();

        return saleRepository.save(sale);
    }

    // 2. Launch Sale (Making it LIVE)
    @Transactional
    public Sale launchSale(String saleId, String adminUserId) {
        Sale sale = saleRepository.findById(new ObjectId(saleId))
                .orElseThrow(() -> new RuntimeException("Sale record nahi mila!"));

        // 1. DB Updates (Sale status LIVE and Show status ON_SALE)
        sale.setStatus("LIVE");
        Sale savedSale = saleRepository.save(sale);

        Show show = showRepository.findById(new ObjectId(sale.getShowId()))
                .orElseThrow(() -> new RuntimeException("Show nahi mila!"));
        show.setSaleId(saleId);
        show.setStatus("ON_SALE");
        showRepository.save(show);

        // ================== REDIS INITIALIZATION (PRODUCTION READY) ==================
        String showId = sale.getShowId();

        // Redis Keys
        String stockKey = "show_stock:" + showId;
        String priceKey = "show_price:" + showId; // Added for Payment Calc
        String mappingKey = "show_to_sale:" + showId;
        String statusKey = "sale_status:" + saleId;
        String timingKey = "sale_timings:" + saleId; // Added for Gatekeeping

        // 1. Stock & Price Load
        redisTemplate.opsForValue().set(stockKey, String.valueOf(show.getTotalTickets()));
        redisTemplate.opsForValue().set(priceKey, String.valueOf(show.getPrice()));

        // 2. Mapping & Status
        redisTemplate.opsForValue().set(mappingKey, saleId);
        redisTemplate.opsForValue().set(statusKey, "ACTIVE");

        // 3. Timings Load (Start and End)
        String timings = sale.getSaleStartTime().toString() + "|" + sale.getSaleEndTime().toString();
        redisTemplate.opsForValue().set(timingKey, timings);

        // 4. Expiry/TTL (Clean up 30MB Redis automatically)
        long durationInSeconds = java.time.Duration.between(
                java.time.LocalDateTime.now(),
                sale.getSaleEndTime()
        ).getSeconds();

        if (durationInSeconds > 0) {
            redisTemplate.expire(stockKey, java.time.Duration.ofSeconds(durationInSeconds));
            redisTemplate.expire(priceKey, java.time.Duration.ofSeconds(durationInSeconds));
            redisTemplate.expire(mappingKey, java.time.Duration.ofSeconds(durationInSeconds));
            redisTemplate.expire(statusKey, java.time.Duration.ofSeconds(durationInSeconds));
            redisTemplate.expire(timingKey, java.time.Duration.ofSeconds(durationInSeconds));
        }

        adminService.updateAdminStatsOnSaleLaunch(adminUserId, saleId);
        return savedSale;
    }
}