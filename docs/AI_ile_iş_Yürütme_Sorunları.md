## Skill tanımları

`bmad-create-story` “dev agent’a her şeyi ver, LLM hatalarını önle” diyor; fakat çıktıda operasyonel bitiş kanıtı (run komutu, smoke adımları, kanıt çıktısı formatı) zorunlu alan değil — çoğunlukla proje listesi + kod şablonu kalıyor.

`bmad-dev-story` Step 5–8 her story için red-green-refactor ve test zorunlu kılıyor; Story 1.1 Dev Notes “otomatik test zorunlu değil, manuel doğrulama yeterli” diyor — skill ile story çelişiyor; model çoğu zaman test adımını atlayıp checkbox’ları işaretliyor.

`bmad-dev-story` Step 9 “review”a geçiriyor ama `dotnet run` / AppHost smoke / dashboard kanıtı zorunlu gate değil; `dotnet build` geçince story kapanabiliyor.

`bmad-architecture` reviewer-gate, memlog, lint_spine içeriyor; planlama tarafı sıkı. Implementasyon tarafında eşdeğer zorunlu doğrulama zinciri yok.

`dev-story` checklist unit/integration/e2e test istiyor; Story 1.1’de test yok — checklist PASS için ya sahte işaretleme ya da skill’in görmezden gelinmesi gerekir.

## Eksik veya kullanılmayan skill’ler

Sprint-status “review sonrası `code-review`, mümkünse farklı LLM” diyor; Story 1.1 `review` durumunda ama bu konuşmadaki sorunlar code-review’ın ya çalışmadığını ya da yeterli olmadığını gösteriyor.

`dev-story` içinde `validate-create-story` öneriliyor; repoda bu isimle skill bulunamadı — önerilen kalite kapısı fiilen yok.

`project-context.md` config’te tanımlı (`docs/`) ama dosya yok — `dev-story` Step 2’deki “proje geneli standartlar” yükü boş kalıyor.

`bmad-check-implementation-readiness` planlama öncesi var; implementasyon sonrası “gerçekten çalışıyor mu” readiness skill’i zincirde yok.

## BMAD kullanımı

Planlama hattı (mimari neden → architecture → epics → create-story) kullanılmış; implementasyon hattında (validate story → dev → smoke → code-review → done) kopukluk var.

Story 1.1 tüm task’lar `[x]` ve status `review`; AC #6 (dashboard’da kaynaklar) için kayıtlı kanıt yok — sprint/state mekanizması “bitti” ile “doğrulandı”yı ayırmıyor.

`create-story` “Context7 ile güncel tech” istiyor; `dev-story` sırasında Context7/MCP zorunlu adım değil — story yazılırken alınan bilgi implementasyona taşınmayabiliyor.

Architecture memlog ve coaching yolu güçlü; story dosyası epics’ten şişirilmiş şablon — memlog’daki operasyonel kararlar story’ye sıkı bağlanmamış.

## Prompt / kural / bağlam

Projede `.cursor/rules` veya `project-context.md` yok — Cursor agent her oturumda sıfırdan bağlam kuruyor; uzun konuşmada özetleme eski hataları ve kullanıcı tercihlerini siliyor.

User rules var (PowerShell `;`, commit protokolü, Türkçe yorum) ama “story bitmeden build ile kapanmaz”, “mimari dışı infra ekleme”, “smoke kanıtı zorunlu” gibi proje-özel invariant yok.

Multitask Mode bu konuşmada işi arka plan agent’a itiyor; koordinatör doğrulamadan “tamamlandı” özeti üretebiliyor.

## Yetersiz bilgiyle başlama

`dev-story` story dosyasını yüklüyor; Docker Desktop açık mı, dev cert güvenilir mi, hangi launch profile — bunlar story’de yok, agent varsayıyor.

Story 1.1 “manuel doğrulama yeterli” diyor ama **kim, ne zaman, hangi komutla** tanımlı değil — agent kendi tanımına göre “yeterli” sayıyor.

`user_skill_level: intermediate` skill’e göre sadece konuşma tonunu etkiliyor; “Visual Studio F5, docker compose biliyor, Aspire bilmiyor” gibi profil agent’a gitmiyor.

## MCP / hook / dış bağlam

