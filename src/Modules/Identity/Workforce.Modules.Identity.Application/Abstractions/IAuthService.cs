namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// Kimlik doğrulama use-case portu.
/// </summary>
public interface IAuthService
{
    Task<LoginResult?> LoginAsync(string email, string password, CancellationToken cancellationToken = default);
}

public sealed record LoginResult(
    Guid UserId,
    string Email,
    string RoleCode,
    IReadOnlyList<string> KkkScopes,
    IReadOnlyList<string> CrewRegionScopes,
    IReadOnlyList<string> ProjectScopes,
    string Token,
    DateTimeOffset ExpiresAt);
