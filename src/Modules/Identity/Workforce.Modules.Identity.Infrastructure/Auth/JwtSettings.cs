namespace Workforce.Modules.Identity.Infrastructure.Auth;

/// <summary>
/// Jwt bölümü — appsettings veya Jwt__* ortam değişkenleri.
/// </summary>
public sealed class JwtSettings
{
    public const string SectionName = "Jwt";

    public string Issuer { get; set; } = "workforce-api";

    public string Audience { get; set; } = "workforce-clients";

    public string Secret { get; set; } = string.Empty;

    public int ExpirationMinutes { get; set; } = 480;
}
