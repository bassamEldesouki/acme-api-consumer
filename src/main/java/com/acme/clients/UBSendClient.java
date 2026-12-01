package com.acme.clients;

import com.acme.dtos.LoginRequest;
import com.acme.dtos.LoginResponse;
import com.acme.models.ParcelShop;
import com.acme.models.ParcelShopResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class UBSendClient implements UBSendApiClient{

    private final RestClient restClient;

    public UBSendClient (@Qualifier("externalApiRestClient")RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        return restClient.post()
                .uri("v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(loginRequest)
                .retrieve()
                .body(LoginResponse.class);
    }

    @Override
    public ParcelShopResponse getParcelShops(String accessToken) {
        var shops = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/parcel-shops/parcel-shops")
                        .queryParam("carrier", "CORREOS")
                        .queryParam("country", "ES")
                        .queryParam("limit", 10)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(new ParameterizedTypeReference<List<ParcelShop>>() {});

        return new ParcelShopResponse(shops);
    }
}
