using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using Workforce.Modules.Identity.Domain.Entities;
using Workforce.Modules.Identity.Domain.Enums;
using Workforce.Modules.Identity.Infrastructure.Persistence.Seed;

namespace Workforce.Modules.Identity.Infrastructure.Persistence.Configurations;

public class UserScopeConfiguration : IEntityTypeConfiguration<UserScope>
{
    public void Configure(EntityTypeBuilder<UserScope> builder)
    {
        builder.ToTable("user_scopes", t => t.HasCheckConstraint(
            "ck_user_scopes_single_value",
            """
            (scope_type = 0 AND kkk IS NOT NULL AND length(trim(kkk)) > 0 AND crew_region IS NULL AND project_code IS NULL) OR
            (scope_type = 1 AND kkk IS NULL AND crew_region IS NOT NULL AND length(trim(crew_region)) > 0 AND project_code IS NULL) OR
            (scope_type = 2 AND kkk IS NULL AND crew_region IS NULL AND project_code IS NOT NULL AND length(trim(project_code)) > 0)
            """));

        builder.HasKey(s => s.Id);

        builder.Property(s => s.Id)
            .HasColumnName("id");

        builder.Property(s => s.UserId)
            .HasColumnName("user_id");

        builder.Property(s => s.ScopeType)
            .HasColumnName("scope_type")
            .HasConversion<int>();

        builder.Property(s => s.Kkk)
            .HasColumnName("kkk")
            .HasMaxLength(20);

        builder.Property(s => s.CrewRegion)
            .HasColumnName("crew_region")
            .HasMaxLength(64);

        builder.Property(s => s.ProjectCode)
            .HasColumnName("project_code")
            .HasMaxLength(32);

        builder.HasOne(s => s.User)
            .WithMany(u => u.Scopes)
            .HasForeignKey(s => s.UserId)
            .OnDelete(DeleteBehavior.Cascade);

        builder.HasIndex(s => s.UserId)
            .HasDatabaseName("IX_user_scopes_user_id");

        builder.HasIndex(s => new { s.UserId, s.ScopeType, s.Kkk })
            .IsUnique()
            .HasFilter("kkk IS NOT NULL")
            .HasDatabaseName("ux_user_scopes_user_kkk");

        builder.HasIndex(s => new { s.UserId, s.ScopeType, s.CrewRegion })
            .IsUnique()
            .HasFilter("crew_region IS NOT NULL")
            .HasDatabaseName("ux_user_scopes_user_crew_region");

        builder.HasIndex(s => new { s.UserId, s.ScopeType, s.ProjectCode })
            .IsUnique()
            .HasFilter("project_code IS NOT NULL")
            .HasDatabaseName("ux_user_scopes_user_project");

        builder.HasIndex(s => s.Kkk)
            .HasDatabaseName("ix_user_scopes_kkk");

        builder.HasIndex(s => s.CrewRegion)
            .HasDatabaseName("ix_user_scopes_crew_region");

        builder.HasIndex(s => s.ProjectCode)
            .HasDatabaseName("ix_user_scopes_project_code");

        builder.HasData(DevUserSeed.TeknikCrewRegionScope, DevUserSeed.UstaBasiKkkScope);
    }
}
