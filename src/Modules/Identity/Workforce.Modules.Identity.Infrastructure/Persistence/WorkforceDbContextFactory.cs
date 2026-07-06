using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Design;
using Microsoft.Extensions.Configuration;

namespace Workforce.Modules.Identity.Infrastructure.Persistence;

/// <summary>
/// EF design-time factory — migration komutları için.
/// ConnectionStrings__workforce ortam değişkeni, startup appsettings veya dotnet ef --connection kullanılır.
/// </summary>
public class WorkforceDbContextFactory : IDesignTimeDbContextFactory<WorkforceDbContext>
{
    public WorkforceDbContext CreateDbContext(string[] args)
    {
        var apiProjectPath = ResolveApiProjectPath();
        var environment = Environment.GetEnvironmentVariable("ASPNETCORE_ENVIRONMENT") ?? "Development";

        var configuration = new ConfigurationBuilder()
            .SetBasePath(apiProjectPath)
            .AddJsonFile("appsettings.json", optional: true)
            .AddJsonFile($"appsettings.{environment}.json", optional: true)
            .AddEnvironmentVariables()
            .Build();

        var connectionString = ResolveConnectionString(configuration, args);

        var optionsBuilder = new DbContextOptionsBuilder<WorkforceDbContext>();
        optionsBuilder.UseNpgsql(connectionString);

        return new WorkforceDbContext(optionsBuilder.Options);
    }

    private static string ResolveConnectionString(IConfiguration configuration, string[] args)
    {
        var fromArgs = GetConnectionStringFromArgs(args);
        if (!string.IsNullOrWhiteSpace(fromArgs))
        {
            return fromArgs;
        }

        var connectionString = configuration.GetConnectionString("workforce")
            ?? Environment.GetEnvironmentVariable("ConnectionStrings__workforce");

        if (string.IsNullOrWhiteSpace(connectionString))
        {
            throw new InvalidOperationException(
                "ConnectionStrings:workforce bulunamadı. AppHost postgres ayaktayken dashboard connection string'ini " +
                "ConnectionStrings__workforce ortam değişkeni olarak ayarlayın veya dotnet ef --connection kullanın.");
        }

        return connectionString;
    }

    private static string? GetConnectionStringFromArgs(string[] args)
    {
        for (var i = 0; i < args.Length - 1; i++)
        {
            if (string.Equals(args[i], "--connection", StringComparison.OrdinalIgnoreCase))
            {
                return args[i + 1];
            }
        }

        return null;
    }

    private static string ResolveApiProjectPath()
    {
        var directory = new DirectoryInfo(Directory.GetCurrentDirectory());
        while (directory is not null)
        {
            var fromSrc = Path.Combine(directory.FullName, "src", "Workforce.Api");
            if (File.Exists(Path.Combine(fromSrc, "Workforce.Api.csproj")))
            {
                return fromSrc;
            }

            var sibling = Path.Combine(directory.FullName, "Workforce.Api");
            if (File.Exists(Path.Combine(sibling, "Workforce.Api.csproj")))
            {
                return sibling;
            }

            directory = directory.Parent;
        }

        return Path.GetFullPath(
            Path.Combine(AppContext.BaseDirectory, "..", "..", "..", "..", "..", "..", "Workforce.Api"));
    }
}
