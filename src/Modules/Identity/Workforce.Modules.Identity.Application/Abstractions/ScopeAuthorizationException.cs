namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// Kapsam yetkisi yok — endpoint 403 döndürür.
/// </summary>
public sealed class ScopeAuthorizationException : Exception
{
    public const string DefaultMessage = "Bu sayfaya erişim yetkiniz yok";

    public ScopeAuthorizationException()
        : base(DefaultMessage)
    {
    }
}
