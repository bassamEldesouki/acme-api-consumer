package com.acme;

import com.acme.models.ParcelShopResponse;

public interface UBSendApiClient {
    LoginResponse login(LoginRequest loginRequest);
    ParcelShopResponse getParcelShops(String accessToken);
}
