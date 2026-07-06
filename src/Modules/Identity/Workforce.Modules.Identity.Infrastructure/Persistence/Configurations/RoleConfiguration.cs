using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using Workforce.Modules.Identity.Domain.Constants;
using Workforce.Modules.Identity.Domain.Entities;

namespace Workforce.Modules.Identity.Infrastructure.Persistence.Configurations;

public class RoleConfiguration : IEntityTypeConfiguration<Role>
{
    public void Configure(EntityTypeBuilder<Role> builder)
    {
        builder.ToTable("roles");

        builder.HasKey(r => r.Code);

        builder.Property(r => r.Code)
            .HasColumnName("code")
            .HasMaxLength(32);

        builder.Property(r => r.Name)
            .HasColumnName("name")
            .HasMaxLength(128)
            .IsRequired();

        builder.HasData(
            new Role { Code = RoleCodes.TeknikOfis, Name = "Teknik Ofis" },
            new Role { Code = RoleCodes.UstaBasi, Name = "Usta Başı" },
            new Role { Code = RoleCodes.SahaSefi, Name = "Saha Şefi" },
            new Role { Code = RoleCodes.ProjeMuduru, Name = "Proje Müdürü" },
            new Role { Code = RoleCodes.Admin, Name = "Admin" });
    }
}
