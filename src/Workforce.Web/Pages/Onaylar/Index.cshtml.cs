using Workforce.Web.Demo;

namespace Workforce.Web.Pages.Onaylar;

public class IndexModel : DemoPageModel
{
    public IReadOnlyList<DemoApprovalRow> Rows => DemoData.ApprovalRows;

    public void OnGet()
    {
        SetupShell("onaylar", showSearch: true);
        ViewData["PageHeaderTitle"] = "Onay Listesi";
        ViewData["PageHeaderSubtitle"] = "Saha Şefi yetkisindeki bekleyen onay işlemleri.";
    }
}
