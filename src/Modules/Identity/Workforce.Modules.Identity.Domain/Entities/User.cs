namespace Workforce.Modules.Identity.Domain.Entities;

public class User
{
    public Guid Id { get; set; }

    public string Email { get; set; } = string.Empty;

    public string PasswordHash { get; set; } = string.Empty;

    public string RoleCode { get; set; } = string.Empty;

    public Role Role { get; set; } = null!;

    public ICollection<UserScope> Scopes { get; set; } = [];
}
