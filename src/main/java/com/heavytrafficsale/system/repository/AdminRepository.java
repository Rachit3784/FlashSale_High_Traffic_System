package com.heavytrafficsale.system.repository;

import com.heavytrafficsale.system.model.entity.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;



public interface AdminRepository extends MongoRepository<Admin, String> {
    Optional<Admin> findByUserId(String userId);
}