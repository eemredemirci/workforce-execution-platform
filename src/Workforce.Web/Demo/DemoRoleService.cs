namespace Workforce.Web.Demo;

public class DemoRoleService
{
    public DemoRole GetRole(HttpContext context)
    {
        if (context.Request.Cookies.TryGetValue(DemoNavConfig.CookieName, out var value))
        {
            return DemoNavConfig.ParseRole(value);
        }

        return DemoRole.TeknikOfis;
    }

    public void SetRole(HttpContext context, DemoRole role)
    {
        context.Response.Cookies.Append(
            DemoNavConfig.CookieName,
            role.ToString(),
            new CookieOptions
            {
                HttpOnly = true,
                IsEssential = true,
                SameSite = SameSiteMode.Lax,
                MaxAge = TimeSpan.FromDays(30)
            });
    }
}
