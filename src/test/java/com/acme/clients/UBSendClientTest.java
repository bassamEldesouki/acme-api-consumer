package com.acme.clients;

import com.acme.LoginRequest;
import com.acme.LoginResponse;
import com.acme.config.ExternalApiProperties;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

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
                "15342"
        );

        var builder = RestClient.builder()
                .baseUrl(properties.baseUrl());

        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new UBSendClient(builder.build(), properties);

        var request = new LoginRequest(
                "test@testing.com",
                "some-password"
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
                "15342"
        );

        var builder = RestClient.builder()
                .baseUrl(properties.baseUrl());

        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new UBSendClient(builder.build(), properties);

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
}