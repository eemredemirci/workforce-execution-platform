---
project_name: Workforce Execution Platform
date: 2026-07-06
sections_completed:
  - technology_stack
  - architecture
  - local_dev
  - implementation_rules
  - story_workflow
  - authority
---

# Project Context for AI Agents

_Kod yazan tüm agent'lar için. Belirsizlikte önce bu dosyayı oku; spine/story ile çelişirse story sprint kapsamına göre hareket et, spine'a aykırı kalıcı infra ekleme._

**Geliştirici profili:** Visual Studio / `dotnet run` / docker compose bilir; Aspire öğreniyor. Infra değişikliği önce onay.

---

## Technology Stack & Versions

| Bileşen | Sürüm / not |
|---------|-------------|
| .NET | **9.0** (makine SDK; spine hedefi .NET 10) |
| Aspire | **9.0.0** — AppHost.Sdk, Hosting.PostgreSQL/Redis/RabbitMQ |
| API / Worker / Web | `net9.0`, `Workforce.ServiceDefaults` |
| DB | PostgreSQL 17 (Aspire container) |
| Cache | Redis 7 |
| Queue | RabbitMQ 4 |
| Mobil | `src/Workforce.Mobile/` — Gradle, solution dışı |
| OpenAPI sözleşme | `_bmad-output/planning-artifacts/openapi/workforce-api.yaml` |

---

## Mimari (modüler monolit)

