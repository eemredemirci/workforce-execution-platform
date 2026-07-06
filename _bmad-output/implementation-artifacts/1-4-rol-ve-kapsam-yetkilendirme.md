---
baseline_commit: b4429cbb35a9642874d9958031043ad0bc373e3d
---

# Story 1.4: Rol ve Kapsam Yetkilendirme

Status: done

## Story

As a sistem,
I want her API isteğinde rol ve KKK/bölge/proje filtresini uygulamak,
so that kullanıcı yalnız yetkili kayıtları görür (FR-1, FR-22b).

## Acceptance Criteria

1. **Given** Story 1.3 JWT middleware ve `ICurrentUser` mevcut  
   **When** `InfrastructureModuleRegistration` incelenir  
   **Then** rol bazlı authorization policy'leri kayıtlıdır (`Admin`, `TeknikOfis`, `UstaBasi`, `SahaSefi`, `ProjeMuduru` — `RoleCodes` ile uyumlu)  
   **And** yetkisiz rol ile korumalı endpoint'e istek HTTP **403** döner (401 değil)  
   **And** yanıt gövdesi UX-DR4 metnini içerir: `"Bu sayfaya erişim yetkiniz yok"` (ProblemDetails veya eşdeğer JSON)

2. **Given** oturum açılmamış istek  
   **When** `[Authorize]` veya `RequireAuthorization()` korumalı endpoint çağrılır  
   **Then** HTTP **401** döner  
   **And** Story 1.3 login/me/logout davranışı bozulmaz

3. **Given** `dev.teknik@workforce.local` oturumu (rol `TeknikOfis`, kapsam `CrewRegion=Kuzey`)  
   **When** kapsam korumalı doğrulama endpoint'i farklı `crewRegion` değeri ile çağrılır  
   **Then** HTTP **403** döner  
   **And** gövde yetkisiz mesajı içerir

4. **Given** aynı endpoint `crewRegion=Kuzey` ile çağrılır  
   **When** kullanıcı kapsamı eşleşir  
   **Then** HTTP **200** döner

5. **Given** `dev.admin@workforce.local` oturumu (rol `Admin`)  
   **When** aynı kapsam korumalı endpoint herhangi bir geçerli kapsam parametresi ile çağrılır  
   **Then** HTTP **200** döner (Admin kapsam bypass — AD-16)

6. **Given** `dev.ustabasi@workforce.local` oturumu (rol `UstaBasi`, kapsam `Kkk=KKK-01`)  
   **When** kapsam korumalı endpoint `kkk=KKK-02` ile çağrılır  
   **Then** HTTP **403**  
   **When** `kkk=KKK-01` ile çağrılır  
   **Then** HTTP **200**

7. **Given** Application katmanı  
   **When** `IScopeAuthorizer` (veya eşdeğer port) çözülür  
   **Then** `EnsureCrewRegion`, `EnsureKkk`, `EnsureProject` (veya tek `EnsureScope`) metotları `ICurrentUser` claim'lerini kullanır  
   **And** Admin rolünde kapsam kontrolü atlanır  
   **And** handler'lar doğrudan `HttpContext` claim okumaz — port üzerinden çalışır

8. **Given** referans sorgu/handler (Identity modülünde)  
   **When** `user_scopes` veya eşdeğer kaynak listelenir  
   **Then** sonuç kümesi `ICurrentUser` kapsamına göre filtrelenir (Admin tümünü görür)  
   **And** bu desen Epic 2+ handler'ları için şablon olarak belgelenir

9. **Given** Story 1.2 deferred maddeleri  
   **When** yeni EF migration uygulanır  
   **Then** `user_scopes` tablosunda duplicate satır engellenir (unique indeks: `user_id` + `scope_type` + ilgili değer kolonu)  
   **And** `kkk`, `crew_region`, `project_code` kolonlarında sorgu indeksleri vardır  
   **And** rol–kapsam tipi uyumsuzluğu kayıt sırasında reddedilir (ör. `UstaBasi` + `CrewRegion` scope) — domain veya EF save doğrulaması

