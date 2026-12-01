package com.acme.repositories;

import com.acme.models.ParcelShop;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ParcelShopRepository extends MongoRepository<ParcelShop, String> {
}
