using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.RazorPages;

namespace Workforce.Web.Pages.Shell;

public class IndexModel : PageModel
{
    public IActionResult OnGet() => RedirectToPage("/Index");
}
