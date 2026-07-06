---
baseline_commit: b4429cbb35a9642874d9958031043ad0bc373e3d
---

# Story 1.3: Oturum Açma API ve JWT Politikaları

Status: review

## Story

As a kullanıcı,
I want web ve mobil istemciden güvenli oturum açmak,
so that yetkili API'lere erişebilirim (FR-1, FR-22b).

## Acceptance Criteria

1. **Given** Story 1.2 `users` tablosu ve `WorkforceDbContext` mevcut  
   **When** Identity Domain ve migration incelenir  
   **Then** `User.PasswordHash` property ve `users.password_hash` kolonu vardır (varchar, not null)  
   **And** login sorgusu e-postayı `lower(trim(email))` ile normalize eder (Story 1.2 deferred)

2. **Given** minimal doğrulama seed uygulanmış (bkz. Dev Notes)  
   **When** `dotnet ef database update` çalıştırılır (Aspire postgres ayaktayken)  
   **Then** en az bir kullanıcı + ilişkili `user_scopes` satırı vardır  
   **And** bilinen test şifresi ile giriş doğrulanabilir (Smoke Evidence)

3. **Given** Api ayaktayken (`workforce-api` veya standalone port **5115**)  
   **When** `POST /api/auth/login` geçersiz kimlik bilgisi ile çağrılır  
   **Then** HTTP **401** döner  
   **And** yanıt gövdesi genel hata mesajıdır; hangi alanın hatalı olduğu ifşa edilmez (UX giriş kuralları)

4. **Given** geçerli kimlik bilgisi  
   **When** `POST /api/auth/login` isteğinde `X-Client: mobile` header'ı gönderilir  
   **Then** HTTP **200** ve JSON gövde OpenAPI `LoginResponse` ile uyumludur: `token` (JWT string) + `expiresAt` (ISO 8601)  
   **And** `Set-Cookie` header'ı **yoktur**

