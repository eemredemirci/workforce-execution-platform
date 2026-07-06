namespace Workforce.Web.Pages.Raporlar;

public class GunlukModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("gunluk-rapor");
        ViewData["PageHeaderTitle"] = "Günlük Operasyon Raporu";
        ViewData["PageHeaderSubtitle"] = "05/07/2026 — KPI özeti ve detay tablo.";
    }
}
