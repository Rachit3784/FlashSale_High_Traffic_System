package com.heavytrafficsale.system.repository;

import com.heavytrafficsale.system.model.entity.Sale;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaleRepository extends MongoRepository<Sale, ObjectId> {

    // Status ke basis par sales dhoondne ke liye (e.g. LIVE sales)
    List<Sale> findByStatus(String status);

    // Kisi specific admin ne kitni sales banayi hain
    List<Sale> findByCreatedByAdminId(String adminId);

    // Show ID se sale dhoondne ke liye
    Optional<Sale> findByShowId(String showId);
}