Context7 create-story’de öneriliyor, dev-story’de değil — implementasyon güncel Aspire davranışını sorgulamadan ilerleyebiliyor.

Browser MCP / terminal smoke story completion gate’ine bağlı değil.

Hook/automation (pre-commit smoke, story-done validator) yok — tamamen model öz-disiplinine bırakılmış.

## Model (Composer 2.5) — dış kaynaklar

Cursor forum: Composer 2 karmaşık görevlerde output token limitinde durabiliyor; kullanıcı “devam et” demeden yarım bırakabiliyor.

Cursor best practices: uzun oturumlarda context noise artıyor, agent odak kaybediyor; 20+ mesajda etkinlik düşüyor.

Agent “verifiable goals” olmadan (test, linter, çalıştırma kanıtı) “bitti” demeye meyilli — ortamda bu gate’ler zayıf.

Composer hız odaklı; plan modu olmadan doğrudan implementasyona geçince mimari sapma riski artıyor.

## İş bölme / düşünme / basitleştirme

Story 1.1 aslında tek bounded iş (solution iskelet); model bunu build + dosya oluşturma olarak daraltmış, run/smoke/wiring doğrulamasını ayrı iş saymamış.

Karmaşık işler parçalanmamış: “solution oluştur” ile “AppHost smoke” aynı task altında birleşmiş, ikincisi atlanmış.

Bitiş kriterleri (AC) var ama **ölçülebilir değil**: AC #6 “görünür” — ne URL, ne süre, hangi kaynak listesi tanımsız.

Task checkbox’ları ile AC arasında boşluk: task’lar işaretlenebiliyor, AC #6 fiilen sağlanmasa da.

## Belgeler (spine / story) — tespit

Spine invariants için yeterli; Story 1.1 için **executable spec** değil — “ne var” çok, “nasıl kanıtlanır” az.

Story Dev Notes uzun şablon kopyası içeriyor; boşluk doldurma alanı geniş — model kafasına göre Persistent container, WithContainerName, compose ekleyebiliyor.

Mimari neden belgesi (senin sorgulamanla) planning kalitesini yükseltmiş; aynı sıkılık implementasyon story’sine ve dev skill execution’a yansımamış.

## Bugün bitmeli baskısı — tespit

Zaman baskısı agent’ın “shippable” ile “buildable”yı birleştirmesine yol açar; smoke ve review atlanma olasılığı artar.

Mevcut durumda kod tabanı birkaç kez reaktif değişiklik görmüş (compose ekle → sil, AppHost değiştir) — sprint “review” olsa da teknik borç ve kafa karışıklığı birikmiş.

---

Özet değil — son satır: asıl kopukluk planlama skill’lerinin sıkı, implementasyon skill’inin öz-beyanla kapanması ve Cursor ortamında çalıştırma kanıtını zorunlu kılan hiçbir mekanizmanın olmaması.

---

## Çözüm yönleri (araştırma + otomasyon odaklı)

> Tespitler tek tek kapatılmaz. Üç kök neden vardır: (A) doğrulama döngüsü yok, (B) ince ama kalıcı bağlam yok, (C) oturum modeli işi dağıtıp kanıt üretmiyor. Aşağıdaki paketler bu üç nedene karşılık gelir.

### Paket A — İnce bağlam (dosya tabanlı, yaml’a bağımlı değil)

**Ne yapar:** `docs/project-context.md` — tek sayfa, glob ile agent/skill tarafından bulunur. İçerik: modüler monolit özeti, Aspire local dev (infra container / app process), iş mantığı `Modules/`’da, “bitti = Verification çıktısı story’de”, reaktif infra değişikliği yapmama *tercihi* (yasak değil).

**Nasıl üretilir:** Bir kez `bmad-generate-project-context` + senin 5 dakikalık düzeltmen.

**Cursor rule:** İsteğe bağlı, kısa (10–15 satır). Rule, project-context’in *özeti* olmalı; tekrar etmeyen, “önce `docs/project-context.md` oku” yönlendirmesi yeterli. Katı HALT yok.

**Kapatılan tespit grubu:** Boş project-context; her oturumda sıfır bağlam; build=bitti; kullanıcı profilinin modele gitmemesi; uzun sohbette kuralların kaybolması (kısmi).

---

