package com.acme.clients;

import com.acme.dtos.LoginRequest;
import com.acme.dtos.LoginResponse;
import com.acme.config.ExternalApiProperties;
import com.acme.config.ExternalApiConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class UBSendClientTest {

    @Test
    void shouldLoginAndReturnToken() {
        // ARRANGE
        var properties = new ExternalApiProperties(
                "https://testing.test",
                "15342",
                "test@testing.com",
                "some-password"
        );

        var builder = new ExternalApiConfiguration()
                .externalApiRestClient(properties).mutate();

        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new UBSendClient(builder.build());

        var request = new LoginRequest(
                properties.username(),
                properties.password()
        );

        server.expect(requestTo("https://testing.test/v1/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("ClientId", "15342"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {
                          "username": "test@testing.com",
                          "password": "some-password"
                        }
                        """))
                .andRespond(withSuccess("""
                        {
                          "accessToken": "access-token"
                        }
                        """, MediaType.APPLICATION_JSON));

        // ACT
        var response = client.login(request);

        // ASSERT
        assertThat(response).isEqualTo(new LoginResponse(
                "access-token"
        ));

        server.verify();
    }

    @Test
    void shouldThrowWhenLoginFails() {
        // ARRANGE
        var properties = new ExternalApiProperties(
                "https://testing.test",
                "15342",
                "test@testing.com",
                "some-password"
        );

        var builder = new ExternalApiConfiguration()
                .externalApiRestClient(properties).mutate();

        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new UBSendClient(builder.build());

        var request = new LoginRequest(
                "test@testing.com",
                "wrong-password"
        );

        server.expect(requestTo("https://testing.test/v1/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.FORBIDDEN));

        // ACT and ASSERT
        assertThatThrownBy(() -> client.login(request))
                .isInstanceOf(HttpClientErrorException.Forbidden.class);

        server.verify();
    }

    @Test
    void shouldFetchParcelShops() {
        // ARRANGE
        var properties = new ExternalApiProperties(
                "https://testing.test",
                "15342",
                "test@testing.com",
                "some-password"
        );

        var builder = new ExternalApiConfiguration()
                .externalApiRestClient(properties).mutate();

        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new UBSendClient(builder.build());

        server.expect(requestTo(
                        "https://testing.test/v1/parcel-shops/parcel-shops"
                                + "?carrier=CORREOS&country=ES&limit=10"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("ClientId", "15342"))
                .andExpect(header("Authorization", "Bearer fake-token"))
                .andRespond(withSuccess("""
                      [
                        {
                          "id": "shop-123",
                          "name": "Madrid shop",
                          "carrier": "CORREOS",
                          "country": "ES",
                          "openingTimes": [
                            {
                              "day": 1,
                              "from": "09:00",
                              "to": "17:00",
                              "closedDuring": ""
                            }
                          ]
                        }
                      ]
                    """, MediaType.APPLICATION_JSON));

        // ACT
        var response = client.getParcelShops("fake-token");

        // ASSERT
        assertThat(response).isNotNull();
        assertThat(response.getParcelShops()).hasSize(1);

        var shop = response.getParcelShops().getFirst();
        assertThat(shop.getId()).isEqualTo("shop-123");
        assertThat(shop.getName()).isEqualTo("Madrid shop");
        assertThat(shop.getCarrier()).isEqualTo("CORREOS");
        assertThat(shop.getCountry()).isEqualTo("ES");

        assertThat(shop.getOpeningTimes()).hasSize(1);

        var openingTime = shop.getOpeningTimes().getFirst();
        assertThat(openingTime.getDay()).isEqualTo(1);
        assertThat(openingTime.getFrom()).isEqualTo("09:00");
        assertThat(openingTime.getTo()).isEqualTo("17:00");

        server.verify();
    }
}
