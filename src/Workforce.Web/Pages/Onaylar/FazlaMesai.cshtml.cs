namespace Workforce.Web.Pages.Onaylar;

public class FazlaMesaiModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("fazla-mesai");
        ViewData["PageHeaderTitle"] = "Fazla Mesai Onayları";
        ViewData["PageHeaderSubtitle"] = "Proje Müdürü onayı bekleyen fazla mesai talepleri.";
    }
}
