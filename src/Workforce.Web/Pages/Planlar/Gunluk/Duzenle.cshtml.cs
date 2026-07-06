namespace Workforce.Web.Pages.Planlar.Gunluk;

public class DuzenleModel : DemoPageModel
{
    public void OnGet()
    {
        SetupShell("gunluk-planlar");
        ViewData["PageHeaderTitle"] = "Günlük Plan Düzenleme";
        ViewData["PageHeaderSubtitle"] = "06/07/2026 — KKK-001";
        ViewData["ModalId"] = "publish-modal";
        ViewData["ModalTitle"] = "Yayınlama Onayı";
        ViewData["ModalMessage"] = "2 satır Usta Başı'na atanacak. Emin misiniz?";
        ViewData["ModalConfirmLabel"] = "Yayınla";
    }
}
