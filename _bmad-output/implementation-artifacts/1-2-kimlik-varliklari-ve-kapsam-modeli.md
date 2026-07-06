---
baseline_commit: b4429cbb35a9642874d9958031043ad0bc373e3d
---

# Story 1.2: Kimlik Varlıkları ve Kapsam Modeli

Status: done

## Story

As a sistem,
I want kullanıcı, rol ve KKK/bölge/proje kapsam varlıklarını saklamak,
so that senaryo Authentication eşlemesi (FR-1) veri modelinde temsil edilir.

## Acceptance Criteria

1. **Given** Story 1.1 iskeleti ve Aspire `workforce` veritabanı referansı mevcut  
   **When** Identity Domain katmanı incelenir  
   **Then** `Role`, `User`, `UserScope` entity'leri ve `ScopeType` enum'u (`Kkk`, `CrewRegion`, `Project`) vardır  
   **And** rol kodları OpenAPI ile uyumludur: `TeknikOfis`, `UstaBasi`, `SahaSefi`, `ProjeMuduru`, `Admin` (AD-16)

2. **Given** EF Core 9 + Npgsql yapılandırılmış  
   **When** `WorkforceDbContext` ve entity configuration'lar tanımlanır  
   **Then** PostgreSQL tablo adları snake_case'tir: `roles`, `users`, `user_scopes`  
   **And** `users.role_code` → `roles.code` FK vardır  
   **And** `user_scopes` satırında tam olarak bir kapsam değeri doludur (kkk XOR crew_region XOR project_code)  
   **And** `user_scopes.kkk` / `project_code` master tablolara FK constraint **yoktur** (MasterData Story 2.x)

3. **Given** ilk migration oluşturulmuş  
   **When** `dotnet ef database update` çalıştırılır (Aspire postgres ayaktayken)  
   **Then** `workforce` veritabanında `roles`, `users`, `user_scopes` ve `__EFMigrationsHistory` tabloları oluşur  
   **And** `roles` tablosunda 5 referans satırı vardır (Teknik Ofis, Usta Başı, Saha Şefi, Proje Müdürü, Admin)  
   **And** ER diyagramı ve [`veri-sozlugu.md`](../../case-study/veri-modeli/veri-sozlugu.md) ile uyumludur

4. **Given** `AddIdentityInfrastructure` güncellenmiş  
   **When** Api veya Worker DI kaydı yapılır  
   **Then** `WorkforceDbContext` `ConnectionStrings:workforce` ile Npgsql üzerinden kayıtlıdır (Aspire `WithReference` enjeksiyonu; manuel `appsettings` connection string yazılmaz)  
   **And** kayıt `Workforce.Composition.AddWorkforceModules()` zinciri üzerinden gelir; `Program.cs`'de iş kuralı veya doğrudan `AddDbContext` yoktur

5. **Given** Story 1.1 regresyonu  
   **When** `dotnet build src/Workforce.sln` çalıştırılır  
   **Then** exit code 0  
   **And** Api Development ortamında `GET /health` ve `GET /alive` → HTTP 200 (port 5115 standalone veya AppHost üzerinden)

## Tasks / Subtasks

