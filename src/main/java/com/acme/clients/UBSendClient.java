package com.acme.clients;

import com.acme.LoginRequest;
import com.acme.LoginResponse;
import com.acme.UBSendApiClient;
import com.acme.config.ExternalApiProperties;
import com.acme.models.ParcelShopResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UBSendClient implements UBSendApiClient{

    private final RestClient restClient;
    private final ExternalApiProperties properties;

    public UBSendClient (@Qualifier("externalApiRestClient")RestClient restClient, ExternalApiProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        return restClient.post()
                .uri("v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(loginRequest)
                .header("ClientId", properties.clientId())
                .retrieve()
                .body(LoginResponse.class);
    }

    @Override
    public ParcelShopResponse getParcelShops(String accessToken) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1/parcel-shops/parcel-shops")
                        .queryParam("carrier", "CORREOS")
                        .queryParam("country", "ES")
                        .queryParam("limit", 10)
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .body(ParcelShopResponse.class);
    }
}
