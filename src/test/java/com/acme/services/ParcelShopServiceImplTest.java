package com.acme.services;

import com.acme.dtos.LoginRequest;
import com.acme.dtos.LoginResponse;
import com.acme.clients.UBSendApiClient;
import com.acme.config.ExternalApiProperties;
import com.acme.models.ParcelShop;
import com.acme.models.ParcelShopResponse;
import com.acme.repositories.ParcelShopRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ParcelShopServiceImplTest {

    @Test
    void shouldLoginFetchAndSaveParcelShops() {
        // ARRANGE
        var client = mock(UBSendApiClient.class);
        var repository = mock(ParcelShopRepository.class);
        var properties = mock(ExternalApiProperties.class);

        when(properties.username()).thenReturn("test@testing.com");
        when(properties.password()).thenReturn("fake-password");

        var service = new ParcelShopServiceImpl(
                client, repository, properties
        );

        var request = new LoginRequest(
                "test@testing.com", "fake-password"
        );

        var loginResponse = mock(LoginResponse.class);
        when(loginResponse.accessToken()).thenReturn("fake-token");

        var shop = new ParcelShop();
        shop.setId("shop-123");
        shop.setName("Madrid shop");

        var shops = List.of(shop);
        var response = new ParcelShopResponse(shops);

        when(client.login(request)).thenReturn(loginResponse);
        when(client.getParcelShops("fake-token")).thenReturn(response);

        // ACT
        service.importParcelShops();

        // ASSERT
        var order = inOrder(client, repository);

        order.verify(client).login(request);
        order.verify(client).getParcelShops("fake-token");
        order.verify(repository).saveAll(shops);
    }

    @Test
    void shouldStopWhenLoginFails() {
        // ARRANGE
        var client = mock(UBSendApiClient.class);
        var repository = mock(ParcelShopRepository.class);
        var properties = mock(ExternalApiProperties.class);

        when(properties.username()).thenReturn("test@testing.com");
        when(properties.password()).thenReturn("fake-password");

        var service = new ParcelShopServiceImpl(
                client, repository, properties
        );

        var request = new LoginRequest(
                "test@testing.com", "fake-password"
        );

        var failure = new HttpClientErrorException(HttpStatus.FORBIDDEN);

        when(client.login(request)).thenThrow(failure);

        // ACT + ASSERT
        assertThatThrownBy(service::importParcelShops)
                .isSameAs(failure);

        verify(client).login(request);
        verifyNoMoreInteractions(client);
        verifyNoInteractions(repository);
    }
}