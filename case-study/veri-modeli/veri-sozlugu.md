# Veri sözlüğü — Workforce Execution Platform

> CSV dosyalarını yükledikten sonra bu dosyayı birlikte doldururuz. Şimdilik iskelet.

---

## 01-worker

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

**Belirsizlikler:**

---

## 02-location

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## 03-subtype

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## 04-detail

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## 05-daily-plan

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## 06-daily-fact

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## 07-daily-report

| Sütun | Tip | Açıklama | FK / not |
|-------|-----|----------|----------|
| | | | |

---

## Tablolar arası ilişki (taslak — CSV geldikten sonra doğrulanacak)

```
Worker ──┐
Location ┼──► Daily Plan ──► Daily Fact ──► Daily Report
Subtype ─┤         │
Detail ──┘         └── (ilişkiler CSV’den çıkarılacak)
```

Bu şema **tahmin değil, çalışma hipotezi**; sütunları görmeden kesinleştirmeyiz.
