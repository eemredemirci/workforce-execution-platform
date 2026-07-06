# Addendum — Workforce Execution Platform

PRD dışında kalan teknik ve bağlam notları. Mimari kararlar ve teknoloji yığını: [`mimari-neden-belgesi.md`](../../mimari-neden-belgesi.md).

## Ölçek ve mimari bağlam (case study)

- Şantiye ölçeği ~5000–7000 çalışan; uygulama kullanıcıları çoğunlukla 4 rol + admin.
- Eşzamanlı birden fazla Usta Başı havuz güncellemesi, anlık bildirim, raporlama ve zamanlı konsolidasyon (T1) trafik yaratır.
- İleriye dönük: cache (Redis), mesaj kuyruğu (RabbitMQ), raporlama worker’ları — mimari aşamada gerekçelendirilecek; MVP zorunluluğu değil.
- On-prem deployment beklentisi (mülakat bağlamı).

## Teknoloji kararları

Tamamlandı — bkz. [`mimari-neden-belgesi.md`](../../mimari-neden-belgesi.md) (28 karar, tech stack özeti Bölüm I ve Karar 23–28).

## Demo veri stratejisi

- Örnek CSV satırları yapı referansı; değerler üretimde kullanılmaz.
- Demo: anlamlı m²/t/adam-gün, pozitif gerçekleşen, en az bir FM senaryosu, verimlilik oranının >/< 100% görülebileceği satırlar.

## KPI özet kartı (rapor ekranı)

| KPI ailesi | Ne ölçer | Gösterim |
|------------|----------|----------|
| Plan/Gerçekleşen | Hedefe ne kadar yaklaşıldı | Sapma (fark) + tamamlanma % |
| Verimlilik | Birim başına iş gücü verimliliği | birim/adam-gün + verimlilik % |
| Adam-Gün | İş gücü hacmi | Toplamlar ve net sapma |
| Fazla Mesai | Ek çalışma saati | Saat toplamı + opsiyonel oran |
