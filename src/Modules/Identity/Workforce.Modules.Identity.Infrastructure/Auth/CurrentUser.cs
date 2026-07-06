using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using Microsoft.AspNetCore.Http;
using Workforce.Modules.Identity.Application.Abstractions;

namespace Workforce.Modules.Identity.Infrastructure.Auth;

/// <summary>
/// HttpContext.User claim okuyucu — JWT middleware sonrası kullanılır.
/// </summary>
public sealed class CurrentUser(IHttpContextAccessor httpContextAccessor) : ICurrentUser
{
    private ClaimsPrincipal? Principal => httpContextAccessor.HttpContext?.User;

    public bool IsAuthenticated => Principal?.Identity?.IsAuthenticated == true;

    public Guid? UserId
    {
        get
        {
            var sub = Principal?.FindFirstValue(ClaimTypes.NameIdentifier)
                ?? Principal?.FindFirstValue(JwtRegisteredClaimNames.Sub);
            return Guid.TryParse(sub, out var id) ? id : null;
        }
    }

    public string? Email =>
        FindClaim(AuthClaimTypes.Email, ClaimTypes.Email, JwtRegisteredClaimNames.Email);

    public string? RoleCode =>
        FindClaim(AuthClaimTypes.Role, ClaimTypes.Role, "role");

    public IReadOnlyList<string> KkkScopes =>
        Principal?.FindAll(AuthClaimTypes.Kkk).Select(c => c.Value).ToList() ?? [];

    public IReadOnlyList<string> CrewRegionScopes =>
        Principal?.FindAll(AuthClaimTypes.CrewRegion).Select(c => c.Value).ToList() ?? [];

    public IReadOnlyList<string> ProjectScopes =>
        Principal?.FindAll(AuthClaimTypes.Project).Select(c => c.Value).ToList() ?? [];

    private string? FindClaim(params string[] claimTypes)
    {
        if (Principal is null)
        {
            return null;
        }

        foreach (var claimType in claimTypes)
        {
            var value = Principal.FindFirstValue(claimType);
            if (!string.IsNullOrEmpty(value))
            {
                return value;
            }
        }

        return null;
    }
}
