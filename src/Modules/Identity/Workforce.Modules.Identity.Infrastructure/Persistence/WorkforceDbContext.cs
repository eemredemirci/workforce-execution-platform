using Microsoft.EntityFrameworkCore;
using Workforce.Modules.Identity.Domain.Entities;
using Workforce.Modules.Identity.Domain.Validation;

namespace Workforce.Modules.Identity.Infrastructure.Persistence;

public class WorkforceDbContext(DbContextOptions<WorkforceDbContext> options) : DbContext(options)
{
    public DbSet<Role> Roles => Set<Role>();

    public DbSet<User> Users => Set<User>();

    public DbSet<UserScope> UserScopes => Set<UserScope>();

    protected override void OnModelCreating(ModelBuilder modelBuilder)
    {
        modelBuilder.ApplyConfigurationsFromAssembly(typeof(WorkforceDbContext).Assembly);
    }

    public override async Task<int> SaveChangesAsync(CancellationToken cancellationToken = default)
    {
        await ValidateUserScopeRoleCompatibilityAsync(cancellationToken);
        return await base.SaveChangesAsync(cancellationToken);
    }

    public override int SaveChanges()
    {
        ValidateUserScopeRoleCompatibility();
        return base.SaveChanges();
    }

    private async Task ValidateUserScopeRoleCompatibilityAsync(CancellationToken cancellationToken)
    {
        foreach (var entry in ChangeTracker.Entries<UserScope>()
                     .Where(e => e.State is EntityState.Added or EntityState.Modified))
        {
            var roleCode = entry.Entity.User?.RoleCode
                ?? await Users.AsNoTracking()
                    .Where(u => u.Id == entry.Entity.UserId)
                    .Select(u => u.RoleCode)
                    .FirstOrDefaultAsync(cancellationToken);

            if (roleCode is not null)
            {
                UserScopeRoleValidator.Validate(roleCode, entry.Entity.ScopeType);
            }
        }
    }

    private void ValidateUserScopeRoleCompatibility()
    {
        foreach (var entry in ChangeTracker.Entries<UserScope>()
                     .Where(e => e.State is EntityState.Added or EntityState.Modified))
        {
            var roleCode = entry.Entity.User?.RoleCode
                ?? Users.AsNoTracking()
                    .Where(u => u.Id == entry.Entity.UserId)
                    .Select(u => u.RoleCode)
                    .FirstOrDefault();

            if (roleCode is not null)
            {
                UserScopeRoleValidator.Validate(roleCode, entry.Entity.ScopeType);
            }
        }
    }
}
