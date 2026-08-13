package com.learning.oauth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Oauth2AuthServerApplicationTests {

	@LocalServerPort
	int port;

	@Test
	void clientCredentialsGrantIssuesAccessToken() {
		RestClient client = RestClient.create();
		@SuppressWarnings("unchecked")
		Map<String, Object> body = client.post()
				.uri("http://localhost:" + port + "/oauth2/token")
				.headers(headers -> headers.setBasicAuth("pos-client", "pos-secret"))
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.body("grant_type=client_credentials&scope=pos.print")
				.retrieve()
				.body(Map.class);

		assertThat(body).isNotNull();
		assertThat(body.get("access_token")).isNotNull();
		assertThat(body.get("token_type").toString()).isEqualToIgnoringCase("Bearer");
	}

	@Test
	void openIdConfigurationIsPublished() {
		RestClient client = RestClient.create();
		@SuppressWarnings("unchecked")
		Map<String, Object> body = client.get()
				.uri("http://localhost:" + port + "/.well-known/openid-configuration")
				.retrieve()
				.body(Map.class);

		assertThat(body).isNotNull();
		assertThat(body.get("token_endpoint").toString()).contains("/oauth2/token");
		assertThat(body.get("authorization_endpoint").toString()).contains("/oauth2/authorize");
	}
}
