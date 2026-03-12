package com.heavytrafficsale.system.repository;


import com.heavytrafficsale.system.model.entity.Show;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;



public interface ShowRepository extends MongoRepository<Show, ObjectId> {
}