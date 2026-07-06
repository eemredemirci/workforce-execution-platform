---
name: Workforce Execution Platform
colors:
  surface: '#f9f9fc'
  surface-dim: '#d9dadd'
  surface-bright: '#f9f9fc'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f3f3f7'
  surface-container: '#edeef1'
  surface-container-high: '#e7e8eb'
  surface-container-highest: '#e2e2e5'
  on-surface: '#1a1c1e'
  on-surface-variant: '#41474e'
  inverse-surface: '#2e3133'
  inverse-on-surface: '#f0f0f4'
  outline: '#72787f'
  outline-variant: '#c1c7cf'
  surface-tint: '#326286'
  primary: '#003857'
  on-primary: '#ffffff'
  primary-container: '#1b4f72'
  on-primary-container: '#92c0e9'
  inverse-primary: '#9dcbf4'
  secondary: '#944a00'
  on-secondary: '#ffffff'
  secondary-container: '#fc8f34'
  on-secondary-container: '#663100'
  tertiary: '#4a2f00'
  on-tertiary: '#ffffff'
  tertiary-container: '#674404'
  on-tertiary-container: '#e4b36c'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#cce5ff'
  primary-fixed-dim: '#9dcbf4'
  on-primary-fixed: '#001e31'
  on-primary-fixed-variant: '#154b6d'
  secondary-fixed: '#ffdcc5'
  secondary-fixed-dim: '#ffb783'
  on-secondary-fixed: '#301400'
  on-secondary-fixed-variant: '#713700'
  tertiary-fixed: '#ffddb2'
  tertiary-fixed-dim: '#f1be76'
  on-tertiary-fixed: '#291800'
  on-tertiary-fixed-variant: '#624000'
  background: '#f9f9fc'
  on-background: '#1a1c1e'
  surface-variant: '#e2e2e5'
  bg-sidebar: '#1A252F'
  bg-app: '#F4F6F8'
  text-on-dark: '#ECF0F1'
  status-draft: '#95A5A6'
  status-published: '#2E86C1'
  status-in-progress: '#8E44AD'
  status-approved: '#27AE60'
  status-rejected: '#C0392B'
  kpi-manday: '#16A085'
  offline-banner-bg: '#FEF9E7'
  offline-banner-text: '#B7950B'
typography:
  headline-lg:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '700'
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-md:
    fontFamily: Inter
    fontSize: 22px
    fontWeight: '600'
    lineHeight: 28px
  headline-sm:
    fontFamily: Inter
    fontSize: 18px
    fontWeight: '600'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 21px
  body-sm:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 18px
  label-md:
    fontFamily: Inter
    fontSize: 13px
    fontWeight: '500'
    lineHeight: 16px
  mobile-headline:
    fontFamily: Roboto
    fontSize: 24px
    fontWeight: '500'
    lineHeight: 32px
  mobile-body:
    fontFamily: Roboto
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  base: 4px
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  xxl: 32px
  huge: 48px
---

