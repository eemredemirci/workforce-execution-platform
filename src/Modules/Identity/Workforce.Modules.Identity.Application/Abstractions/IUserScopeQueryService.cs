namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// Epic 2+ için referans desen: user_scopes listesi ICurrentUser kapsamına göre filtrelenir.
/// </summary>
public interface IUserScopeQueryService
{
    Task<IReadOnlyList<UserScopeListItem>> ListVisibleScopesAsync(CancellationToken cancellationToken = default);
}

public sealed record UserScopeListItem(
    Guid Id,
    Guid UserId,
    string ScopeType,
    string? Kkk,
    string? CrewRegion,
    string? ProjectCode);
