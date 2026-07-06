namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// JWT claim türleri — OpenAPI CurrentUser.scopes ile uyumlu.
/// </summary>
public static class AuthClaimTypes
{
    public const string Email = "email";
    public const string Role = "role";
    public const string Kkk = "kkk";
    public const string CrewRegion = "crew_region";
    public const string Project = "project";

    public const string AuthCookieName = "workforce_auth";
    public const string ClientHeaderName = "X-Client";
}