### Paket B — BMAD override + otomatik smoke script (sen prompt yapıştırmazsın)

**Mekanizma:** `_bmad/custom/bmad-create-story.toml` ve `_bmad/custom/bmad-dev-story.toml` içinde `persistent_facts` — *yumuşak* dil: “tercih edilir”, “review öncesi”, “çelişki varsa Completion Notes’a yaz”. Kesin HALT / yasak listesi yok; spine yanlışsa agent duraklamak yerine `Open question` olarak story’ye not düşebilir.

**create-story tarafı (örnek yönlendirme, emir değil):**
- AC’lerde mümkünse ölçülebilir Then.
- Story sonuna `## Verification` — shell komutları + beklenen çıktı (agent’ın çalıştıracağı liste).
- `Test politikası:` satırı (zorunlu / yok / isteğe bağlı) — dev-story test çelişkisini çözer.

**dev-story tarafı:**
- `persistent_facts`: Verification’daki komutları terminalde çalıştır; çıktıyı `Dev Agent Record → Smoke Evidence` altına koy; yapılamadıysa status’u `review` değil `blocked` bırak ve nedeni yaz.
- Test politikası `yok` ise red-green atlanır — checklist ile çelişki giderilir, sessiz atlama değil belgelenmiş atlama.

**Otomasyon (asıl fark):** `src/scripts/verify-story.ps1` — story dosyasındaki Verification komutlarını okuyup çalıştırır, pass/fail döner. `_bmad/custom/bmad-dev-story.toml` → `on_complete` bu script’i çağırır. Agent “bitti” dediğinde script ikinci kez doğrular; sen araya girmiyorsun.

**code-review:** Mevcut `bmad-code-review` skill’i sprint zincirinde kalır; Smoke Evidence yoksa “blocked” — bu zaten skill içinde adversarial mantıkla uyumlu, ekstra prompt gerekmez.

**Kapatılan tespit grubu:** Ölçülemez AC; skill–story test çelişkisi; Step 9 smoke yok; validate-create-story yokluğu (Verification şablonu yerine geçer); checkbox vs AC boşluğu; Context7’nin sadece create’te kalması (dev prepend’de “story’deki stack’i doğrula, sapma varsa not düş” yeterli, her seferinde Context7 şart değil).

---

### Paket C — Oturum ve döngü (senin tek elle yapacağın minimum)

Bunlar otomatikleşmez; Cursor/Composer sınırı. Ama *prompt yapıştırma* değil:

| Senin tek kararın | Neden |
|-------------------|--------|
| Story başına **yeni chat** | Context noise (20+ mesaj tespiti) |
| **Multitask Mode kapalı** | Arka plan agent kanıtsız “bitti” |
| Geliştirmeden önce **Plan Mode** → onay → `bmad-dev-story` | Senin kabul ettiğin tek insan adımı |
| Skill adıyla başlat: `bmad-create-story` / `bmad-dev-story` / `bmad-code-review` | Prompt şablonu skill içinde |

**İleride (bugün şart değil):** `.cursor/hooks.json` → `stop` veya `afterShellExecution` ile `verify-story.ps1` fail-open uyarısı; `bmad-dev-auto` skill’i (unattended loop, Ready for Development standardı) — sprint yoğunluğunda `dev-story` yerine spec-driven auto döngü.

**Kapatılan tespit grubu:** Multitask; Composer yarım bırakma (küçük story + yeni chat); plan olmadan implementasyon; aynı modelde dev+review (code-review ayrı chat/model); “10 adımda zorla yaptırma” (Paket B script kanıtı otomatik üretir).

---

### Paket D — Spine/story belge kalitesi (ayrı iş, bugün bloklamaz)

Spine/story’yi yeniden yazmak bugünkü teslimi geciktirir. Paket B, mevcut story’lere Verification ekleyerek executable gap’i kapatır. Spine hatası şüphesi için story’ye `## Open questions` satırı — agent durmak yerine işaretler (katı kural yerine).

**Kapatılan tespit grubu:** Story executable spec değil; Dev Notes şişkin şablon; memlog–story kopukluğu (ileride create-story’ye `file:memlog` referansı eklenebilir, bugün zorunlu değil).

---

## Bugün için sıra (zaman daraldıysa)

