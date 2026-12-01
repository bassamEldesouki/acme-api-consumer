package com.acme;

import com.acme.services.ParcelShopService;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ParcelShopImportRunner implements ApplicationRunner {

    private final ParcelShopService service;

    public ParcelShopImportRunner(ParcelShopService service) {
        this.service = service;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        service.importParcelShops();
    }
}
