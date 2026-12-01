package com.acme.services;

import com.acme.dtos.LoginRequest;
import com.acme.clients.UBSendApiClient;
import com.acme.config.ExternalApiProperties;
import com.acme.repositories.ParcelShopRepository;
import org.springframework.stereotype.Service;

@Service
public class ParcelShopServiceImpl implements ParcelShopService {

    private final UBSendApiClient client;
    private final ParcelShopRepository repository;
    private final ExternalApiProperties properties;

    public ParcelShopServiceImpl(
            UBSendApiClient client,
            ParcelShopRepository repository,
            ExternalApiProperties properties
    ) {
        this.client = client;
        this.repository = repository;
        this.properties = properties;
    }

    @Override
    public void importParcelShops() {
        var request = new LoginRequest(
                properties.username(),
                properties.password()
        );

        var loginResponse = client.login(request);

        var parcelShopResponse =
                client.getParcelShops(loginResponse.accessToken());

        repository.saveAll(parcelShopResponse.getParcelShops());
    }
}