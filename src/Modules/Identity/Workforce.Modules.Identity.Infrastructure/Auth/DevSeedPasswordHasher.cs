using Microsoft.AspNetCore.Identity;
using Workforce.Modules.Identity.Domain.Entities;

namespace Workforce.Modules.Identity.Infrastructure.Auth;

/// <summary>
/// Dev seed migration için sabit şifre hash üretici.
/// </summary>
internal static class DevSeedPasswordHasher
{
    public const string DevPassword = "Workforce.Dev123!";

    public static string HashPassword()
    {
        var hasher = new PasswordHasher<User>();
        return hasher.HashPassword(new User(), DevPassword);
    }
}
