using Workforce.Modules.Identity.Domain.Constants;
using Workforce.Modules.Identity.Domain.Entities;
using Workforce.Modules.Identity.Domain.Enums;

namespace Workforce.Modules.Identity.Infrastructure.Persistence.Seed;

/// <summary>
/// Story 1.3 minimal doğrulama seed — login smoke için sabit dev kullanıcıları.
/// </summary>
internal static class DevUserSeed
{
    public static readonly Guid AdminUserId = Guid.Parse("a1111111-1111-1111-1111-111111111111");
    public static readonly Guid TeknikUserId = Guid.Parse("a2222222-2222-2222-2222-222222222222");
    public static readonly Guid TeknikScopeId = Guid.Parse("a3333333-3333-3333-3333-333333333333");
    public static readonly Guid UstaBasiUserId = Guid.Parse("a4444444-4444-4444-4444-444444444444");
    public static readonly Guid UstaBasiScopeId = Guid.Parse("a5555555-5555-5555-5555-555555555555");

    public const string AdminEmail = "dev.admin@workforce.local";
    public const string TeknikEmail = "dev.teknik@workforce.local";
    public const string UstaBasiEmail = "dev.ustabasi@workforce.local";

    // Workforce.Dev123! — IPasswordHasher sabit salt ile üretildi (dev seed)
    public const string PasswordHash =
        "AQAAAAIAAYagAAAAEEPks+huiYyo5hGK5/Vvn/TAq+PlHzxdaSjHcQyFDbn6xGCUE6F/9CTCWIFp8yyDFw==";

    public static User AdminUser => new()
    {
        Id = AdminUserId,
        Email = AdminEmail,
        PasswordHash = PasswordHash,
        RoleCode = RoleCodes.Admin
    };

    public static User TeknikUser => new()
    {
        Id = TeknikUserId,
        Email = TeknikEmail,
        PasswordHash = PasswordHash,
        RoleCode = RoleCodes.TeknikOfis
    };

    public static User UstaBasiUser => new()
    {
        Id = UstaBasiUserId,
        Email = UstaBasiEmail,
        PasswordHash = PasswordHash,
        RoleCode = RoleCodes.UstaBasi
    };

    public static UserScope TeknikCrewRegionScope => new()
    {
        Id = TeknikScopeId,
        UserId = TeknikUserId,
        ScopeType = ScopeType.CrewRegion,
        CrewRegion = "Kuzey"
    };

    public static UserScope UstaBasiKkkScope => new()
    {
        Id = UstaBasiScopeId,
        UserId = UstaBasiUserId,
        ScopeType = ScopeType.Kkk,
        Kkk = "KKK-01"
    };
}
