# AI süreç çözümleri — teknik altyapı

_Agent'lar ve geliştiriciler için. Kullanım adımları: `docs/story-delivery-loop.md`_

---

## Dosyalar

| Bileşen | Konum |
|---------|--------|
| Agent bağlamı | `docs/project-context.md` |
| Cursor kuralı | `.cursor/rules/workforce-project.mdc` |
| BMAD override | `_bmad/custom/bmad-{create-story,dev-story,code-review,dev-auto}.toml` |
| Script'ler | `src/scripts/validate-story.ps1`, `verify-story.ps1`, `run-story-gates.ps1`, `resolve-bmad-customization.ps1`, `aspire-dev.ps1` |
| Hook | `.cursor/hooks.json` |
| Story | `_bmad-output/implementation-artifacts/{story-key}.md` |
| Sprint | `_bmad-output/implementation-artifacts/sprint-status.yaml` |
| Story format (Paket D) | `docs/story-format.md` |
| Tespit matrisi | `docs/AI_ile_iş_Yürütme_Sorunları.md` (son bölüm) |

---

## Otomatik ne çalışır

| Ne | Ne zaman |
|----|----------|
| BMAD `persistent_facts` + `on_complete` | Skill bitişinde |
| `run-story-gates.ps1` | dev/create/review `on_complete` içinde |
| Hook uyarısı | Story `.md` düzenlenince |
| Cursor rule | Her agent oturumunda |

---

## Script'ler

| Script | Ne yapar | Ne yapmaz |
|--------|----------|-----------|
| `validate-story.ps1` | Yapı, Smoke Evidence, Status | Kod kalitesi |
| `verify-story.ps1` | Verification tablo komutları | Dashboard UI |
| `run-story-gates.ps1` | İkisini sırayla | Review |
| `aspire-dev.ps1` | **Preflight** (build/smoke öncesi), container durumu, connection string, process URL, orphan temizlik, Start/Stop | AppHost UI |
| `resolve-bmad-customization.ps1` | BMAD TOML merge (Windows `python3` stub sorunu) | — |

`verify-story.ps1`, `dotnet ef` komutlarından önce `ConnectionStrings__workforce` yoksa `aspire-dev.ps1 -Action PrintConnection` ile set eder.

Elle kontrol:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Preflight
powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Status
powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/run-story-gates.ps1 -StoryFile "_bmad-output/implementation-artifacts/<story-key>.md" -Gate dev-complete
```

`manual:` Verification satırları script'te atlanır; kanıt Smoke Evidence veya kullanıcı testinde olmalı.

---

## Windows Python

Skill'ler `python3` çağırır; Store stub başarısız olabilir. Alternatif:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/resolve-bmad-customization.ps1 -Skill ".claude/skills/bmad-dev-story" -Key workflow
```

veya `_bmad/scripts/python3.cmd` (önce `py -3` dener).

---

## Sprint status

| Status | Anlam |
|--------|--------|
| `review` | Kod var; review veya tam kanıt eksik olabilir |
| `done` | Kapılar + code-review + kullanıcı onayı |

---

## Otomatik olmayan (tasarım gereği)

AppHost dashboard görsel kontrolü, Multitask kapalı, ayrı chat review, epic demo testi, sprint `done` — kullanıcı tarafı.
