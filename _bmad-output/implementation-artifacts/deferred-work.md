# Deferred Work

## Deferred from: code review of 1-2-kimlik-varliklari-ve-kapsam-modeli (2026-07-06)

- Email case-insensitive unique index (`citext` / `lower(email)`) — Story 1.3 login normalizasyonu
- `user_scopes` duplicate satır engeli yok — Story 1.4 yetkilendirme sorguları
- Rol–kapsam tipi eşlemesi (ör. UstaBaşı→Kkk) şema seviyesinde yok — Story 1.4
- `user_scopes` kapsam kolonlarında sorgu indeksi yok — Story 1.4 performans
- `scope_type` check constraint'te magic integer (0/1/2) — enum sırası değişirse sessiz kırılma

## Deferred from: code review of 1-3-oturum-acma-api-ve-jwt-politikalari (2026-07-06)

- Brute-force / timing attack koruması yok — story kapsamı dışı; ileride rate limiting
- SuccessRehashNeeded sonrası hash yenileme yok — ASP.NET Identity tam framework kullanılmıyor; düşük öncelik
- Bearer token sunucu tarafı iptali yok (stateless JWT) — tasarım kararı AD-15; revocation listesi ileride
- Worker tam Identity infra + Jwt secret zorunluluğu — Composition tek kayıt noktası; Api/Worker ayrımı ileride
