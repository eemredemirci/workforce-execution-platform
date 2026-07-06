namespace Workforce.Modules.Identity.Domain.Constants;

/// <summary>
/// OpenAPI CurrentUser.role enum ile uyumlu rol kodları (AD-16).
/// </summary>
public static class RoleCodes
{
    public const string TeknikOfis = "TeknikOfis";
    public const string UstaBasi = "UstaBasi";
    public const string SahaSefi = "SahaSefi";
    public const string ProjeMuduru = "ProjeMuduru";
    public const string Admin = "Admin";

    public static readonly IReadOnlyList<string> All =
    [
        TeknikOfis,
        UstaBasi,
        SahaSefi,
        ProjeMuduru,
        Admin
    ];
}