# DESIGN.md — Workforce Execution Platform
## Product Context
Workforce Execution Platform, inşaat/saha operasyonları için B2B kurumsal uygulamadır.
Günlük iş planlama, ekip atama, gerçekleşen girişi, onay zinciri ve KPI raporlama.
Kullanıcılar: Teknik Ofis, Usta Başı (saha), Saha Şefi, Proje Müdürü, Admin.
Tüm UI metinleri Türkçe. Kayıt ol / şifremi unuttum YOK.
## Brand Vibe
- Ana his: "Güvenilir endüstriyel SaaS" — şantiye ofisi + saha operasyonu
- Sıcak değil, ciddi; oyunlaştırma yok
- Web: verimli masaüstü dashboard (form + tablo ağırlıklı)
- Mobil: günışığında okunur, eldivenle kullanılabilir, büyük dokunma alanları
- Referans estetik: Procore, Autodesk Build, modern enterprise — ama daha sade MVP
## Color Palette (Semantic Tokens)
### Brand
- `--color-primary`: #1B4F72 (Derin çelik mavisi — güven, kurumsal)
- `--color-primary-hover`: #154360
- `--color-primary-subtle`: #EBF5FB (seçili satır, hafif vurgu)
- `--color-accent`: #E67E22 (İnşaat turuncusu — CTA, dikkat, saha vurgusu)
- `--color-accent-hover`: #CA6F1E
### Surfaces
- `--color-bg-app`: #F4F6F8 (web arka plan)
- `--color-bg-surface`: #FFFFFF (kart, panel, tablo)
- `--color-bg-elevated`: #FFFFFF
- `--color-bg-sidebar`: #1A252F (web sol navigasyon — koyu)
- `--color-bg-mobile`: #FAFAFA (mobil arka plan)
### Text
- `--color-text-primary`: #1C2833
- `--color-text-secondary`: #5D6D7E
- `--color-text-muted`: #95A5A6
- `--color-text-on-dark`: #ECF0F1
- `--color-text-on-primary`: #FFFFFF
### Borders & Dividers
- `--color-border`: #D5DBDB
- `--color-border-strong`: #BDC3C7
- `--divider`: #EAECEE
### Status (rozetler — web ve mobil ortak)
- `--status-draft`: #95A5A6 / bg #F2F3F4 — "Taslak"
- `--status-published`: #2E86C1 / bg #D6EAF8 — "Yayınlandı"
- `--status-in-progress`: #8E44AD / bg #F4ECF7 — "Devam ediyor" (mobil)
- `--status-pending`: #E67E22 / bg #FDEBD0 — "Onay bekliyor"
- `--status-approved`: #27AE60 / bg #D5F5E3 — "Onaylandı"
- `--status-rejected`: #C0392B / bg #FADBD8 — "Reddedildi"
- `--status-new-job`: #2E86C1 — "Yeni iş" (mobil)
### Feedback
- `--color-success`: #27AE60
- `--color-warning`: #F39C12
- `--color-error`: #C0392B
- `--color-info`: #3498DB
- `--color-offline-banner`: #FEF9E7 bg, #B7950B text — bağlantı kopuk
### KPI Cards (PM rapor ekranı)
- `--kpi-plan`: #2E86C1
- `--kpi-efficiency`: #8E44AD
- `--kpi-manday`: #16A085
- `--kpi-overtime`: #E67E22
## Typography
### Web (Razor Pages — masaüstü)
- Font family: "Inter", "Segoe UI", system-ui, sans-serif
- `--text-h1`: 28px / 700 / -0.02em — sayfa başlığı
- `--text-h2`: 22px / 600 — bölüm başlığı
- `--text-h3`: 18px / 600 — kart başlığı
- `--text-body`: 14px / 400 / 1.5 — tablo, form
- `--text-small`: 12px / 400 — yardım metni, rozet
- `--text-label`: 13px / 500 — form etiketleri
### Mobil (Material 3 — Android)
- Font: Roboto (Material 3 default)
- `--text-headline`: 24sp / medium — ekran başlığı
- `--text-title`: 18sp / medium — kart başlığı
- `--text-body`: 16sp / regular — içerik (sahada okunabilirlik)
- `--text-label`: 14sp / medium — form label
- `--text-badge`: 12sp / medium — durum rozeti
## Spacing Scale (4px base)
- `--space-1`: 4px
- `--space-2`: 8px
- `--space-3`: 12px
- `--space-4`: 16px
- `--space-5`: 24px
- `--space-6`: 32px
- `--space-8`: 48px
## Border Radius
- `--radius-sm`: 4px — input, badge
- `--radius-md`: 8px — kart, buton
- `--radius-lg`: 12px — modal, panel
- `--radius-full`: 9999px — avatar, pill filter
## Elevation & Shadow
- `--shadow-sm`: 0 1px 2px rgba(28,40,51,0.06)
- `--shadow-md`: 0 4px 12px rgba(28,40,51,0.10)
- `--shadow-lg`: 0 8px 24px rgba(28,40,51,0.14)
- Web kartlar: shadow-sm; modal: shadow-lg
- Mobil: Material 3 elevation level 1–3
## Iconography
- Stil: outlined / Material Symbols Outlined
- Boyut: web 20px inline, 24px nav; mobil 24dp standart, 20dp inline
- Renk: `--color-text-secondary` varsayılan; aktif nav `--color-accent`
- Önemli ikonlar:
  - planlama: calendar_today, assignment
  - onay: fact_check, pending_actions
  - havuz: groups, engineering
  - bildirim: notifications
  - rapor: analytics, assessment
  - engel: warning, block
  - kilit/salt okunur: lock
  - çıkış: logout
  - yükleme: upload_file
  - filtre: filter_list
