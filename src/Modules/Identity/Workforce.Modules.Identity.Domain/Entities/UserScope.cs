using Workforce.Modules.Identity.Domain.Enums;

namespace Workforce.Modules.Identity.Domain.Entities;

public class UserScope
{
    public Guid Id { get; set; }

    public Guid UserId { get; set; }

    public ScopeType ScopeType { get; set; }

    public string? Kkk { get; set; }

    public string? CrewRegion { get; set; }

    public string? ProjectCode { get; set; }

    public User User { get; set; } = null!;
}
