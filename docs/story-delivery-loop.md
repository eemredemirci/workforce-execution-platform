# Story iş yürütme rehberi

Sırayla oku. Teknik detay (script, hook): `docs/ai-cozum-altyapisi.md`

**Kullanacağın şeyler:** yeni chat · Plan Mode veya Agent Mode · `/bmad-create-story` · `/bmad-dev-story` · `/bmad-code-review` · story dosyası (`_bmad-output/implementation-artifacts/`) · `sprint-status.yaml` · Multitask Mode kapalı

---

## 1. Yeni story (sıfırdan)

1. Multitask kapalı, **yeni chat** aç.
2. `sprint-status.yaml` — sıradaki backlog story'yi bul.
3. **Plan Mode** → `/bmad-create-story` (epic'teki o story).
4. Oluşan story dosyasını oku (AC, Verification, Local dev). Uygun değilse aynı sohbette düzelt; uygunsa devam.
5. **Yeni chat**, **Agent Mode** → `/bmad-dev-story` (story key veya dosya yolu).
6. Bittiğinde story'de **Smoke Evidence** dolu mu bak; eksikse tamamla veya aynı sohbette düzelt.
7. **Yeni chat**, **farklı model**, **Agent Mode** → `/bmad-code-review`.
8. Review temiz → story'yi oku, Verification ve `manual:` maddelerini kendin test et → `sprint-status.yaml` ilgili satırı `done`.
9. Sonraki story için **1. adıma** dön.

---

## 2. Dev aşamasında sorun çıkarsa

1. **Yeni chat**, Agent Mode → `/bmad-dev-story` (aynı story; neyin yanlış olduğunu kısaca yaz).
2. Smoke Evidence güncellensin.
3. **Yeni chat**, farklı model → `/bmad-code-review` (**1. adım 7–8** ile devam).

---

## 3. Review'da sorun çıkarsa

1. **Yeni chat**, Agent Mode → `/bmad-dev-story` (review bulgularını düzelt).
2. Smoke Evidence güncelle.
3. **Yeni chat**, farklı model → `/bmad-code-review` tekrar.
4. Temizse → kendi testin → `sprint-status` → `done`.

---

## 4. Kalite kontrol (ana sohbet)

Epic veya story sonrası bu sohbete dön: story `.md` + `sprint-status.yaml` getir, tespitlerin tekrar edip etmediğini kontrol ettir.

---

## Aspire dashboard (AppHost test ederken)

`workforce` console boş = normal (Postgres veritabanı adı, process değil). Loglar: workforce-api, workforce-worker, workforce-web. Kaynaklar healthy, ölçümler ve yapılandırılmış günlükler yeterli.

**Container kontrolü:** `powershell -NoProfile -ExecutionPolicy Bypass -File src/scripts/aspire-dev.ps1 -Action Status`
