namespace Workforce.Web.Pages.TanimVerileri;

public class LokasyonlarModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("tanim-lokasyonlar");
        ViewData["PageHeaderTitle"] = "Lokasyon Listesi";
        ViewData["PageHeaderSubtitle"] = "KKK ve saha lokasyon tanımları (salt okunur — güncelleme içe aktarma ile).";
    }
}
