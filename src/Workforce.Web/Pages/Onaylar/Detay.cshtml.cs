using Workforce.Web.Demo;

namespace Workforce.Web.Pages.Onaylar;

public class DetayModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("onaylar");
        ViewData["Title"] = "Onay Detayı";
        ViewData["DetailTitle"] = "Onay Detayı";
        ViewData["DetailBadge"] = "#W-07";
        ViewData["DetailBackPage"] = "/Onaylar";
    }
}
