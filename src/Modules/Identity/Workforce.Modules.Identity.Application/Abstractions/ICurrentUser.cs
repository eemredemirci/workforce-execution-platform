namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// Oturum açmış kullanıcı bilgisi — JWT claim'lerinden okunur (AD-15).
/// </summary>
public interface ICurrentUser
{
    bool IsAuthenticated { get; }

    Guid? UserId { get; }

    string? Email { get; }

    string? RoleCode { get; }

    IReadOnlyList<string> KkkScopes { get; }

    IReadOnlyList<string> CrewRegionScopes { get; }

    IReadOnlyList<string> ProjectScopes { get; }
}
