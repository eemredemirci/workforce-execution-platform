using Workforce.Modules.Identity.Domain.Constants;

namespace Workforce.Modules.Identity.Application.Authorization;

/// <summary>
/// Rol bazlı authorization policy adları — RoleCodes ile birebir hizalı.
/// </summary>
public static class WorkforceAuthorizationPolicies
{
    public const string Admin = RoleCodes.Admin;
    public const string TeknikOfis = RoleCodes.TeknikOfis;
    public const string UstaBasi = RoleCodes.UstaBasi;
    public const string SahaSefi = RoleCodes.SahaSefi;
    public const string ProjeMuduru = RoleCodes.ProjeMuduru;
}
