namespace Workforce.Web.Pages.Admin.Kullanicilar;

public class OlusturModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("kullanicilar");
        ViewData["PageHeaderTitle"] = "Yeni Kullanıcı Oluştur";
        ViewData["PageHeaderSubtitle"] = "Sistem erişimi ve kapsam ataması.";
    }
}
