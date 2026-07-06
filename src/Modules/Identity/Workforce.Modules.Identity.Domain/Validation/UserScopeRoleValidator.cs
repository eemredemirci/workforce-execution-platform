using Workforce.Modules.Identity.Domain.Constants;
using Workforce.Modules.Identity.Domain.Enums;

namespace Workforce.Modules.Identity.Domain.Validation;

/// <summary>
/// Rol–kapsam tipi uyumluluğu (kayıt sırasında doğrulanır).
/// </summary>
public static class UserScopeRoleValidator
{
    public static void Validate(string roleCode, ScopeType scopeType)
    {
        var allowed = roleCode switch
        {
            RoleCodes.UstaBasi => scopeType == ScopeType.Kkk,
            RoleCodes.TeknikOfis or RoleCodes.SahaSefi => scopeType == ScopeType.CrewRegion,
            RoleCodes.ProjeMuduru => scopeType == ScopeType.Project,
            RoleCodes.Admin => false,
            _ => false
        };

        if (!allowed)
        {
            throw new InvalidOperationException(
                $"Rol '{roleCode}' için kapsam tipi '{scopeType}' geçersiz.");
        }
    }
}
