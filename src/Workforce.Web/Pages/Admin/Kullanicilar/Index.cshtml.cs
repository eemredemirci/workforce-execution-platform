namespace Workforce.Web.Pages.Admin.Kullanicilar;

public class IndexModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("kullanicilar", showSearch: true);
        ViewData["PageHeaderTitle"] = "Kullanıcılar";
        ViewData["PageHeaderSubtitle"] = "Sistem erişimi olan tüm personelin yönetimi.";
        ViewData["ShowNewUserButton"] = true;
    }
}
