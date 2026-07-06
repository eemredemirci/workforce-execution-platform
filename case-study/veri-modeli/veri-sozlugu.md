---
title: Veri Sözlüğü — Workforce Execution Platform
status: complete
updated: 2026-07-05
sources:
  - case-study/veri-modeli/*.csv
  - case-study/senaryo.md
  - mail cevapları (senaryo.md)
related:
  - ../../_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md
  - ../../_bmad-output/planning-artifacts/openapi/workforce-api.yaml
  - ../../_bmad-output/planning-artifacts/mimari-neden-belgesi.md
---

# Veri Sözlüğü — Workforce Execution Platform

Kaynak: `case-study/veri-modeli/` CSV dosyaları + senaryo/mail. Excel **Sütun1–Sütun24** (ve Sütun19–21) **modele alınmaz** (mail 7). Fact Quantity **-1 / 0** örnek veridir (mail 6).

**Operasyonel grain:** `work_date` + `project` + `type_of_work` + `sub_type` + `sub_sub_type` + `type_of_code` (+ atanan Usta Başı / kapsam). Plan, Fact ve Report bu satıra **1:1** bağlanır (mail 5).

**Türkçe UI etiketleri:** PRD §3.1.

---

## Dosya envanteri

| Dosya | Satır (veri) | Rol |
|-------|--------------|-----|
| `Worker.csv` | 9 | İşçi tipi lookup (isimli personel yok) |
| `Lokasyon.csv` | 7 | Lokasyon (KKK) kodları |
| `Sub_Type.csv` | 482 | İş kırılımı master + birim + iş kalemi kodu + varsayılan ZZZ |
| `Detay.csv` | 4 | Detay kodu (ZZZ) örnek enum listesi |
| `Daily_Plan.csv` | 27 | T-1 günlük plan örneği |
| `Daily_Fact.csv` | 27 | T0 gerçekleşen örneği |
| `Daily_Report.csv` | 27 | T1 rapor örneği (plan + fact birleşik) |

---

## Worker.csv — İşçi tipi

Başlık satırı yok; her satır bir **işçi tipi adı** (havuz/atamada kullanılır).

| Değer (örnek) | Tip | Açıklama | FK / not |
|---------------|-----|----------|----------|
| Rebar Fixer, General Labor, Operators, … | string | İşçi tipi etiketi | `WorkerTypes` tablosu; mail 3: isimli personel yok |

**Uygulama:** `WorkerTypes` (import veya seed). Havuz bölge/gün/işçi tipi bazında adet tutar.

---

## Lokasyon.csv — Lokasyon (KKK)

Başlık yok; her satır bir **KKK** kodu.

| Değer (örnek) | Tip | Açıklama | FK / not |
|---------------|-----|----------|----------|
| 30DDD, 30AAA, 30CCC, … | string(20) | Şantiye lokasyon kodu | `Locations`; senaryo: her KKK → bir Usta Başı |

---

## Sub_Type.csv — İş kırılımı master

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| Type of Works | string | İş Türü (ToW), örn. TOW-01 | Üst seviye |
| Sub Type of Works | string | Alt İş Türü (SToW) | FK → ToW |
| Sub Sub Type of Works | string | Alt Alt İş Türü (SSToW) | FK → SToW |
| Unit | string | Birim: m3, m2, t, m, - | Plan/fact birimi |
| Type of Code | string | İş Kalemi Kodu (satır anahtarı parçası) | Benzersiz iş kalemi |
| ZZZ | string | Varsayılan Detay Kodu | SSToW ile eşleme; boş veya 0 = detay yok; mail 1 cascade |

Boş sütunlar (Excel artığı): modele alınmaz.

**Uygulama:** `WorkTypeHierarchy` veya normalize `WorkTypes` / `SubWorkTypes` / `SubSubWorkTypes` + `WorkItems`.

---

## Detay.csv — Detay kodu (ZZZ) enum

Başlık yok; izinli **Detay Kodu** değerleri listesi (case study örneğinde günlük veride geçenler).

| Değer | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| 60114402 | string | Detay kodu | SSToW bağlamında seçim |
| 60101508 | string | Detay kodu | |
| 60101509 | string | Detay kodu | |
| N/A | string | Detay uygulanmaz | |
| 0 | string | Detay yok | Çoğu plan satırında |

**Uygulama:** `DetailCodes` tablosu; tam katalog `Sub_Type.ZZZ` import ile genişler. Usta Başı **gün sonu** fact girişinde SSToW için izinli listeden seçer; T-1 planında varsayılan salt okunur gösterilir.

---

## Daily_Plan.csv — Günlük plan (T-1)

| Sütun | Tip | Türkçe UI | Açıklama | FK / not |
|-------|-----|-----------|----------|----------|
| KKK | string | Lokasyon | Lokasyon kodu | → `Locations` |
| Project | string | Proje | WBS proje kodu | |
| Type of Work | string | İş Türü | ToW | → master |
| Sub Type of Work | string | Alt İş Türü | SToW | → master |
| Sub Sub Type of Work | string | Alt Alt İş Türü | SSToW | → master |
| Planned Quantity | decimal | Planlanan Miktar | Virgüllü ondalık (ör. 4,92) | |
| Unit | string | Birim | m2, t, m3, - | → master |
| Type of Code | string | İş Kalemi Kodu | Satır teknik anahtarı | → master |
| Planned Manday | decimal | Planlanan Adam-Gün | | |
| Submitted By | string | Kaydı Oluşturan | Teknik Ofis e-posta/kullanıcı | Onaylayan değil |
| Crew | string | İşçi Tipi | Planda genelde boş | Fact’te dolar |
| Head of Masters | string | Usta Başı | Atanan HoM | → `Users` |
| Crew Region | string | Ekip Bölgesi | bbolge, abolge | Kapsam |
| Project Manager | string | Proje Müdürü | pm@icn.com | Referans |
| Site Chief | string | Saha Şefi | *_sc@icn.com | Referans |
| ZZZ | string | Detay Kodu | 0 veya detay kodu | Gün sonu fact ile aynı (export son hali) |
| Report Date | string | Rapor Tarihi | Örnekte boş | Uygulama doldurur |

**Hariç:** Sütun1, Sütun2, Sütun3–Sütun24, Sütun19–Sütun21 (mail 7).

---

## Daily_Fact.csv — Gerçekleşen (T0 / gün sonu)

Plan ile aynı boyut kolonları + fact alanları.

| Sütun | Tip | Türkçe UI | Açıklama | FK / not |
|-------|-----|-----------|----------|----------|
| (boyut kolonları) | | | Plan ile aynı | Aynı grain |
| Fact Quantity | decimal | Gerçekleşen Miktar | -1 örnek veri (mail 6) | |
| Fact Manday | decimal | Gerçekleşen Adam-Gün | | |
| Crew | string | İşçi Tipi | Atanan tip, örn. Rebar Fixer | Mail 3 havuz |
| ZZZ | string | Detay Kodu | Gün sonu seçim/onay | → `DetailCodes` |

**Uygulama:** `DailyFacts` — `DailyPlanLines` ile 1:1 FK.

---

## Daily_Report.csv — Günlük rapor (T1)

Plan + Fact birleşimi + KPI.

| Sütun | Tip | Türkçe UI | Açıklama | FK / not |
|-------|-----|-----------|----------|----------|
| Planned Quantity / Manday | decimal | Planlanan … | Plandan | |
| Fact Quantity / Manday | decimal | Gerçekleşen … | Fact’ten | |
| Effiency | decimal | Verimlilik | CSV’de boş; uygulama hesaplar | Yazım: Effiency (kaynak) |
| (diğer boyutlar) | | | Plan/fact ile aynı | |
| ZZZ, Crew, roller | | | Konsolide | |

**Uygulama:** `DailyReportLines` — plan satırı 1:1; PM onayı sonrası Worker üretir.

---

## Uygulama tabloları (CSV dışı; mimari)

| Tablo | Açıklama |
|-------|----------|
| `Users`, `Roles`, `UserScopes` | Kimlik; rol + KKK/bölge/proje kapsamı |
| `MonthlyPlans` | Aylık plan günlük hedefleri (mail 4) |
| `Obstacles` | Engel enum (mail 2); admin CRUD |
| `DailyPlans`, `DailyPlanLines` | T-1 plan başlık + satırlar |
| `PlanLineWorkerAssignments` | İşçi tipi + adet atama (Field) |
| `DailyFacts` | Gerçekleşen 1:1 |
| `OvertimeRequests` | Fazla mesai + PM onayı (mail 8) |
| `DailyReportLines` | Rapor 1:1 |
| `OutboxMessages` | Outbox deseni |
| `Notifications` | İsteğe bağlı inbox |

Redis: `pool:{region}:{date}:{workerType}` — havuz sayaçları (DB’de değil).

---

## Tablolar arası ilişki

Tam diyagram: [`er-diagram-workforce-execution-platform.md`](../../_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md)

```
Projects ──┬──► MonthlyPlans ──(opsiyonel FK)──► DailyPlans ──► DailyPlanLines
           │                                              │
           └──► DailyPlanLines (project_code)               │
                                                           │
WorkTypes ──► SubWorkTypes ──► SubSubWorkTypes ──┬──► WorkItems ──► DailyPlanLines
                                                 └──► DetailCodes (izinli SSToW listesi)
WorkItems ──(varsayılan detail_code)──► DetailCodes
DetailCodes ──► DailyPlanLines / DailyFacts / DailyReportLines (plan → gün sonu → rapor)

Locations ──► DailyPlanLines (KKK)
Users / Roles / UserScopes ── kapsam (KKK, crew_region, project → Projects)
Users ──► DailyPlans (Kaydı Oluşturan), DailyPlanLines (Usta Başı), DailyFacts (gönderen)

DailyPlanLines ◄──1:1──► DailyFacts ◄── Obstacles (iş bitmediyse FK)
                │              │
                │              └──► DetailCodes (gün sonu seçim)
                ├──► PlanLineWorkerAssignments ◄── WorkerTypes
                ├──► OvertimeRequests
                └──► DailyReportLines (DetailCodes + Obstacles kopyası)
```

| Tablo | Bağlantı |
|-------|----------|
| **Projects** | `MonthlyPlans`, `DailyPlanLines`, `UserScopes.project` |
| **MonthlyPlans** | `Projects`; `DailyPlans.monthly_plan_id` (proje + tarih günlük hedefi) |
| **DetailCodes** | `SubSubWorkTypes` (çoktan-çoğa); `WorkItems` (varsayılan); plan/fact/report satırları |
| **Obstacles** | `DailyFacts.obstacle_id`; `DailyReportLines` konsolide kopya |

**Onay durumu:** `DailyPlanLines.approval_status` üzerinde (durum makinesi); ayrı grain yok.

---

## Belirsizlikler (kapalı)

| Konu | Çözüm |
|------|--------|
| Onay zinciri | Gönderen Usta Başı; onay Saha Şefi → PM |
| ZZZ zamanı | T-1 varsayılan gösterim; gün sonu Usta Başı seçer |
| Çoklu Crew aynı satır | Mail 3; `PlanLineWorkerAssignments` (CSV tek Crew string) |
| Report Date boş | Uygulama iş gününü yazar |

---

## Sonraki artefaktlar

- ER diyagram: `_bmad-output/planning-artifacts/er-diagram-workforce-execution-platform.md`
- OpenAPI: `_bmad-output/planning-artifacts/openapi/workforce-api.yaml`