- **Tek deploy birimi** — mikroservis bölme yok (AD-1).
- **İş mantığı** `src/Modules/{Module}/` altında: Domain → Application → Infrastructure.
- **Host'lar ince kabuk:** `Workforce.Api` (HTTP), `Workforce.Worker` (arka plan), `Workforce.Web` (Razor). Controller/Program'da iş kuralı yazma.
- **Kompozisyon kökü:** `Workforce.Composition` → `AddWorkforceModules()`. Yeni modül davranışı modülün `ModuleRegistration` / `InfrastructureModuleRegistration` metotlarına eklenir; Api'ye dağınık referans ekleme.
- **Modüller arası:** Application port + domain event/outbox (ileriki story'ler). Modüller arası doğrudan Infrastructure referansı yasak.
- **Connection string adları (AppHost):** `workforce`, `redis`, `rabbitmq` — manuel `appsettings` connection string yazma; Aspire `WithReference` enjekte eder.

Modül listesi: Identity, MasterData, Planning, Field, Fact, Overtime, Approval, Reporting, Notification.

---

## Local dev (Aspire)

- **Orchestrator:** `src/Workforce.AppHost` — startup project, profil **`http`** (`ASPIRE_ALLOW_UNSECURED_TRANSPORT=true`).
- **Yardımcı script:** `src/scripts/aspire-dev.ps1` — build/smoke/migration öncesi **`-Action Preflight`**; ayrıca `Status`, `PrintConnection`, `PrintUrls`, `CleanOrphans`, `Start`, `Stop`.
- **Container:** `workforce-postgres`, `workforce-redis`, `workforce-rabbitmq` — `Persistent` + volume; agent onayı olmadan ad/port/şifre değiştirmez.
- **Host portları (hedef):** postgres **5433**, redis **6379**, rabbitmq **5672**.
- **Process URL (AppHost `http` profili — sabit):** workforce-api **http://localhost:5115**, workforce-web **http://localhost:5194**, dashboard **http://localhost:15043** (`aspire-dev.ps1 -Action PrintUrls`).
- **Dev şifre:** `workforce.1234` (yalnızca local; postgres user `postgres`, rabbitmq user `workforce`).
- **Connection string (EF / psql):** `aspire-dev.ps1 -Action PrintConnection` veya Host `127.0.0.1`, port `5433`, DB `workforce`.
- **Eski artık container'lar:** rastgele `postgres-xxxxxx` adları — `aspire-dev.ps1 -Action CleanOrphans`.
- **AppHost zaten çalışıyorsa** ikinci `dotnet run` yapma; Preflight **API UP** ise mevcut URL ile smoke yap.
- **Process (Project):** workforce-api, workforce-worker, workforce-web.
- **Dashboard:** `workforce` console boş = normal (PostgreSQL DB kaynağı, process değil).
- **Docker Desktop** açık olmalı.
- Story kapsamı dışında `docker-compose` veya AppHost dışı orchestration — kullanıcı onayı olmadan yapma.

---

## Implementation rules

- Yeni .NET kodu yalnızca `src/` altında.
- Kod yorumları **Türkçe** (iş kuralı veya teknik detay).
- PowerShell script'lerde `;` kullan (`&&` değil).
- Mevcut naming: `Workforce.Modules.{Name}.{Layer}`, PascalCase modül adları.
- `dotnet build src/Workforce.sln` — değişiklik sonrası doğrula.
- Story **bitmiş sayılmaz** yalnızca build ile; `validate-story` + `verify-story` + Smoke Evidence + bağımsız `bmad-code-review` tamamlanmadan `done`.
- Windows BMAD: `python3` yoksa `src/scripts/resolve-bmad-customization.ps1` veya `_bmad/scripts/python3.cmd`.
- Kullanıcı şikayetine tepkiyle altyapıyı kökten değiştirme — önce etkisini yaz, onay bekle.
- Otorite sırası: `case-study/senaryo.md` > mail > `case-study/veri-modeli/veri-sozlugu.md` > PRD.

---

## Story & BMAD workflow

- Planlama artefaktları: `_bmad-output/planning-artifacts/`
- Story dosyaları: `_bmad-output/implementation-artifacts/{story-key}.md`
- Sprint durumu: `_bmad-output/implementation-artifacts/sprint-status.yaml`
- Skill zinciri: `bmad-create-story` → `bmad-dev-story` → **`bmad-code-review` (ayrı chat/model)**
- Teslim döngüsü (senin rehberin): **`docs/story-delivery-loop.md`**
- Çözüm tekniği (script, hook, TOML): `docs/ai-cozum-altyapisi.md`
- Story geliştirirken epic şablonunu kör kopyalama; Verification, Local dev önkoşulları, Test politikası doldur.
- `docs/AI_ile_iş_Yürütme_Sorunları.md` — bilinen AI süreç sorunları ve çözüm paketleri.

---

## Doğrulama script'leri (ne güvenir, ne güvenilmez)

| Araç | Güvenir | Güvenilmez |
|------|---------|------------|
| `src/scripts/aspire-dev.ps1` | Container durumu, EF connection string | AppHost UI |
| `src/scripts/verify-story.ps1` | Verification tablosundaki komutların exit code / sayısal çıktısı | Review kalitesi, AppHost UI, agent dürüstlüğü |
| `src/scripts/validate-story.ps1` | Verification şablonu, Smoke Evidence varlığı, Status uyumu | İş mantığı doğruluğu |
| İnsan + ayrı review chat | Demo kabul, mimari sapma | — |

Story **bitmiş sayılmaz** yalnızca `dotnet build` ile; `validate-story` + `verify-story` + Smoke Evidence + bağımsız `bmad-code-review` tamamlanmadan `done`.

---

## Dokunulmaz / dikkat

- `case-study/`, `_bmad-output/` planlama içeriğini story gereği dışında değiştirme.
- `bin/`, `obj/` commit etme.
- OpenAPI implementasyonu ilgili story'de yoksa endpoint icat etme.

---

## Test yol haritası (ileride)

- Story 1.1–1.2: **Test politikası yok** — build + smoke + manuel AppHost yeterli.
- Story 1.3+ (login/JWT): API integration testleri değerlendirilir.
- Epic 2+: Testcontainers (PostgreSQL) ile EF repository testleri — `sprint-status.yaml` action item `epic1-integration-tests`.
