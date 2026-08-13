package com.learning.oauth.config;

import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/**
 * Clients and users for Spring Boot 4's OAuth2 Authorization Server auto-configuration.
 * HTTP endpoints (/oauth2/token, /oauth2/authorize, OIDC discovery) come from the starter.
 */
@Configuration
@EnableWebSecurity
public class AuthorizationServerConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(PasswordEncoder encoder) {
		return new InMemoryUserDetailsManager(
				User.builder()
						.username("cashier")
						.password(encoder.encode("Cashier123!"))
						.roles("CASHIER")
						.build(),
				User.builder()
						.username("admin")
						.password(encoder.encode("Admin123!"))
						.roles("ADMIN")
						.build());
	}

	@Bean
	RegisteredClientRepository registeredClientRepository(PasswordEncoder encoder) {
		RegisteredClient posClient = RegisteredClient.withId("pos-client")
				.clientId("pos-client")
				.clientSecret(encoder.encode("pos-secret"))
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
				.authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
				.redirectUri("http://localhost:9900/login/oauth2/code/pos-client")
				.redirectUri("http://127.0.0.1:9900/login/oauth2/code/pos-client")
				.postLogoutRedirectUri("http://localhost:9900/")
				.scope(OidcScopes.OPENID)
				.scope(OidcScopes.PROFILE)
				.scope("pos.print")
				.scope("pos.config")
				.clientSettings(ClientSettings.builder().requireAuthorizationConsent(true).build())
				.tokenSettings(TokenSettings.builder()
						.accessTokenTimeToLive(Duration.ofHours(2))
						.refreshTokenTimeToLive(Duration.ofDays(7))
						.build())
				.build();

		RegisteredClient usersClient = RegisteredClient.withId("users-client")
				.clientId("users-client")
				.clientSecret(encoder.encode("users-secret"))
				.clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
				.authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
				.authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
				.authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
				.redirectUri("http://localhost:8090/login/oauth2/code/users-client")
				.scope(OidcScopes.OPENID)
				.scope("users.read")
				.clientSettings(ClientSettings.builder().requireAuthorizationConsent(false).build())
				.tokenSettings(TokenSettings.builder()
						.accessTokenTimeToLive(Duration.ofHours(1))
						.build())
				.build();

		return new InMemoryRegisteredClientRepository(posClient, usersClient);
	}

	@Bean
	AuthorizationServerSettings authorizationServerSettings() {
		return AuthorizationServerSettings.builder()
				.multipleIssuersAllowed(true)
				.build();
	}
}
