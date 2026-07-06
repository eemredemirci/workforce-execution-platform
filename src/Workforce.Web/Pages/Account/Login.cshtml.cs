using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;
using Workforce.Web.Demo;

namespace Workforce.Web.Pages.Account;

[IgnoreAntiforgeryToken]
public class LoginModel : DemoPageModel
{
    private readonly DemoRoleService _demoRoles;

    public LoginModel(DemoRoleService demoRoles)
    {
        _demoRoles = demoRoles;
    }

    [BindProperty]
    public DemoRole Role { get; set; } = DemoRole.TeknikOfis;

    public void OnGet()
    {
        Role = CurrentRole;
    }

    public IActionResult OnPost()
    {
        _demoRoles.SetRole(HttpContext, Role);
        return Redirect(DemoNavConfig.GetDefaultPage(Role));
    }
}
