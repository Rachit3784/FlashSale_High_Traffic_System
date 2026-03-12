package com.heavytrafficsale.system.service;
import com.heavytrafficsale.system.model.entity.Admin;
import com.heavytrafficsale.system.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;



@Service
@RequiredArgsConstructor
public class AdminService {
    private final AdminRepository adminRepository;


    public void updateAdminStatsOnSaleLaunch(String adminUserId, String saleId) {
        Admin admin = adminRepository.findByUserId(adminUserId)
                .orElseThrow(() -> new RuntimeException("Admin Dashboard find karne mein dikkat aayi!"));

        admin.setCurrentLiveSaleId(saleId);
        admin.setTotalLaunchedSales(admin.getTotalLaunchedSales() + 1);

        // History list check karke add karo
        if (admin.getSaleHistoryIds() == null) {
            admin.setSaleHistoryIds(new ArrayList<>());
        }
        if (!admin.getSaleHistoryIds().contains(saleId)) {
            admin.getSaleHistoryIds().add(saleId);
        }

        admin.setLastUpdated(LocalDateTime.now());
        adminRepository.save(admin);
    }


    public void updateAdminStatsOnShowCreation(String userId, String showId) {
        // Find admin by userId, agar nahi hai to naya create karo
        Admin admin = adminRepository.findByUserId(userId)
                .orElse(Admin.builder()
                        .userId(userId)
                        .showHistoryIds(new ArrayList<>())
                        .totalShowsLaunched(0)
                        .totalEarning(0.0)
                        .build());

        // Stats update karo
        admin.setTotalShowsLaunched(admin.getTotalShowsLaunched() + 1);
        admin.setCurrentShowId(showId);
        admin.getShowHistoryIds().add(showId);
        admin.setLastUpdated(LocalDateTime.now());

        adminRepository.save(admin);

    }
}