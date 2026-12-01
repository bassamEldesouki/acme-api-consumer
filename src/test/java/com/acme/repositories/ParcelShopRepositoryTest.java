package com.acme.repositories;

import com.acme.models.OpeningTime;
import com.acme.models.ParcelShop;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest(properties =
        "spring.mongodb.uri=mongodb://localhost:27017/acme_test")
class ParcelShopRepositoryTest {

    @Autowired
    private ParcelShopRepository repository;

    private final String shopId = UUID.randomUUID().toString();

    @AfterEach
    void cleanUp() {
        repository.deleteById(shopId);
    }

    @Test
    void shouldSaveAndReadParcelShop() {
        // ARRANGE
        var shop = new ParcelShop();
        shop.setId(shopId);
        shop.setName("Madrid test shop");
        shop.setCarrier("CORREOS");
        shop.setCountry("ES");
        shop.setOpeningTimes(List.of(
                new OpeningTime(1, "09:00", "17:00", "")
        ));

        // ACT
        repository.save(shop);
        var retrieved = repository.findById(shopId);

        // ASSERT
        assertThat(retrieved).isPresent();

        assertThat(retrieved.orElseThrow())
                .usingRecursiveComparison()
                .isEqualTo(shop);
    }
}