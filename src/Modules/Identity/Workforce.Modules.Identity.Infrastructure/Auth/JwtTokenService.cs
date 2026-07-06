using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;
using System.Text;
using Microsoft.Extensions.Options;
using Microsoft.IdentityModel.Tokens;
using Workforce.Modules.Identity.Application.Abstractions;

namespace Workforce.Modules.Identity.Infrastructure.Auth;

public sealed class JwtTokenService(IOptions<JwtSettings> options) : IJwtTokenService
{
    private readonly JwtSettings _settings = options.Value;

    public (string Token, DateTimeOffset ExpiresAt) CreateToken(
        Guid userId,
        string email,
        string roleCode,
        IReadOnlyList<string> kkkScopes,
        IReadOnlyList<string> crewRegionScopes,
        IReadOnlyList<string> projectScopes)
    {
        var expiresAt = DateTimeOffset.UtcNow.AddMinutes(_settings.ExpirationMinutes);
        var claims = new List<Claim>
        {
            new(JwtRegisteredClaimNames.Sub, userId.ToString()),
            new(AuthClaimTypes.Email, email),
            new(AuthClaimTypes.Role, roleCode)
        };

        claims.AddRange(kkkScopes.Select(v => new Claim(AuthClaimTypes.Kkk, v)));
        claims.AddRange(crewRegionScopes.Select(v => new Claim(AuthClaimTypes.CrewRegion, v)));
        claims.AddRange(projectScopes.Select(v => new Claim(AuthClaimTypes.Project, v)));

        var key = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(_settings.Secret));
        var credentials = new SigningCredentials(key, SecurityAlgorithms.HmacSha256);

        var token = new JwtSecurityToken(
            issuer: _settings.Issuer,
            audience: _settings.Audience,
            claims: claims,
            notBefore: DateTime.UtcNow,
            expires: expiresAt.UtcDateTime,
            signingCredentials: credentials);

        return (new JwtSecurityTokenHandler().WriteToken(token), expiresAt);
    }
}
