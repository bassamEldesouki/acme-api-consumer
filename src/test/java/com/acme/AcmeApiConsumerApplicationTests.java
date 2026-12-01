package com.acme;

import com.acme.services.ParcelShopService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.Mockito.verify;

@SpringBootTest(properties = {
		"external-api.username=test@example.com",
		"external-api.password=fake-password"
})
class AcmeApiConsumerApplicationTests {

	@MockitoBean
	private ParcelShopService service;

	@Test
	void shouldInvokeImportOnStartup() {
		verify(service).importParcelShops();
	}
}