## Animation & Motion
- Süre: fast 150ms, normal 250ms, slow 350ms
- Easing: cubic-bezier(0.4, 0, 0.2, 1)
- Web: hover fade 150ms; modal slide-up 250ms; skeleton pulse 1.5s
- Mobil: Material motion — shared axis navigation, bottom sheet slide 300ms
- Pull-to-refresh: standart spinner
- Toast/banner: slide-down 250ms, auto-dismiss 4s
- Disabled buton: opacity 0.5, cursor not-allowed
- Loading: skeleton shimmer (tablo satırları), circular spinner (buton içi)
## Web Components
### App Shell (C-05)
- Sol sidebar 240px koyu (`--color-bg-sidebar`), logo üstte
- Üst bar 56px beyaz, gölge-sm; sağda kullanıcı adı + avatar + Çıkış
- Onay badge: turuncu pill, sayı (Şef/PM için)
- İçerik alanı max-width 1280px, padding 24px
### Buttons
- Primary: `--color-accent` bg, beyaz text, radius-md, height 40px, padding 16px 24px
- Secondary: beyaz bg, `--color-border` border, `--color-text-primary` text
- Danger: `--color-error` — Reddet işlemleri
- Success: `--color-success` — Onayla işlemleri
- Ghost: şeffaf, sadece text
### Form Inputs
- Height 40px, border `--color-border`, radius-sm, focus ring `--color-primary` 2px
- Salt okunur: bg #F8F9FA, lock ikonu, text muted
- Label üstte explicit (accessibility)
- Hata: border error + kırmızı yardım metni 12px
### Tables
- Header: bg #F8F9FA, font 13px semibold, sticky header
- Row hover: `--color-primary-subtle`
- Satır tıklanabilir: cursor pointer
- Zebra striping yok (sade tut)
- Durum sütunu: renkli rozet pill
### Cards (KPI özet)
- 4 kolon grid masaüstü; her kart: büyük sayı 32px bold, küçük etiket, sol kenar 4px renk şeridi
### Modals / Dialogs
- Overlay rgba(0,0,0,0.4)
- Onay diyaloğu: "N satır Usta Başı'na atanacak. Emin misiniz?" — İptal + Yayınla
## Do's
- Türkçe etiketler kullan (PRD sözlüğüne uy)
- Durum rozetlerini renk tokenlarıyla tutarlı göster
- Cascade formda Detay Kodu alanını gri + kilit ikonu ile salt okunur göster
- Havuzda Müsait=0 satırları disabled + tooltip
- Kimlik şeridini onay detayında göster (Kaydı Oluşturan, Gönderen, Usta Başı)
- Plan vs Gerçekleşen karşılaştırma tablosunu onay ekranında vurgula
## Don'ts
- Kayıt ol / şifremi unuttum linki ekleme
- Grafik/chart ekleme (MVP'de KPI sadece sayı kartları)
- İngilizce UI metni kullanma
- Dekoratif illüstrasyon ağırlığı — veri yoğun, işlevsel
- Mobil'de küçük font (<14sp body)
- Power BI dashboard mockup'ı