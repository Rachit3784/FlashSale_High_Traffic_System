package com.heavytrafficsale.system.repository;


import com.heavytrafficsale.system.model.entity.Ticket;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends MongoRepository<Ticket, ObjectId> {

    // Un tickets ko dhundne ke liye jinhone payment nahi ki aur time khatam ho gaya
    List<Ticket> findByStatusAndExpiryTimeBefore(String status, LocalDateTime now);

    // Kisi user ki saari tickets nikalne ke liye
    List<Ticket> findByUserId(String userId);
}
