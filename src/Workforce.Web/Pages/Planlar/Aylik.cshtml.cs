namespace Workforce.Web.Pages.Planlar;

public class AylikModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("aylik-plan");
        ViewData["PageHeaderTitle"] = "Aylık Plan";
        ViewData["PageHeaderSubtitle"] = "Günlük hedef dağılımı ve aylık özet.";
    }
}
