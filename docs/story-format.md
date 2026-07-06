# Story dosyası formatı (Paket D)

`bmad-create-story` ve story güncellemeleri bu şablonu izler. Amaç: executable spec; şişkin Dev Notes veya kod şablonu yok.

---

## Zorunlu bölümler (sıra)

1. Frontmatter (varsa): `baseline_commit`
2. `# Story X.Y: Başlık`
3. `Status:` backlog | ready-for-dev | in-progress | review | done | blocked
4. `## Story` — As a / I want / so that (3 satır)
5. `## Acceptance Criteria` — numaralı, Given/When/Then, ölçülebilir Then
6. `## Tasks / Subtasks` — `[ ]` / `[x]`, AC referansı; üst task `[x]` ise tüm alt maddeler tamamlanmış olmalı
7. `## Dev Notes` — kısa; aşağıdaki alt başlıklar
8. `## Local dev önkoşulları`
9. `## Verification` — Test politikası + tablo
10. `## Dev Agent Record` — implementasyon sonrası dolar
11. `## Change Log`

## Dev Notes — izin verilen alt başlıklar

| Alt başlık | İçerik |
|------------|--------|
| Kapsam sınırı | YAP / YAPMA tablosu |
| Dizin yapısı | Kısa ağaç (path listesi, kod yok) |
| Mimari kararlar | Tablo; spine/epic referansı |
| Cross-story bağımlılıklar | Tablo |
| Open questions | Belirsizlikler; agent durmak yerine yazar |

## Dev Notes — yasaklar

- 50+ satır kod şablonu veya Program.cs kopyası
- Epic şablonunun kör kopyası
- Doğrulanamayan AC (“görünür”, “uygun” tek başına)

## Verification kuralları

- `**Test politikası:**` yok | unit | integration | e2e
- Tablo: en az bir otomatik satır (`exit 0` vb.)
- Manuel adımlar: `manual:` ile Beklenen sütununda
- Aspire dashboard: kaynak adları AC ile aynı (postgres, redis, rabbitmq, workforce-api, workforce-worker, workforce-web)

## Aspire notu (dashboard testi)

`workforce` AppHost'ta **PostgreSQL veritabanı** adıdır (`AddDatabase("workforce")`). Process değildir; **Console Logs'ta boş olması normal**. Loglar: workforce-api, workforce-worker, workforce-web. postgres için health: `postgres_check Healthy`.

**Sabit yerel dev:** Container adları `workforce-postgres`, `workforce-redis`, `workforce-rabbitmq`; şifre `workforce.1234`; postgres host port **5433**. Kontrol: `src/scripts/aspire-dev.ps1 -Action Status`.

**DB/EF story Verification:** `dotnet ef` satırlarından önce AppHost ayaktayken `aspire-dev.ps1 -Action PrintConnection` ile connection alınır; `verify-story.ps1` bunu otomatik set eder.

## Referanslar

- Mimari memlog: `_bmad-output/planning-artifacts/architecture/**/.memlog.md`
- Spine: `ARCHITECTURE-SPINE.md`
- Agent bağlamı: `docs/project-context.md`