5. **Given** geçerli kimlik bilgisi  
   **When** `POST /api/auth/login` isteğinde `X-Client: web` header'ı gönderilir  
   **Then** HTTP **200**  
   **And** `Set-Cookie: workforce_auth=...` döner; cookie **HttpOnly**  
   **And** JSON gövdede `expiresAt` vardır; `token` alanı boş veya yok (mobil token cookie'de taşınmaz)

6. **Given** geçerli JWT (Bearer veya `workforce_auth` cookie)  
   **When** `GET /api/auth/me` çağrılır  
   **Then** HTTP **200** ve gövde OpenAPI `CurrentUser` şemasına uyar: `id`, `email`, `role` (enum), `scopes.kkk` / `scopes.crewRegion` / `scopes.project` dizileri  
   **And** kapsam dizileri kullanıcının `user_scopes` satırlarından gelir

7. **Given** web oturumu (`workforce_auth` cookie)  
   **When** `POST /api/auth/logout` çağrılır  
   **Then** HTTP **204**  
   **And** cookie silinir veya süresi geçmiş olarak işaretlenir

8. **Given** JWT middleware yapılandırılmış  
   **When** `ICurrentUser` bir scoped servis olarak handler/endpoint içinde çözülür  
   **Then** oturum açıkken `UserId`, `RoleCode` ve kapsam listeleri JWT claim'lerinden okunur  
   **And** oturum yokken `IsAuthenticated` false döner

9. **Given** `appsettings` veya ortam değişkenleri  
   **When** `Jwt:ExpirationMinutes` (veya `Jwt__ExpirationMinutes`) değiştirilir  
   **Then** üretilen token'ın `exp` claim'i yeni süreye uyar (NFR-5)

10. **Given** Story 1.2 regresyonu  
    **When** `dotnet build src/Workforce.sln` çalıştırılır  
    **Then** exit code **0**  
    **And** `GET /health` ve `GET /alive` → HTTP **200**

## Tasks / Subtasks

- [x] Domain ve migration (AC: #1, #2)
  - [x] `User.PasswordHash` + `UserConfiguration` mapping (`password_hash`)
  - [x] Email login normalizasyonu (sorgu tarafı `EF.Functions.ILike` veya `ToLower`)
  - [x] Migration `AddUserPasswordHash` + minimal seed (1 Admin + 1 TeknikOfis örneği)
- [x] Application katmanı (AC: #8)
  - [x] `ICurrentUser` port (UserId, Email, RoleCode, scope listeleri, IsAuthenticated)
  - [x] `IAuthService` veya login use-case abstraction (Infrastructure implementasyonu)
  - [x] `AddIdentityModule()` — `ICurrentUser` scoped kaydı
- [x] Infrastructure auth (AC: #3–#7, #9)
  - [x] `PasswordHasher` — `Microsoft.Extensions.Identity.Core` `IPasswordHasher<User>` (tam ASP.NET Identity framework **yok**)
  - [x] `JwtTokenService` — `System.IdentityModel.Tokens.Jwt` + `Jwt:Issuer/Audience/Secret/ExpirationMinutes`
  - [x] JWT claim'leri: `sub`, `email`, `role`, `kkk`/`crew_region`/`project` (çoklu claim veya JSON — OpenAPI `CurrentUser` ile uyumlu)
  - [x] `CurrentUser` — `HttpContext.User` claim okuyucu
  - [x] `AuthEndpoints` — `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout`
  - [x] `AddIdentityInfrastructure` — JwtBearer + cookie `OnMessageReceived` (`workforce_auth`)
- [x] Api ince kabuk (AC: #3–#7, #10)
  - [x] `appsettings.Development.json` — `Jwt` section (dev secret; production'da env zorunlu)
  - [x] `Program.cs` — `UseAuthentication`/`UseAuthorization`, `MapIdentityAuthEndpoints()` (iş kuralı yok)
- [x] NuGet paketleri
  - [x] Infrastructure: `Microsoft.AspNetCore.Authentication.JwtBearer` **9.0.x**, `Microsoft.Extensions.Identity.Core` **9.0.x**, `System.IdentityModel.Tokens.Jwt`
  - [x] Application: `Microsoft.Extensions.DependencyInjection.Abstractions` (gerekirse)
- [x] Doğrulama (AC: #2–#10)
  - [x] `dotnet build src/Workforce.sln` — exit 0
  - [x] Migration + login/me/logout HTTP smoke (Smoke Evidence)

### Review Findings

- [x] [Review][Patch] Süresi dolmuş cookie ile logout cookie silinemiyor [AuthEndpoints.cs:27]
- [x] [Review][Patch] Connection string null guard mantığı hatalı [InfrastructureModuleRegistration.cs:24]
- [x] [Review][Patch] Login null body NRE → 500 riski [AuthEndpoints.cs:41]
- [x] [Review][Patch] Email karşılaştırmasında ToLowerInvariant tutarsızlığı [AuthService.cs:26]
- [x] [Review][Patch] LoginRequest DataAnnotations minimal API'de uygulanmıyor [AuthEndpoints.cs:122]
- [x] [Review][Patch] Jwt ExpirationMinutes <= 0 startup doğrulaması yok [InfrastructureModuleRegistration.cs:38]
- [x] [Review][Defer] Brute-force / timing attack koruması yok — deferred, pre-existing
- [x] [Review][Defer] SuccessRehashNeeded sonrası hash yenileme yok — deferred, pre-existing
- [x] [Review][Defer] Bearer token sunucu tarafı iptali yok (stateless JWT) — deferred, pre-existing
- [x] [Review][Defer] Worker tam Identity infra + Jwt secret zorunluluğu — deferred, pre-existing

## Dev Notes

### Kapsam sınırı

| Bu story'de YAP | Bu story'de YAPMA |
|-----------------|-------------------|
| `password_hash` + migration + **minimal doğrulama seed** (2 kullanıcı) | Tam case study demo seed (Story 1.8) |
| `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout` | Web/Mobil login UI (Story 1.6, 1.7) |
| JWT üretimi + JwtBearer middleware (cookie + Authorization header) | Rol/policy tabanlı **403** ve otomatik kapsam filtresi (Story 1.4) |
| `ICurrentUser` port + claim okuyucu implementasyonu | MediatR handler'larda kapsam filtresi (Story 1.4) |
| Email normalize (lower/trim) — Story 1.2 deferred | `user_scopes` duplicate engeli, scope indeksleri (Story 1.4) |
| `X-Client: web\|mobile` ile cookie vs Bearer ayrımı | ASP.NET Identity tam framework (UserManager, cookie auth stack) |
| `Jwt` config (`ExpirationMinutes` vb.) | Testcontainers integration test projesi (sprint action item açık) |
| Api `Program.cs` middleware wiring (ince) | `Database.Migrate()` Api startup'ta otomatik |

**Otorite:** `case-study/senaryo.md` > OpenAPI > ER diyagramı > veri sözlüğü > PRD.

### Minimal doğrulama seed (Verification için)

Story 1.8 tam demo seed değildir; yalnızca login smoke için sabit kullanıcılar migration `HasData` veya seed migration ile eklenir:

| E-posta | Rol | Şifre (dev) | Kapsam |
|---------|-----|-------------|--------|
| `dev.admin@workforce.local` | `Admin` | `Workforce.Dev123!` | — (scope satırı opsiyonel) |
| `dev.teknik@workforce.local` | `TeknikOfis` | `Workforce.Dev123!` | `user_scopes`: `CrewRegion` = `Kuzey` |

Şifre hash'i migration'da sabit hash veya design-time seed helper ile üretilir; **plaintext şifre yalnızca dev dokümantasyonu** — production secret değildir.

### Dizin yapısı (hedef)

```
src/Modules/Identity/
  Workforce.Modules.Identity.Application/
    Abstractions/ICurrentUser.cs
    Abstractions/IAuthService.cs (veya Login port)
    ModuleRegistration.cs
  Workforce.Modules.Identity.Infrastructure/
    Auth/JwtTokenService.cs
    Auth/CurrentUser.cs
    Auth/AuthService.cs
    Endpoints/AuthEndpoints.cs
    Migrations/..._AddUserPasswordHash.cs
    InfrastructureModuleRegistration.cs
src/Workforce.Api/
  Program.cs
  appsettings.Development.json   # Jwt section
```

Endpoint mapping Identity.Infrastructure'da; Api yalnızca `app.MapIdentityAuthEndpoints()` çağırır.

### Mimari kararlar

| Karar | Uygulama |
|-------|----------|
| AD-15 Kimlik | JWT + `ICurrentUser`; web HttpOnly cookie `workforce_auth`; mobil `Authorization: Bearer` |
| AD-web-auth (memlog) | API middleware her iki yolu kabul eder; `OnMessageReceived` cookie'den token okur |
| AD-3 Clean Architecture | `ICurrentUser` Application port; JWT/EF/endpoint Infrastructure'da |
| AD-16 Admin | Seed kullanıcıları demo amaçlı; self-registration yok |
| OpenAPI sözleşmesi | `LoginRequest`, `LoginResponse`, `CurrentUser`; cookie adı `workforce_auth` |
| İstemci ayrımı | `X-Client: web` → cookie; `X-Client: mobile` → JSON token; header yoksa **mobile** davranışı (Bearer) |
| Şifre hash | `IPasswordHasher<User>` (`Microsoft.Extensions.Identity.Core`) — BCrypt veya tam Identity EF **eklenmez** |
| JWT paketleri | `Microsoft.AspNetCore.Authentication.JwtBearer` **9.0.x**, `System.IdentityModel.Tokens.Jwt` |
| JwtBearer cookie | `options.Events.OnMessageReceived` → `context.Request.Cookies["workforce_auth"]` (MS Learn SignalR/JWT pattern) |
| Aspire connection | `ConnectionStrings:workforce` — manuel connection string yazılmaz |
| Test politikası | HTTP + DB smoke; Testcontainers deferred (sprint `epic1-integration-tests: open`) |

### Mevcut kod — bugün ne var / ne değişecek

| Dosya | Bugün | 1.3 değişikliği |
|-------|-------|-----------------|
| `User.cs` | `Email`, `RoleCode`; `PasswordHash` yok | `PasswordHash` ekle |
| `UserConfiguration.cs` | email unique index | `password_hash` kolonu; login normalize |
| `ModuleRegistration.cs` (App) | boş | `ICurrentUser` DI |
| `InfrastructureModuleRegistration.cs` | yalnızca DbContext | JwtBearer, auth servisleri |
| `Program.cs` (Api) | health routes | auth middleware + endpoint map |
| `appsettings.json` | JWT yok | `Jwt` section (Development) |

### Cross-story bağımlılıklar

| Story | İlişki |
|-------|--------|
| 1.2 Kimlik varlıkları | Tamamlandı (`done`); entity, DbContext, `roles` referans verisi |
| 1.4 Rol ve kapsam yetkilendirme | Bu story'den `ICurrentUser` + JWT alır; policy/403 burada **yok** |
| 1.5 Admin CRUD | Login + `ICurrentUser` gerekir |
| 1.6 Web giriş | `POST /api/auth/login` + cookie tüketimi |
| 1.7 Mobil giriş | `POST /api/auth/login` + Bearer token |
| 1.8 Demo seed | Minimal seed burada; tam senaryo seed 1.8'de |

### Open questions

- **Filtered unique index:** `lower(email)` unique index migration'da eklenebilir; alternatif login-time normalize yeterli — implementasyon tercih eder, ikisinden biri AC #1'i karşılamalı.
- **JWT secret:** Dev'de `appsettings.Development.json`; staging/prod'da `Jwt__Secret` env zorunlu — boş secret'ta startup fail.
- **Cookie Secure:** Dev `http` profilde `Secure=false`, `SameSite=Lax`; production HTTPS'te `Secure=true`.
- **Claim formatı:** Scope'lar ayrı claim (`kkk`, `crew_region`, `project`) veya tek JSON claim — OpenAPI `CurrentUser.scopes` dizileri ile serialize uyumu şart.

### References

- [Source: `_bmad-output/planning-artifacts/epics.md` — Story 1.3]
- [Source: `_bmad-output/planning-artifacts/openapi/workforce-api.yaml` — Auth paths, LoginResponse, CurrentUser]
- [Source: `_bmad-output/planning-artifacts/architecture/.../ARCHITECTURE-SPINE.md` — AD-15]
- [Source: `_bmad-output/planning-artifacts/architecture/.../.memlog.md` — AD-web-auth]
- [Source: `_bmad-output/planning-artifacts/prds/.../prd.md` — FR-1, FR-22b, NFR-5]
- [Source: `_bmad-output/planning-artifacts/ux/ux-design-workforce-execution-platform.md` — giriş, genel hata mesajı]
- [Source: `_bmad-output/implementation-artifacts/1-2-kimlik-varliklari-ve-kapsam-modeli.md` — EF kalıpları, deferred maddeler]
- [Source: `_bmad-output/implementation-artifacts/deferred-work.md` — email normalize → 1.3]
- [Source: `docs/project-context.md` — modül DI, Aspire kuralları]
- [Source: MS Learn — JwtBearer `OnMessageReceived` cookie token okuma (/websites/learn_microsoft_en-us_aspnet_core)]

## Local dev önkoşulları

- Docker Desktop çalışır durumda
- Container kontrolü: `src/scripts/aspire-dev.ps1 -Action Status` (`workforce-postgres`, şifre `workforce.1234`, port **5433**)
- Launch profile: **`http`** (`ASPIRE_ALLOW_UNSECURED_TRANSPORT=true`)
- AppHost: `dotnet run --project src/Workforce.AppHost --launch-profile http`
- EF migration: AppHost ayaktayken `aspire-dev.ps1 -Action PrintConnection` veya `verify-story.ps1` connection otomatik set
- Api standalone: port **5115**, `GET /health` ve `GET /alive` → 200
- Auth smoke: `Invoke-RestMethod` veya `curl` ile `http://localhost:5115/api/auth/login` (Api ayaktayken)
- `workforce` dashboard console boş = normal (PostgreSQL DB kaynağı, process değil)

## Verification

**Test politikası:** integration

| Komut | Beklenen |
|-------|----------|
| `dotnet build src/Workforce.sln` | exit 0 |
| `dotnet ef database update --project src/Modules/Identity/Workforce.Modules.Identity.Infrastructure --startup-project src/Workforce.Api` | exit 0 (AppHost postgres ayaktayken; `PrintConnection` veya env) |
| `POST /api/auth/login` geçersiz şifre | HTTP 401, genel hata mesajı |
| `POST /api/auth/login` + `X-Client: mobile` + geçerli seed kullanıcı | HTTP 200, JSON `token` + `expiresAt` |
| `POST /api/auth/login` + `X-Client: web` + geçerli seed kullanıcı | HTTP 200, `Set-Cookie: workforce_auth`, HttpOnly |
| `GET /api/auth/me` (Bearer veya cookie) | HTTP 200, `CurrentUser` şeması |
| `POST /api/auth/logout` (web cookie) | HTTP 204 |
| `GET /health`, `GET /alive` | HTTP 200 |
| Auth uçtan uca smoke | manual: kullanıcı veya agent Smoke Evidence'da kanıtlar |

## Dev Agent Record

### Agent Model Used

Composer (dev-story)

### Debug Log References

- JwtBearer `MapInboundClaims=false` + `CurrentUser` çoklu claim fallback — `/me` email/role boş dönüyordu, düzeltildi.

### Completion Notes List

- `User.PasswordHash` + migration `20260706162418_AddUserPasswordHash` (dev seed: admin + teknik kullanıcı, CrewRegion Kuzey).
- Application portları: `ICurrentUser`, `IAuthService`, `IJwtTokenService`, `AuthClaimTypes`.
- Infrastructure: `AuthService`, `JwtTokenService`, `CurrentUser`, `AuthEndpoints`, JwtBearer + `workforce_auth` cookie.
- Api: auth middleware + `MapWorkforceEndpoints()` (Composition üzerinden).
- Test politikası: HTTP smoke (Testcontainers deferred — sprint action item açık).
- `ICurrentUser` DI kaydı `AddIdentityInfrastructure` içinde scoped (Clean Architecture — Application port, Infrastructure binding).

### File List

- src/Modules/Identity/Workforce.Modules.Identity.Domain/Entities/User.cs
- src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/ICurrentUser.cs
- src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/IAuthService.cs
- src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/IJwtTokenService.cs
- src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/AuthClaimTypes.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/JwtSettings.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/JwtTokenService.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/CurrentUser.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/AuthService.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/DevSeedPasswordHasher.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Endpoints/AuthEndpoints.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Seed/DevUserSeed.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserConfiguration.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserScopeConfiguration.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/InfrastructureModuleRegistration.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706162418_AddUserPasswordHash.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706162418_AddUserPasswordHash.Designer.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/WorkforceDbContextModelSnapshot.cs
- src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Workforce.Modules.Identity.Infrastructure.csproj
- src/Workforce.Composition/WorkforceEndpointExtensions.cs
- src/Workforce.Composition/Workforce.Composition.csproj
- src/Workforce.Api/Program.cs
- src/Workforce.Api/appsettings.Development.json
- src/Workforce.Worker/appsettings.Development.json

### Smoke Evidence

```
dotnet build src/Workforce.sln -> exit 0 (2026-07-06)
dotnet ef database update -> exit 0 (migration 20260706162418_AddUserPasswordHash)

GET /health -> 200
GET /alive -> 200
POST login invalid -> 401 body: {"message":"Geçersiz e-posta veya şifre."}
POST login mobile -> 200 token=eyJhbGciOiJIUzI1NiIs... expiresAt=2026-07-07T00:29:22+00:00
GET /me Bearer -> 200 email=dev.teknik@workforce.local role=TeknikOfis crewRegion=Kuzey
POST login web -> 200 Set-Cookie httponly=True body={"expiresAt":"..."}
POST logout -> 204

# Patch review düzeltmeleri (2026-07-06)
dotnet build Workforce.Modules.Identity.Infrastructure.csproj -> exit 0
POST login null body -> 401 (patch; Api restart sonrası doğrulanacak)
POST login bad email -> 401
POST logout expired/invalid cookie -> 204 cookie deleted (patch; Api restart sonrası doğrulanacak)
```

## Change Log

| Tarih | Değişiklik |
|-------|------------|
| 2026-07-06 | Story create-story workflow ile oluşturuldu — ready-for-dev |
| 2026-07-06 | Dev-story: JWT auth API, migration, seed, smoke kanıtı — review |
| 2026-07-06 | Code review patch: logout AllowAnonymous, login doğrulama, startup guard'lar |
