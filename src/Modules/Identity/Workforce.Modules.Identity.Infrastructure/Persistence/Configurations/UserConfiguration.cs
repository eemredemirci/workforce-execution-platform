using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using Workforce.Modules.Identity.Domain.Entities;
using Workforce.Modules.Identity.Infrastructure.Persistence.Seed;

namespace Workforce.Modules.Identity.Infrastructure.Persistence.Configurations;

public class UserConfiguration : IEntityTypeConfiguration<User>
{
    public void Configure(EntityTypeBuilder<User> builder)
    {
        builder.ToTable("users", t => t.HasCheckConstraint(
            "ck_users_email_nonempty",
            "length(trim(email)) > 0"));

        builder.HasKey(u => u.Id);

        builder.Property(u => u.Id)
            .HasColumnName("id");

        builder.Property(u => u.Email)
            .HasColumnName("email")
            .HasMaxLength(256)
            .IsRequired();

        builder.HasIndex(u => u.Email)
            .IsUnique();

        builder.Property(u => u.PasswordHash)
            .HasColumnName("password_hash")
            .HasMaxLength(512)
            .IsRequired();

        builder.Property(u => u.RoleCode)
            .HasColumnName("role_code")
            .HasMaxLength(32)
            .IsRequired();

        builder.HasOne(u => u.Role)
            .WithMany(r => r.Users)
            .HasForeignKey(u => u.RoleCode)
            .OnDelete(DeleteBehavior.Restrict);

        builder.HasData(DevUserSeed.AdminUser, DevUserSeed.TeknikUser, DevUserSeed.UstaBasiUser);
    }
}