- [x] Domain entity ve sabitler (AC: #1)
  - [x] `Role`, `User`, `UserScope`, `ScopeType`
  - [x] `RoleCodes` sabitleri (OpenAPI enum ile aynı)
- [x] EF Core altyapısı (AC: #2, #3)
  - [x] `WorkforceDbContext` + `IEntityTypeConfiguration` sınıfları
  - [x] `IDesignTimeDbContextFactory` (migration design-time)
  - [x] İlk migration + `roles` referans verisi (HasData)
- [x] DI kaydı (AC: #4)
  - [x] `AddIdentityInfrastructure(IServiceCollection, IConfiguration)` — Npgsql `AddDbContext`
  - [x] `DependencyInjection.AddWorkforceModules` imza güncellemesi
- [x] NuGet paketleri (AC: #2)
  - [x] Infrastructure: `Microsoft.EntityFrameworkCore`, `Npgsql.EntityFrameworkCore.PostgreSQL` **9.0.x**
  - [x] Api: `Microsoft.EntityFrameworkCore.Design` (PrivateAssets; migration startup)
- [x] Doğrulama (AC: #3, #5)
  - [x] `dotnet build src/Workforce.sln` — exit 0
  - [x] AppHost postgres ayaktayken `dotnet ef database update`
  - [x] Tablo varlığı kanıtı (Smoke Evidence)

### Review Findings

- [x] [Review][Patch] `user_scopes` check constraint boş string kabul ediyor — `length(trim(...)) > 0` eklendi [`UserScopeConfiguration.cs:12-18`]
- [x] [Review][Patch] Design-time factory yalnızca env var okuyor — Api appsettings + env + `--connection` arg desteği [`WorkforceDbContextFactory.cs`]
- [x] [Review][Patch] `AddIdentityInfrastructure` connection string null guard yok — boş/whitespace guard eklendi (null Aspire için korundu) [`InfrastructureModuleRegistration.cs:14-15`]
- [x] [Review][Patch] `users.email` boş string (`''`) kabul edilebilir — `ck_users_email_nonempty` constraint eklendi [`UserConfiguration.cs:11-13`]
- [x] [Review][Defer] Email case-insensitive unique index (`citext` / `lower(email)`) — Story 1.3 login normalizasyonu [`UserConfiguration.cs:23-24`] — deferred, Story 1.3 kapsamı
- [x] [Review][Defer] `user_scopes` duplicate satır engeli yok — Story 1.4 yetkilendirme sorguları [`UserScopeConfiguration.cs`] — deferred, Story 1.4 kapsamı
- [x] [Review][Defer] Rol–kapsam tipi eşlemesi (ör. UstaBaşı→Kkk) şema seviyesinde yok — Story 1.4 [`UserScope.cs`] — deferred, Story 1.4 kapsamı
- [x] [Review][Defer] `user_scopes` kapsam kolonlarında sorgu indeksi yok — Story 1.4 performans [`UserScopeConfiguration.cs`] — deferred, Story 1.4 kapsamı
- [x] [Review][Defer] `scope_type` check constraint'te magic integer (0/1/2) — enum sırası değişirse sessiz kırılma [`UserScopeConfiguration.cs:15-17`] — deferred, düşük olasılık

## Dev Notes

### Kapsam sınırı

| Bu story'de YAP | Bu story'de YAPMA |
|-----------------|-------------------|
| Domain entity + EF config + ilk migration | JWT, `POST /api/auth/login` (Story 1.3) |
| `WorkforceDbContext` + Npgsql DI (`workforce` connection) | `ICurrentUser`, authorization policy (Story 1.3–1.4) |
| `roles` referans satırları (5 rol, HasData) | Demo kullanıcı / kapsam seed (Story 1.8) |
| `RoleCodes` sabitleri | `password_hash`, ASP.NET Identity tam entegrasyonu (Story 1.3) |
| `IDesignTimeDbContextFactory` | MediatR handler, repository implementasyonu (Story 1.3+) |
| Api/Worker health regresyonu | `Locations` / `Projects` master tabloları ve FK constraint (Story 2.x) |
| | `Database.Migrate()` Api startup'ta otomatik (manuel `dotnet ef` tercih) |

**Otorite:** `case-study/senaryo.md` > OpenAPI > ER diyagramı > veri sözlüğü > PRD.

### Dizin yapısı (hedef)

```
src/Modules/Identity/
  Workforce.Modules.Identity.Domain/
    Entities/Role.cs, User.cs, UserScope.cs
    Enums/ScopeType.cs
    Constants/RoleCodes.cs
  Workforce.Modules.Identity.Infrastructure/
    Persistence/WorkforceDbContext.cs
    Persistence/WorkforceDbContextFactory.cs
    Persistence/Configurations/
    Migrations/
    InfrastructureModuleRegistration.cs
src/Workforce.Composition/DependencyInjection.cs
src/Workforce.Api/Workforce.Api.csproj   # EF Design paketi (startup)
```

### Mimari kararlar

| Karar | Uygulama |
|-------|----------|
| AD-3 Clean Architecture | Entity Domain'de; EF mapping Infrastructure'da; handler yok |
| AD-9 PostgreSQL tek şema | `WorkforceDbContext` Identity.Infrastructure'da başlar; ileriki modüller aynı context'e configuration ekler |
| AD-15 Kimlik | JWT/`ICurrentUser` bu story'de yok; yalnızca veri modeli |
| AD-16 Admin rolü | `roles` tablosunda beşinci satır; senaryo rolü değil, demo operasyonu için |
| OpenAPI `CurrentUser.role` | Kod: `TeknikOfis`, `UstaBasi`, `SahaSefi`, `ProjeMuduru`, `Admin` |
| Aspire connection | `GetConnectionString("workforce")` — AppHost `AddDatabase("workforce")` |
| EF paketleri | `Microsoft.EntityFrameworkCore` + `Npgsql.EntityFrameworkCore.PostgreSQL` **9.0.x** (.NET 9) |

### Entity özeti (ER uyumu)

| Tablo | Alanlar |
|-------|---------|
| `roles` | `code` PK (string), `name` |
| `users` | `id` PK (uuid), `email` (unique), `role_code` FK |
| `user_scopes` | `id` PK (uuid), `user_id` FK, `scope_type` (enum), `kkk`, `crew_region`, `project_code` — tip başına tek dolu kolon |

**Kapsam eşlemesi (senaryo):** Usta Başı → `Kkk`; Teknik Ofis → `CrewRegion`; PM → `Project`; Saha Şefi → bölge kapsamı (`CrewRegion`).

### Cross-story bağımlılıklar

| Story | Bu story'den ne alır |
|-------|---------------------|
| 1.1 Aspire iskelet | Tamamlandı (`review`); Composition, `workforce` DB referansı |
| 1.3 Login API | `User` entity, `WorkforceDbContext`, `roles` referans verisi |
| 1.4 Yetkilendirme | `UserScope` modeli, kapsam sorguları |
| 1.5 Admin kullanıcı CRUD | Tablolar + DbContext |
| 1.8 Demo seed | Migration + `roles`; kullanıcı/kapsam insert |

### Open questions

- **DbContext adı:** `WorkforceDbContext` (tercih, AD-9 tek şema) — Identity.Infrastructure'da; MasterData Story 2.x aynı context'e `DbSet` ekler.
- **Otomatik migrate:** Dev ortamında Api startup `Migrate()` eklenebilir; bu story Verification'da **manuel** `dotnet ef database update` kullanır.
- **password_hash:** Story 1.3'e bırakıldı; `users` tablosunda bu story'de yok.
- **Story 1.1 review:** Implementasyon öncesi `dotnet build` + health regresyonu yeterli; 1.1 `done` olmadan 1.2 dev başlatılabilir.

### References

- [Source: `_bmad-output/planning-artifacts/epics.md` — Story 1.2]
- [Source: `_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md` — Users/Roles/UserScopes]
- [Source: `_bmad-output/planning-artifacts/openapi/workforce-api.yaml` — CurrentUser.role enum]
- [Source: `_bmad-output/planning-artifacts/architecture/.../ARCHITECTURE-SPINE.md` — AD-3, AD-9, AD-15, AD-16]
- [Source: `case-study/veri-modeli/veri-sozlugu.md` — Kimlik tabloları]
- [Source: `_bmad-output/implementation-artifacts/1-1-aspire-solution-ve-modul-iskeleti.md` — Composition, connection adları]
- [Source: `docs/project-context.md` — modül DI, Aspire kuralları]
- [Source: Npgsql EF Core — `AddDbContext` + `UseNpgsql(connectionString)` (/npgsql/efcore.pg)]

## Local dev önkoşulları

- Docker Desktop çalışır durumda
- Container kontrolü: `src/scripts/aspire-dev.ps1 -Action Status` (`workforce-postgres`, şifre `workforce.1234`, port **5433**)
- Launch profile: **`http`** (`ASPIRE_ALLOW_UNSECURED_TRANSPORT=true`)
- AppHost: `dotnet run --project src/Workforce.AppHost --launch-profile http`
- EF migration: AppHost ayaktayken `verify-story.ps1` connection'ı otomatik set eder; elle: `aspire-dev.ps1 -Action PrintConnection`
- Api standalone health: port **5115**, `GET /health` ve `GET /alive` → 200
- `workforce` dashboard console boş = normal (PostgreSQL DB kaynağı, process değil)

## Verification

**Test politikası:** yok

| Komut | Beklenen |
|-------|----------|
| `dotnet build src/Workforce.sln` | exit 0 |
| `dotnet ef database update --project src/Modules/Identity/Workforce.Modules.Identity.Infrastructure --startup-project src/Workforce.Api` | exit 0 (AppHost postgres ayaktayken) |
| `dotnet ef migrations list --project src/Modules/Identity/Workforce.Modules.Identity.Infrastructure --startup-project src/Workforce.Api` | manual: en az bir Applied migration; Smoke Evidence'da kanıtlanır |

Migration ve tablo doğrulaması implementasyon sonrası Smoke Evidence'da gerçek terminal çıktısı ile belgelenir.

## Dev Agent Record

### Agent Model Used

Composer

### Debug Log References

- Build ilk denemede Workforce.Worker (PID 4276) dosya kilidi — process durduruldu, build exit 0
- Migration: AppHost postgres `127.0.0.1:48222`; `dotnet ef database update --connection` ile uygulandı
- Test politikası `yok` — unit/integration test projesi eklenmedi (story gereği)

### Completion Notes List

- Identity Domain: `Role`, `User`, `UserScope`, `ScopeType`, `RoleCodes`
- `WorkforceDbContext` + snake_case tablolar (`roles`, `users`, `user_scopes`)
- `user_scopes` check constraint: kapsam tipine göre tek kolon dolu
- `roles` HasData: 5 referans satırı (OpenAPI enum uyumlu)
- `AddIdentityInfrastructure(IConfiguration)` → Composition zinciri
- Migration `20260706130455_InitialIdentity` uygulandı; 5 rol doğrulandı

### File List

- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Constants/RoleCodes.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Enums/ScopeType.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Entities/Role.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Entities/User.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Domain/Entities/UserScope.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Workforce.Modules.Identity.Infrastructure.csproj` (modified)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/InfrastructureModuleRegistration.cs` (modified)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/WorkforceDbContext.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/WorkforceDbContextFactory.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/RoleConfiguration.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserConfiguration.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Persistence/Configurations/UserScopeConfiguration.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706130455_InitialIdentity.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/20260706130455_InitialIdentity.Designer.cs` (new)
- `src/Modules/Identity/Workforce.Modules.Identity.Infrastructure/Migrations/WorkforceDbContextModelSnapshot.cs` (new)
- `src/Workforce.Api/Workforce.Api.csproj` (modified)
- `src/Workforce.Composition/DependencyInjection.cs` (modified)
- `src/Workforce.AppHost/Program.cs` (modified — persistent + sabit ad/şifre)
- `src/Workforce.AppHost/appsettings.Development.json` (modified — Parameters)

### Smoke Evidence

```
> dotnet build src/Workforce.sln
Oluşturma başarılı oldu.
    0 Uyarı
    0 Hata
(exit code 0)

> dotnet ef database update --project src/Modules/Identity/Workforce.Modules.Identity.Infrastructure --startup-project src/Workforce.Api --connection "<aspire-postgres>"
Applying migration '20260706130455_InitialIdentity'.
Done.
(exit code 0)

> dotnet ef migrations list ...
20260706130455_InitialIdentity
(exit code 0)

> docker exec ... psql -d workforce -c "\dt"
 public | roles
 public | users
 public | user_scopes
 public | __EFMigrationsHistory

> SELECT code, name FROM roles;
 Admin | Admin
 ProjeMuduru | Proje Müdürü
 SahaSefi | Saha Şefi
 TeknikOfis | Teknik Ofis
 UstaBasi | Usta Başı
(5 rows)

> Invoke-WebRequest http://localhost:5115/health
StatusCode: 200
> Invoke-WebRequest http://localhost:5115/alive
StatusCode: 200

--- 2026-07-06 kullanıcı + agent doğrulama ---
> dotnet ef database update (ConnectionStrings__workforce env ile)
Applying migration '20260706130455_InitialIdentity'.
Done.

> dotnet ef migrations list
20260706130455_InitialIdentity

> \dt (postgres-f4d010c6 / workforce)
roles, users, user_scopes, __EFMigrationsHistory

> 5 rol satırı (OpenAPI uyumlu) — doğrulandı

> \d users — FK users.role_code → roles.code; ck_users_email_nonempty
> \d user_scopes — ck_user_scopes_single_value (trim/length); kkk/project_code master FK yok

> boş email INSERT → ck_users_email_nonempty ihlali (beklenen)

> curl /health /alive / → 200, "Workforce API"

> run-story-gates.ps1 -Gate review → PASS (build + ef update)
> AppHost infra: workforce-postgres/redis/rabbitmq, şifre workforce.1234, pgAdmin port 5433
```

## Change Log

| Tarih | Değişiklik |
|-------|------------|
| 2026-07-06 | Story create-story workflow ile oluşturuldu — ready-for-dev |
| 2026-07-06 | AppHost: sabit container adları, workforce.1234 şifreleri, persistent volume; review gate PASS → done |
