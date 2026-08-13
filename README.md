# OAuth 2.0 Authorization Server

Spring Authorization Server (OIDC). Issues JWT access tokens for the POS API and other resource servers.

## Run

```powershell
cd "d:\Learning\Spring Boot\oauth2-auth-server"
.\mvnw.cmd spring-boot:run
```

- Issuer / login: http://localhost:9000
- Discovery: http://localhost:9000/.well-known/openid-configuration
- Token: `POST http://localhost:9000/oauth2/token`
- Authorize (browser): http://localhost:9000/oauth2/authorize

## Demo users (form login)

| Username | Password | Role |
| --- | --- | --- |
| `cashier` | `Cashier123!` | CASHIER |
| `admin` | `Admin123!` | ADMIN |

## Clients

| client_id | client_secret | Grants | Scopes |
| --- | --- | --- | --- |
| `pos-client` | `pos-secret` | authorization_code, refresh_token, **client_credentials** | `openid`, `profile`, `pos.print`, `pos.config` |
| `users-client` | `users-secret` | authorization_code, client_credentials | `openid`, `users.read` |

### Machine token for the POS API (client credentials)

```powershell
curl -u pos-client:pos-secret `
  -d "grant_type=client_credentials&scope=pos.print pos.config" `
  http://localhost:9000/oauth2/token
```

Use `access_token` as `Authorization: Bearer ...` on the POS API when `pos.security.oauth2-enabled=true`.

### Authorization code (browser)

1. Open `/oauth2/authorize?response_type=code&client_id=pos-client&scope=openid pos.print&redirect_uri=http://localhost:9900/login/oauth2/code/pos-client`
2. Log in as `cashier` / `Cashier123!`
3. Approve consent
4. Exchange `code` at `/oauth2/token` with `grant_type=authorization_code`

This is the same OAuth 2.0 / OIDC flow used by Google, GitHub, and Azure AD, running locally.
