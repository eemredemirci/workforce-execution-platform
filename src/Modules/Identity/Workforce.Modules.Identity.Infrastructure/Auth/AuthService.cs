using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Workforce.Modules.Identity.Application.Abstractions;
using Workforce.Modules.Identity.Domain.Entities;
using Workforce.Modules.Identity.Domain.Enums;
using Workforce.Modules.Identity.Infrastructure.Persistence;

namespace Workforce.Modules.Identity.Infrastructure.Auth;

public sealed class AuthService(
    WorkforceDbContext dbContext,
    IPasswordHasher<User> passwordHasher,
    IJwtTokenService jwtTokenService) : IAuthService
{
    public async Task<LoginResult?> LoginAsync(
        string email,
        string password,
        CancellationToken cancellationToken = default)
    {
        var normalizedEmail = email.Trim().ToLowerInvariant();

        var user = await dbContext.Users
            .AsNoTracking()
            .Include(u => u.Scopes)
            .FirstOrDefaultAsync(
                u => u.Email.ToLower() == normalizedEmail,
                cancellationToken);

        if (user is null)
        {
            return null;
        }

        var verification = passwordHasher.VerifyHashedPassword(user, user.PasswordHash, password);
        if (verification == PasswordVerificationResult.Failed)
        {
            return null;
        }

        var kkkScopes = user.Scopes
            .Where(s => s.ScopeType == ScopeType.Kkk && s.Kkk is not null)
            .Select(s => s.Kkk!)
            .ToList();

        var crewRegionScopes = user.Scopes
            .Where(s => s.ScopeType == ScopeType.CrewRegion && s.CrewRegion is not null)
            .Select(s => s.CrewRegion!)
            .ToList();

        var projectScopes = user.Scopes
            .Where(s => s.ScopeType == ScopeType.Project && s.ProjectCode is not null)
            .Select(s => s.ProjectCode!)
            .ToList();

        var (token, expiresAt) = jwtTokenService.CreateToken(
            user.Id,
            user.Email,
            user.RoleCode,
            kkkScopes,
            crewRegionScopes,
            projectScopes);

        return new LoginResult(
            user.Id,
            user.Email,
            user.RoleCode,
            kkkScopes,
            crewRegionScopes,
            projectScopes,
            token,
            expiresAt);
    }
}