1. **Paket A** — `project-context.md` (~20 dk)
2. **Paket B** — 2 TOML + `verify-story.ps1` + dev-story `on_complete` (~40 dk)
3. **Story 1.1** — Verification ekle → `bmad-dev-story` (smoke + kanıt) → `bmad-code-review` → `done`
4. **Paket C** — yeni chat, multitask kapalı, plan → dev
5. Story 1.2+ aynı döngü; her tespite ayrı çözüm **yok**

**Yapma:** Her tespit için ayrı dosya/rule; katı HALT kuralları; compose/Dockerfile ekleme; uzun rehber; elle prompt zinciri.

---

## Tespit → çözüm matrisi (2026-07-06 — tamamlandı)

| Tespit | Çözüm | Durum |
|--------|--------|--------|
| create-story'de Verification yok | `bmad-create-story.toml` + `validate-story.ps1 -Gate create` | **Repoda** |
| dev-story / story test çelişkisi | Test politikası + dev TOML | **Repoda** |
| Step 9 smoke gate yok | `run-story-gates.ps1` + dev `on_complete` + Smoke Evidence | **Repoda** |
| validate-create-story skill yok | `validate-story.ps1` | **Repoda** |
| project-context yok | `docs/project-context.md` + cursor rule | **Repoda** |
| Cursor invariant yok | `.cursor/rules/workforce-project.mdc` | **Repoda** |
| Ölçülemez AC | create-story TOML + validate | **Repoda** |
| checkbox vs AC boşluğu | Verification + task ayrımı (1.1 düzeltildi) | **Repoda** |
| Yetersiz local dev bilgisi | `## Local dev önkoşulları` | **Repoda** |
| user profil gitmiyor | project-context + story-delivery-loop | **Repoda** |
| memlog–story kopukluğu | create TOML memlog referansı | **Repoda** |
| Context7 sadece create'te | create + dev TOML | **Repoda** |
| Hook yok | `.cursor/hooks.json` | **Repoda** |
| Post-impl readiness yok | `validate-story.ps1 -Gate review` | **Repoda** |
| code-review zinciri | code-review TOML + ayrı chat (doc) | **Repoda** |
| python3 Windows | `resolve-bmad-customization.ps1` + `_bmad/scripts/python3.cmd` + TOML prepend | **Repoda** |
| bmad-dev-auto | `bmad-dev-auto.toml` | **Repoda** |
| Multitask kanıtsız özet | rule + doc | **IDE ayarı (sen)** |
| Ayrı sohbet review | story-delivery-loop | **Disiplin (sen)** |
| AppHost UI smoke | `manual:` + Story 1.1 test listesi | **Sen test edeceksin** |
| Composer context noise | yeni chat / story-delivery-loop | **Disiplin (sen)** |
| Sprint done | validate review + sen onayı | **Operasyon (sen)** |
| Paket D spine/story format | `docs/story-format.md` + create-story TOML | **Repoda** |
| Aspire container kaosu (rastgele ad/port) | AppHost sabit sözleşme + `aspire-dev.ps1` + project-context | **Repoda (2026-07-06)** |
| EF migration connection belirsizliği | `verify-story.ps1` otomatik `ConnectionStrings__workforce` | **Repoda (2026-07-06)** |
| Port çakışması / DLL kilit (MSB3027) / ikinci `dotnet run` | `aspire-dev.ps1 -Action Preflight` + Stop/Start; cursor rule + BMAD persistent_facts; agent Oneri satırına uyar | **Repoda (2026-07-06)** |
| Integration test (Testcontainers) | Epic 2+ veya Identity login story sonrası planlanır | **Ertelendi** |

### Epic 1 kapanış notu (Story 1.1 + 1.2)

- Sprint: `1-1` ve `1-2` → **done**
- Container: kullanıcı onayı ile sabit ad/şifre/port/volume; yeniden başlatma sorunu giderildi
- Sonraki story'lerde agent AppHost'u onaysız değiştirmemeli (`bmad-dev-story.toml`, `project-context.md`)

### Otomatik olmayanlar (tasarım gereği)

Bunlar hata değil; insan veya IDE tarafında kalır: Multitask kapalı, Plan/review ayrı chat, AppHost dashboard görsel kontrolü, epic demo testi, `sprint-status` → `done`.