10. **Given** Story 1.3 regresyonu  
    **When** `dotnet build src/Workforce.sln` çalıştırılır  
    **Then** exit code **0**  
    **And** `GET /health`, `GET /alive` → HTTP **200**  
    **And** Story 1.3 auth smoke (login/me/logout) geçer

## Tasks / Subtasks

- [x] Authorization policy altyapısı (AC: #1, #2)
  - [x] `WorkforceAuthorizationPolicies` sabitleri (`RoleCodes` ile hizalı)
  - [x] `AddAuthorization` policy kaydı (`InfrastructureModuleRegistration`)
  - [x] 403 ProblemDetails / yetkisiz mesaj middleware veya `IResult` yardımcısı
- [x] Kapsam yetkilendirme portu (AC: #3–#7)
  - [x] `IScopeAuthorizer` Application port
  - [x] `ScopeAuthorizer` Infrastructure implementasyonu (`ICurrentUser` tabanlı)
  - [x] Admin bypass kuralı
- [x] Doğrulama endpoint'leri (AC: #1–#6) — OpenAPI üretim sözleşmesi değil; yalnızca yetkilendirme smoke
  - [x] `GET /api/auth/probe/admin` — `Admin` policy
  - [x] `GET /api/auth/probe/scope` — query: `crewRegion` / `kkk` / `project` (en az biri); `IScopeAuthorizer` kullanır
- [x] Referans handler (AC: #8)
  - [x] Kapsam filtreli minimal query (ör. scoped `user_scopes` listesi veya internal servis)
- [x] EF migration + seed (AC: #9, #3, #5, #6)
  - [x] Unique indeks + sorgu indeksleri migration
  - [x] Rol–kapsam tipi doğrulama
  - [x] Dev seed: `dev.ustabasi@workforce.local` (`UstaBasi`, `Kkk=KKK-01`)
- [x] DI ve endpoint wiring (AC: #1–#8)
  - [x] `AddIdentityModule` — port kaydı (gerekirse)
  - [x] `AuthEndpoints` veya `AuthorizationProbeEndpoints` map
- [x] Doğrulama (AC: #1–#10)
  - [x] `dotnet build` — exit 0
  - [x] Migration + HTTP smoke (rol 403, kapsam 403, admin bypass, 1.3 regresyon)

### Review Findings

- [x] [Review][Patch] Smoke Evidence yanlış formatta — `### Smoke Evidence` (Dev Agent Record altında) gerçek terminal çıktısı eklendi [`1-4-rol-ve-kapsam-yetkilendirme.md`]
- [x] [Review][Patch] Smoke tablosunda Api portu `5515` yazılmış; sabit dev portu `5115` düzeltildi
- [x] [Review][Patch] `POST /api/auth/logout` `RequireAuthorization` geri yüklendi [`AuthEndpoints.cs`]
- [x] [Review][Decision] `/api/auth/probe/*` yalnızca `IsDevelopment()` ortamında map edilir — Development-only uygulandı [`AuthEndpoints.cs`]

## Dev Notes

### Kapsam sınırı

| Bu story'de YAP | Bu story'de YAPMA |
|-----------------|-------------------|
| Rol policy kaydı, 401/403 ayrımı | Admin kullanıcı CRUD API/UI (Story 1.5) |
| `IScopeAuthorizer` + referans handler | Web 403 sayfası C-04 (Story 1.6) |
| EF `user_scopes` indeks/unique migration | Tam case study demo seed (Story 1.8) |
| Minimal ek dev seed (`UstaBasi`+KKK) | OpenAPI'de tanımlı üretim domain endpoint'leri |
| `/api/auth/probe/*` doğrulama uçları | MediatR'ı tüm modüllere yayma (Epic 2+) |
| ProblemDetails 403 gövdesi (UX-DR4 metni) | ASP.NET Identity tam framework |
| Story 1.2 deferred: duplicate scope, indeks, rol–kapsam tipi | `user_scopes` çakışma uyarısı UI (Story 1.5 A-04) |

**Otorite:** `case-study/senaryo.md` > OpenAPI > ER diyagramı > veri sözlüğü > PRD.

### Rol–kapsam eşlemesi

| Rol (`RoleCodes`) | Beklenen `ScopeType` | Senaryo |
|-------------------|----------------------|---------|
| `UstaBasi` | `Kkk` | Head of Master / lokasyon |
| `TeknikOfis` | `CrewRegion` | Bölge tech office |
| `SahaSefi` | `CrewRegion` | Bölge site chief |
| `ProjeMuduru` | `Project` | Proje PM |
| `Admin` | — (bypass) | Demo operasyon (AD-16) |

Kapsam kontrolü JWT claim'lerinden (`kkk`, `crew_region`, `project`) okunur; DB'ye her istekte tekrar sorgu atılmaz (performans). Admin `RoleCode` ile tüm kapsam kontrolleri atlanır.

### Minimal doğrulama seed (Story 1.3 + 1.4)

| E-posta | Rol | Şifre (dev) | Kapsam |
|---------|-----|-------------|--------|
| `dev.admin@workforce.local` | `Admin` | `Workforce.Dev123!` | — |
| `dev.teknik@workforce.local` | `TeknikOfis` | `Workforce.Dev123!` | `CrewRegion=Kuzey` |
| `dev.ustabasi@workforce.local` | `UstaBasi` | `Workforce.Dev123!` | `Kkk=KKK-01` |

Şifre hash'i Story 1.3 ile aynı `IPasswordHasher` / sabit seed kalıbı; plaintext yalnızca dev dokümantasyonu.

### Dizin yapısı (hedef)

```
src/Modules/Identity/
  Workforce.Modules.Identity.Application/
    Abstractions/IScopeAuthorizer.cs
    Authorization/WorkforceAuthorizationPolicies.cs
    ModuleRegistration.cs
  Workforce.Modules.Identity.Infrastructure/
    Authorization/ScopeAuthorizer.cs
    Authorization/ForbiddenResultHelper.cs (veya eşdeğer)
    Endpoints/AuthEndpoints.cs          # probe uçları ekle
    Persistence/Configurations/UserScopeConfiguration.cs
    Migrations/..._ScopeAuthorizationIndexes.cs
    InfrastructureModuleRegistration.cs
src/Workforce.Api/
  Program.cs                            # 403 handler (gerekirse)
```

Endpoint mapping Identity.Infrastructure'da; Api yalnızca `MapWorkforceEndpoints()` çağırır.

### Mimari kararlar

| Karar | Uygulama |
|-------|----------|
| AD-15 Kimlik | Rol policy + kapsam; `ICurrentUser` + `IScopeAuthorizer` |
| AD-16 Admin | Kapsam bypass; probe ve referans handler'da test edilir |
| AD-3 Clean Architecture | `IScopeAuthorizer` Application port; policy/endpoint Infrastructure |
| AD-5 MediatR | Bu story'de **kurulmaz**; referans handler doğrudan servis/endpoint; Epic 2 ilk handler'da MediatR + pipeline behavior bağlanır |
| UX-DR4 | API 403 gövdesi: `"Bu sayfaya erişim yetkiniz yok"` |
| OpenAPI sınırı | `/api/auth/probe/*` doğrulama altyapısı; OpenAPI'ye eklenmez |
| Story 1.2 deferred | Unique indeks, sorgu indeksleri, rol–kapsam tipi bu story'de kapanır |
| Aspire connection | `ConnectionStrings:workforce` — manuel yazılmaz |
| Test politikası | HTTP + DB smoke; Testcontainers deferred (`epic1-integration-tests: open`) |

### Mevcut kod — bugün ne var / ne değişecek

| Dosya | Bugün | 1.4 değişikliği |
|-------|-------|-----------------|
| `InfrastructureModuleRegistration.cs` | `AddAuthorization()` boş | Policy kaydı, `IScopeAuthorizer` DI |
| `AuthEndpoints.cs` | login/me/logout | probe endpoint'leri |
| `ICurrentUser.cs` | claim okuyucu | değişmez veya minimal yardımcı |
| `UserScopeConfiguration.cs` | check constraint | unique + sorgu indeksleri |
| `DevUserSeed.cs` | admin + teknik | `UstaBasi` kullanıcı + KKK scope |
| `ModuleRegistration.cs` (App) | boş | port kaydı (gerekirse) |
| `Program.cs` (Api) | auth middleware | 403 ProblemDetails (gerekirse) |

**Korunacak:** JwtBearer cookie (`workforce_auth`), `MapInboundClaims=false`, Story 1.3 login/me/logout sözleşmesi.

### Cross-story bağımlılıklar

| Story | İlişki |
|-------|--------|
| 1.3 Oturum API | Tamamlandı (`review`); JWT + `ICurrentUser` — bu story bunun üzerine inşa eder |
| 1.2 Kimlik varlıkları | `UserScope`, deferred indeks/duplicate — bu story kapatır |
| 1.5 Admin CRUD | `IScopeAuthorizer` + policy altyapısını kullanır |
| 1.6 Web giriş | 403 sayfası (C-04); API 403 mesajı burada tanımlanır |
| 1.8 Demo seed | Minimal seed burada genişler; tam senaryo seed 1.8'de |
| 2.1 Master import | İlk domain handler; `IScopeAuthorizer` + rol policy kullanır |

### Open questions

- **MediatR zamanlaması:** Bu story referans handler ile deseni kanıtlar; MediatR `IPipelineBehavior` Epic 2.1 veya Composition genişlemesinde eklenir — 1.4 scope'unda paket kurulumu yok.
- **Probe endpoint kalıcılığı:** `/api/auth/probe/*` yalnızca yetkilendirme smoke içindir; production'da kaldırılabilir veya `[Development]` ile sınırlanabilir — implementasyon tercih eder, Verification'da smoke yeterli.
- **403 formatı:** `ProblemDetails` (`type`, `title`, `status`, `detail`) veya düz `{ "message": "..." }` — UX-DR4 metni şart; OpenAPI auth hata şeması yok, tutarlı JSON yeterli.
- **Rol–kapsam tipi doğrulama yeri:** Domain entity factory, EF `SaveChanges` interceptor veya application servis — duplicate unique indeks DB seviyesinde zorunlu; tip eşlemesi application/domain'de.

### References

- [Source: `_bmad-output/planning-artifacts/epics.md` — Story 1.4]
- [Source: `_bmad-output/planning-artifacts/architecture/.../ARCHITECTURE-SPINE.md` — AD-15, AD-5]
- [Source: `_bmad-output/planning-artifacts/architecture/.../.memlog.md` — AD-web-auth, AD-admin-role]
- [Source: `_bmad-output/planning-artifacts/ux/ux-design-workforce-execution-platform.md` — UX-DR4, C-04]
- [Source: `_bmad-output/planning-artifacts/prds/.../prd.md` — FR-1, FR-22b]
- [Source: `_bmad-output/implementation-artifacts/1-3-oturum-acma-api-ve-jwt-politikalari.md` — JWT, ICurrentUser, deferred 1.4]
- [Source: `_bmad-output/implementation-artifacts/1-2-kimlik-varliklari-ve-kapsam-modeli.md` — rol–kapsam eşlemesi, deferred]
- [Source: `_bmad-output/implementation-artifacts/deferred-work.md` — 1.2 → 1.4 maddeleri]
- [Source: `docs/project-context.md` — modül DI, Aspire kuralları]
- [Source: `docs/story-format.md` — story şablonu]

## Local dev önkoşulları

- Docker Desktop çalışır durumda
- Container kontrolü: `src/scripts/aspire-dev.ps1 -Action Status` (`workforce-postgres`, şifre `workforce.1234`, port **5433**)
- Launch profile: **`http`** (`ASPIRE_ALLOW_UNSECURED_TRANSPORT=true`)
- AppHost: `dotnet run --project src/Workforce.AppHost --launch-profile http`
- EF migration: AppHost ayaktayken `aspire-dev.ps1 -Action PrintConnection` veya `verify-story.ps1` connection otomatik set
- Api standalone: port **5115**, `GET /health` ve `GET /alive` → 200
- Auth smoke: `http://localhost:5115/api/auth/login` + probe uçları
- `workforce` dashboard console boş = normal (PostgreSQL DB kaynağı, process değil)

## Verification

**Test politikası:** integration

| Komut | Beklenen |
|-------|----------|
| `dotnet build src/Workforce.sln` | exit 0 |
| `dotnet ef database update --project src/Modules/Identity/Workforce.Modules.Identity.Infrastructure --startup-project src/Workforce.Api` | exit 0 (AppHost postgres ayaktayken; `PrintConnection` veya env) |
| HTTP smoke (`http://localhost:5115`: probe admin/scope, logout 401/204, health, me) | manual: kullanıcı veya agent Smoke Evidence'da kanıtlar |

## Dev Agent Record

### Agent Model Used

Composer

### Debug Log References

- AppHost çalışırken tam solution build Web DLL kilidi nedeniyle başarısız; `Workforce.Api` ve Identity modülleri ayrı build exit 0.
- `AuthService.LoginAsync`: `ToLowerInvariant()` EF çeviri hatası düzeltildi (`ToLower()`).

### Completion Notes List

- Rol policy'leri `RoleCodes.All` üzerinden `RequireClaim(AuthClaimTypes.Role, role)` ile kayıtlı.
- `WorkforceAuthorizationMiddlewareResultHandler` rol ihlallerinde 403 ProblemDetails (UX-DR4); `ForbiddenResultHelper` kapsam probe için.
- `IScopeAuthorizer` + `ScopeAuthorizer`: Admin bypass, JWT claim tabanlı kapsam kontrolü.
- `IUserScopeQueryService` + `GET /api/auth/probe/user-scopes`: Epic 2+ referans desen — `ICurrentUser` kapsamına göre filtre.
- Migration `ScopeAuthorizationIndexes`: unique + sorgu indeksleri, UstaBasi seed.
- `UserScopeRoleValidator` + `WorkforceDbContext.SaveChanges`: rol–kapsam tipi doğrulaması.
- Review patch: logout `RequireAuthorization`; probe uçları `IsDevelopment()` guard.

### Smoke Evidence

```
dotnet build src/Workforce.Api -> exit 0 (2026-07-06 review patch)
GET http://localhost:5115/health -> 200
GET http://localhost:5115/alive -> 200
GET /api/auth/probe/admin anon -> 401
GET /api/auth/probe/admin TeknikOfis -> 403
GET /api/auth/probe/admin Admin -> 200
GET /api/auth/probe/scope?crewRegion=Guney TeknikOfis -> 403
GET /api/auth/probe/scope?crewRegion=Kuzey TeknikOfis -> 200
GET /api/auth/probe/scope?kkk=KKK-02 UstaBasi -> 403
GET /api/auth/probe/scope?kkk=KKK-01 UstaBasi -> 200
GET /api/auth/probe/user-scopes TeknikOfis count -> 1
GET /api/auth/probe/user-scopes Admin count -> 2
POST /api/auth/logout anon -> 401
POST /api/auth/logout auth -> 204
GET /api/auth/me auth -> 200
```

### File List

- `src/Modules/Identity/Workforce.Modules.Identity.Application/Authorization/WorkforceAuthorizationPolicies.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/IScopeAuthorizer.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/ScopeAuthorizationException.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Application/Abstractions/IUserScopeQueryService.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Validation/UserScopeRoleValidator.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Authorization/ScopeAuthorizer.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Authorization/ForbiddenResultHelper.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Authorization/WorkforceAuthorizationMiddlewareResultHandler.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Authorization/UserScopeQueryService.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/InfrastructureModuleRegistration.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Endpoints/AuthEndpoints.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/WorkforceDbContext.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserScopeConfiguration.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserConfiguration.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Seed/DevUserSeed.cs` (güncellendi)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Auth/AuthService.cs` (güncellendi — EF login sorgusu)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706173318_ScopeAuthorizationIndexes.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706173318_ScopeAuthorizationIndexes.Designer.cs` (yeni)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/WorkforceDbContextModelSnapshot.cs` (güncellendi)

## Change Log

| Tarih | Değişiklik |
|-------|------------|
| 2026-07-06 | Story create-story workflow ile oluşturuldu — ready-for-dev |
| 2026-07-06 | Rol/kapsam yetkilendirme implementasyonu — review |
| 2026-07-06 | Code review patch: logout auth, probe Development-only, Smoke Evidence — done |
