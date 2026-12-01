package com.acme.clients;

import com.acme.dtos.LoginRequest;
import com.acme.dtos.LoginResponse;
import com.acme.models.ParcelShopResponse;

public interface UBSendApiClient {
    LoginResponse login(LoginRequest loginRequest);
    ParcelShopResponse getParcelShops(String accessToken);
}
