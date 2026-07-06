using Workforce.Modules.Identity.Application.Abstractions;
using Workforce.Modules.Identity.Domain.Constants;

namespace Workforce.Modules.Identity.Infrastructure.Authorization;

/// <summary>
/// ICurrentUser claim'lerine göre kapsam doğrulaması; Admin tüm kontrolleri atlar.
/// </summary>
public sealed class ScopeAuthorizer(ICurrentUser currentUser) : IScopeAuthorizer
{
    public void EnsureKkk(string kkk)
    {
        if (IsAdminBypass())
        {
            return;
        }

        if (string.IsNullOrWhiteSpace(kkk)
            || !currentUser.KkkScopes.Contains(kkk.Trim(), StringComparer.Ordinal))
        {
            throw new ScopeAuthorizationException();
        }
    }

    public void EnsureCrewRegion(string crewRegion)
    {
        if (IsAdminBypass())
        {
            return;
        }

        if (string.IsNullOrWhiteSpace(crewRegion)
            || !currentUser.CrewRegionScopes.Contains(crewRegion.Trim(), StringComparer.Ordinal))
        {
            throw new ScopeAuthorizationException();
        }
    }

    public void EnsureProject(string projectCode)
    {
        if (IsAdminBypass())
        {
            return;
        }

        if (string.IsNullOrWhiteSpace(projectCode)
            || !currentUser.ProjectScopes.Contains(projectCode.Trim(), StringComparer.Ordinal))
        {
            throw new ScopeAuthorizationException();
        }
    }

    private bool IsAdminBypass() =>
        currentUser.IsAuthenticated
        && string.Equals(currentUser.RoleCode, RoleCodes.Admin, StringComparison.Ordinal);
}
