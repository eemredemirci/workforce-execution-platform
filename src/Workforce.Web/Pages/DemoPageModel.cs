using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Workforce.Web.Demo;

namespace Workforce.Web.Pages;

public abstract class DemoPageModel : PageModel
{
    protected DemoRoleService DemoRoles => HttpContext.RequestServices.GetRequiredService<DemoRoleService>();

    protected DemoRole CurrentRole => DemoRoles.GetRole(HttpContext);

    protected void SetupShell(string activeNav, bool showSearch = false)
    {
        var role = CurrentRole;
        ViewData["DemoRole"] = role;
        ViewData["ActiveNav"] = activeNav;
        ViewData["NavItems"] = DemoNavConfig.GetNavItems(role);
        ViewData["ShowSearch"] = showSearch;
        ViewData["CurrentUser"] = DemoData.GetUserForRole(role);
    }
}
