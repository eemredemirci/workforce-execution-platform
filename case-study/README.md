# Workforce Execution Platform — Case Study Çalışma Alanı

Bu klasör, case study belgelerinin yapay zekâ ile okunabilir kopyalarını ve mimari çalışma notlarını içerir.

**Orijinal dosyalar (referans):** E-postadaki `.xlsx` ve `.docx` buraya kopyalanabilir; ancak asıl çalışma **Markdown / CSV** kopyaları üzerinden yürür.

---

## Klasör yapısı

```
case-study/
├── README.md                          ← bu dosya
├── senaryo.md                         ← Word belgesinin metin içeriği
├── teknoloji-kararlari-sablonu.md     ← Word’deki karar tablosu şablonu
├── veri-modeli/
│   ├── 01-worker.csv                  ← Excel: Worker
│   ├── 02-location.csv
│   ├── 03-subtype.csv
│   ├── 04-detail.csv
│   ├── 05-daily-plan.csv
│   ├── 06-daily-fact.csv
│   ├── 07-daily-report.csv
│   └── veri-sozlugu.md                ← sütun açıklamaları, ilişkiler, örnek satırlar
├── mimari-notlar.md                   ← birlikte dolduracağımız mimari tartışma
└── sorular-yarin.md                   ← şirkete sorulacak net sorular (Cuma mesai)
```

---

## Belgeleri nasıl aktarırsın?

### Word (.docx) → Markdown

1. Word dosyasını aç.
2. Tüm metni seç → kopyala.
3. `senaryo.md` dosyası oluştur → yapıştır.
4. Tabloyu ayrıca `teknoloji-kararlari-sablonu.md` içine markdown tablo olarak yaz (veya Word’den tabloyu kopyalayıp yapıştır; gerekirse sütunları düzelt).

**İpucu:** Başlıkları koru: Senaryo, Roller, İş akışları, Beklenen çıktı, Paylaşılan belgeler, Notlar.

### Excel (.xlsx) → CSV (önerilen)

Her sayfa (sheet) = bir CSV dosyası.

1. Excel’de sayfayı aç (ör. `Worker`).
2. **Dosya → Farklı Kaydet → CSV UTF-8 (Comma delimited) (*.csv)**  
   veya **Dosya → Dışa Aktar → CSV UTF-8**.
3. `veri-modeli/01-worker.csv` olarak kaydet.
4. Diğer 6 sayfa için tekrarla.

**Sıra önerisi (ilişki mantığına göre):**

| Dosya adı | Excel sayfası (senin listelediğin) |
|-----------|-------------------------------------|
| 01-worker.csv | Worker |
| 02-location.csv | Location |
| 03-subtype.csv | Subtype |
| 04-detail.csv | Detail |
| 05-daily-plan.csv | Daily plan |
| 06-daily-fact.csv | Daily fact |
| 07-daily-report.csv | Daily report |

5. `veri-sozlugu.md` içine her tablo için:
   - sütun adları,
   - veri tipi tahmini (string, int, date…),
   - diğer tabloya foreign key var mı,
   - 1–2 örnek satırın anlamı  
   yaz (Excel’den gözle okuyarak).

### Alternatif: Tek Markdown dosyası

CSV ile uğraşmak istemezsen her sheet’i `veri-modeli/tablolar.md` altında markdown tablo olarak yapıştırabilirsin. **10+ satırdan fazlaysa CSV daha iyi** (benim okumam ve diff takibi kolay).

### Orijinal dosyaları da koy

`case-study/kaynak/` altına e-postadaki `.xlsx` ve `.docx` kopyala — senin arşivin için. Ben doğrudan okuyamam; çalışma kopyaları yine MD/CSV olacak.

---

## Bana ne zaman “hazır” dersin?

Şunlar dolunca mimari tartışmaya geçeriz:

- [ ] `senaryo.md` dolu
- [ ] 7 CSV (veya eşdeğer markdown tablolar) yüklü
- [ ] `veri-sozlugu.md` en azından sütun listesi + belirsiz alanlar notu ile dolu

---

## Çalışma kuralları (bizim)

1. Eksik bilgiyi **uydurmayız** — `sorular-yarin.md` listesine ekleriz.
2. Önce domain + veri modeli + iş akışı, sonra teknoloji kararları tablosu.
3. Kod yok; mimari, varsayımlar, bağımlılıklar, uygulama planı.
