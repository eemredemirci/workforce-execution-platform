using System.ComponentModel.DataAnnotations;
using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Routing;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Microsoft.Extensions.Options;
using Workforce.Modules.Identity.Application.Abstractions;
using Workforce.Modules.Identity.Application.Authorization;
using Workforce.Modules.Identity.Infrastructure.Auth;
using Workforce.Modules.Identity.Infrastructure.Authorization;

namespace Workforce.Modules.Identity.Infrastructure.Endpoints;

public static class AuthEndpoints
{
    private const string GenericLoginError = "Geçersiz e-posta veya şifre.";

    public static IEndpointRouteBuilder MapIdentityAuthEndpoints(this IEndpointRouteBuilder app)
    {
        var env = app.ServiceProvider.GetRequiredService<IHostEnvironment>();
        var group = app.MapGroup("/api/auth");

        group.MapPost("/login", LoginAsync)
            .AllowAnonymous();

        group.MapGet("/me", GetCurrentUserAsync)
            .RequireAuthorization();

        group.MapPost("/logout", LogoutAsync)
            .RequireAuthorization();

        // Doğrulama uçları yalnızca Development — production attack surface'e eklenmez
        if (env.IsDevelopment())
        {
            group.MapGet("/probe/admin", () => Results.Ok(new { status = "authorized" }))
                .RequireAuthorization(WorkforceAuthorizationPolicies.Admin);

            group.MapGet("/probe/scope", ProbeScopeAsync)
                .RequireAuthorization();

            group.MapGet("/probe/user-scopes", ListVisibleUserScopesAsync)
                .RequireAuthorization();
        }

        return app;
    }

    private static async Task<IResult> LoginAsync(
        [FromBody] LoginRequest request,
        HttpContext httpContext,
        IAuthService authService,
        IOptions<JwtSettings> jwtOptions,
        IHostEnvironment environment,
        CancellationToken cancellationToken)
    {
        if (request is null
            || string.IsNullOrWhiteSpace(request.Email)
            || string.IsNullOrWhiteSpace(request.Password))
        {
            return Results.Json(new { message = GenericLoginError }, statusCode: StatusCodes.Status401Unauthorized);
        }

        var email = request.Email.Trim();
        if (!new EmailAddressAttribute().IsValid(email))
        {
            return Results.Json(new { message = GenericLoginError }, statusCode: StatusCodes.Status401Unauthorized);
        }

        var result = await authService.LoginAsync(email, request.Password, cancellationToken);
        if (result is null)
        {
            return Results.Json(new { message = GenericLoginError }, statusCode: StatusCodes.Status401Unauthorized);
        }

        var client = httpContext.Request.Headers[AuthClaimTypes.ClientHeaderName].FirstOrDefault()?.Trim();
        var isWebClient = string.Equals(client, "web", StringComparison.OrdinalIgnoreCase);

        if (isWebClient)
        {
            AppendAuthCookie(httpContext, result.Token, result.ExpiresAt, jwtOptions.Value, environment);
            return Results.Json(new LoginResponseWeb { ExpiresAt = result.ExpiresAt });
        }

        return Results.Json(new LoginResponseMobile
        {
            Token = result.Token,
            ExpiresAt = result.ExpiresAt
        });
    }

    private static IResult GetCurrentUserAsync(ICurrentUser currentUser)
    {
        if (!currentUser.IsAuthenticated || currentUser.UserId is null)
        {
            return Results.Unauthorized();
        }

        return Results.Json(new CurrentUserResponse
        {
            Id = currentUser.UserId.Value,
            Email = currentUser.Email ?? string.Empty,
            Role = currentUser.RoleCode ?? string.Empty,
            Scopes = new CurrentUserScopesResponse
            {
                Kkk = currentUser.KkkScopes,
                CrewRegion = currentUser.CrewRegionScopes,
                Project = currentUser.ProjectScopes
            }
        });
    }

    private static IResult LogoutAsync(HttpContext httpContext, IHostEnvironment environment)
    {
        httpContext.Response.Cookies.Delete(AuthClaimTypes.AuthCookieName, new CookieOptions
        {
            HttpOnly = true,
            Secure = !environment.IsDevelopment(),
            SameSite = SameSiteMode.Lax,
            Path = "/"
        });

        return Results.NoContent();
    }

    private static IResult ProbeScopeAsync(
        string? crewRegion,
        string? kkk,
        string? project,
        IScopeAuthorizer scopeAuthorizer)
    {
        var hasCrewRegion = !string.IsNullOrWhiteSpace(crewRegion);
        var hasKkk = !string.IsNullOrWhiteSpace(kkk);
        var hasProject = !string.IsNullOrWhiteSpace(project);

        if (!hasCrewRegion && !hasKkk && !hasProject)
        {
            return Results.BadRequest(new { message = "En az bir kapsam parametresi gerekli: crewRegion, kkk veya project." });
        }

        try
        {
            if (hasCrewRegion)
            {
                scopeAuthorizer.EnsureCrewRegion(crewRegion!);
            }

            if (hasKkk)
            {
                scopeAuthorizer.EnsureKkk(kkk!);
            }

            if (hasProject)
            {
                scopeAuthorizer.EnsureProject(project!);
            }

            return Results.Ok(new { status = "authorized" });
        }
        catch (ScopeAuthorizationException)
        {
            return ForbiddenResultHelper.Forbidden();
        }
    }

    private static async Task<IResult> ListVisibleUserScopesAsync(
        IUserScopeQueryService queryService,
        CancellationToken cancellationToken)
    {
        var scopes = await queryService.ListVisibleScopesAsync(cancellationToken);
        return Results.Json(scopes);
    }

    private static void AppendAuthCookie(
        HttpContext httpContext,
        string token,
        DateTimeOffset expiresAt,
        JwtSettings jwtSettings,
        IHostEnvironment environment)
    {
        httpContext.Response.Cookies.Append(
            AuthClaimTypes.AuthCookieName,
            token,
            new CookieOptions
            {
                HttpOnly = true,
                Secure = !environment.IsDevelopment(),
                SameSite = SameSiteMode.Lax,
                Expires = expiresAt,
                Path = "/"
            });
    }

    public sealed class LoginRequest
    {
        [Required]
        [EmailAddress]
        public string Email { get; set; } = string.Empty;

        [Required]
        public string Password { get; set; } = string.Empty;
    }

    public sealed class LoginResponseMobile
    {
        public string Token { get; set; } = string.Empty;
        public DateTimeOffset ExpiresAt { get; set; }
    }

    public sealed class LoginResponseWeb
    {
        public DateTimeOffset ExpiresAt { get; set; }
    }

    public sealed class CurrentUserResponse
    {
        public Guid Id { get; set; }
        public string Email { get; set; } = string.Empty;
        public string Role { get; set; } = string.Empty;
        public CurrentUserScopesResponse Scopes { get; set; } = new();
    }

    public sealed class CurrentUserScopesResponse
    {
        public IReadOnlyList<string> Kkk { get; set; } = [];
        public IReadOnlyList<string> CrewRegion { get; set; } = [];
        public IReadOnlyList<string> Project { get; set; } = [];
    }
}
