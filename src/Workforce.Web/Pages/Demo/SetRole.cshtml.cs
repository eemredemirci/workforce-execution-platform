using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Workforce.Web.Demo;

namespace Workforce.Web.Pages.Demo;

[IgnoreAntiforgeryToken]
public class SetRoleModel : PageModel
{
    private readonly DemoRoleService _demoRoles;

    public SetRoleModel(DemoRoleService demoRoles)
    {
        _demoRoles = demoRoles;
    }

    public IActionResult OnPost(DemoRole role)
    {
        _demoRoles.SetRole(HttpContext, role);
        return Redirect(DemoNavConfig.GetDefaultPage(role));
    }
}
