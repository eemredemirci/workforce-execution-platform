namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// JWT üretimi portu — Infrastructure implementasyonu.
/// </summary>
public interface IJwtTokenService
{
    (string Token, DateTimeOffset ExpiresAt) CreateToken(
        Guid userId,
        string email,
        string roleCode,
        IReadOnlyList<string> kkkScopes,
        IReadOnlyList<string> crewRegionScopes,
        IReadOnlyList<string> projectScopes);
}
