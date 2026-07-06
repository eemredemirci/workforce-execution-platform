namespace Workforce.Web.Pages.TanimVerileri;

public class IceAktarmaModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("tanim-ice-aktarma");
        ViewData["PageHeaderTitle"] = "Toplu İçe Aktarma";
        ViewData["PageHeaderSubtitle"] = "Tanım verilerini Excel şablonu ile sisteme yükleyin.";
    }
}
