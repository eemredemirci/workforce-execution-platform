namespace Workforce.Web.Demo;

public enum DemoRole
{
    TeknikOfis,
    SahaSefi,
    ProjeMuduru,
    Admin
}

public enum StitchStatus
{
    Draft,
    Published,
    InProgress,
    Pending,
    Approved,
    Rejected,
    Active,
    Inactive
}

public record NavItem(string Id, string Label, string Icon, string Page, string? Group = null);

public static class DemoNavConfig
{
    public const string CookieName = "demo_role";

    public static string GetRoleLabel(DemoRole role) => role switch
    {
        DemoRole.TeknikOfis => "Teknik Ofis",
        DemoRole.SahaSefi => "Saha Şefi",
        DemoRole.ProjeMuduru => "Proje Müdürü",
        DemoRole.Admin => "Admin",
        _ => "Demo"
    };

    public static string GetDefaultPage(DemoRole role) => role switch
    {
        DemoRole.TeknikOfis => "/Planlar/Gunluk",
        DemoRole.SahaSefi => "/Onaylar",
        DemoRole.ProjeMuduru => "/Onaylar",
        DemoRole.Admin => "/Admin/Kullanicilar",
        _ => "/"
    };

    public static IReadOnlyList<NavItem> GetNavItems(DemoRole role) => role switch
    {
        DemoRole.TeknikOfis =>
        [
            new("tanim-ice-aktarma", "Toplu İçe Aktarma", "upload_file", "/TanimVerileri/IceAktarma", "Tanım Verileri"),
            new("tanim-lokasyonlar", "Lokasyonlar", "location_on", "/TanimVerileri/Lokasyonlar", "Tanım Verileri"),
            new("tanim-is-kirilimi", "İş Kırılımı", "account_tree", "/TanimVerileri/IsKirilimi", "Tanım Verileri"),
            new("aylik-plan", "Aylık Plan", "calendar_month", "/Planlar/Aylik"),
            new("gunluk-planlar", "Günlük Planlar", "event_note", "/Planlar/Gunluk")
        ],
        DemoRole.SahaSefi =>
        [
            new("onaylar", "Onaylar", "fact_check", "/Onaylar")
        ],
        DemoRole.ProjeMuduru =>
        [
            new("onaylar", "Onaylar", "fact_check", "/Onaylar"),
            new("fazla-mesai", "Fazla Mesai Onayları", "more_time", "/Onaylar/FazlaMesai"),
            new("gunluk-rapor", "Günlük Rapor", "analytics", "/Raporlar/Gunluk")
        ],
        DemoRole.Admin =>
        [
            new("kullanicilar", "Kullanıcılar", "group", "/Admin/Kullanicilar"),
            new("tanim-ice-aktarma", "Toplu İçe Aktarma", "upload_file", "/TanimVerileri/IceAktarma", "Tanım Verileri"),
            new("tanim-lokasyonlar", "Lokasyonlar", "location_on", "/TanimVerileri/Lokasyonlar", "Tanım Verileri"),
            new("tanim-is-kirilimi", "İş Kırılımı", "account_tree", "/TanimVerileri/IsKirilimi", "Tanım Verileri")
        ],
        _ => []
    };

    public static DemoRole ParseRole(string? value) =>
        Enum.TryParse<DemoRole>(value, ignoreCase: true, out var role) ? role : DemoRole.TeknikOfis;
}
