namespace Workforce.Web.Pages.TanimVerileri;

public class IsKirilimiModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("tanim-is-kirilimi");
        ViewData["PageHeaderTitle"] = "İş Kırılımı (TOW)";
        ViewData["PageHeaderSubtitle"] = "İş türü cascade verisi — salt okunur.";
    }
}
