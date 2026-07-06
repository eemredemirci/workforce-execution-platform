using Workforce.Web.Demo;

namespace Workforce.Web.Pages.Planlar;

public class GunlukModel : DemoPageModel
{
    public IReadOnlyList<DemoDailyPlanRow> Rows => DemoData.DailyPlanRows;

    public void OnGet()
    {
        SetupShell("gunluk-planlar");
        ViewData["PageHeaderTitle"] = "Günlük Planlar";
        ViewData["PageHeaderSubtitle"] = "Sahadaki günlük iş kalemlerini yönetin ve takip edin.";
    }
}
