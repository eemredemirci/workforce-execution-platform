using Microsoft.EntityFrameworkCore;
using Workforce.Modules.Identity.Application.Abstractions;
using Workforce.Modules.Identity.Domain.Constants;
using Workforce.Modules.Identity.Domain.Enums;
using Workforce.Modules.Identity.Infrastructure.Persistence;

namespace Workforce.Modules.Identity.Infrastructure.Authorization;

/// <summary>
/// Referans handler: user_scopes listesi ICurrentUser kapsamına göre filtrelenir (Admin tümünü görür).
/// </summary>
public sealed class UserScopeQueryService(
    WorkforceDbContext dbContext,
    ICurrentUser currentUser) : IUserScopeQueryService
{
    public async Task<IReadOnlyList<UserScopeListItem>> ListVisibleScopesAsync(
        CancellationToken cancellationToken = default)
    {
        var query = dbContext.UserScopes.AsNoTracking();

        if (!IsAdmin())
        {
            query = query.Where(s =>
                (s.ScopeType == ScopeType.Kkk && currentUser.KkkScopes.Contains(s.Kkk!))
                || (s.ScopeType == ScopeType.CrewRegion && currentUser.CrewRegionScopes.Contains(s.CrewRegion!))
                || (s.ScopeType == ScopeType.Project && currentUser.ProjectScopes.Contains(s.ProjectCode!)));
        }

        return await query
            .OrderBy(s => s.UserId)
            .ThenBy(s => s.ScopeType)
            .Select(s => new UserScopeListItem(
                s.Id,
                s.UserId,
                s.ScopeType.ToString(),
                s.Kkk,
                s.CrewRegion,
                s.ProjectCode))
            .ToListAsync(cancellationToken);
    }

    private bool IsAdmin() =>
        currentUser.IsAuthenticated
        && string.Equals(currentUser.RoleCode, RoleCodes.Admin, StringComparison.Ordinal);
}
