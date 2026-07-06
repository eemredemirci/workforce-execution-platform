namespace Workforce.AppHost;

/// <summary>
/// Yerel dev sabit port sözleşmesi — aspire-dev.ps1 ve docs/project-context.md ile uyumlu tutulur.
/// </summary>
internal static class DevPorts
{
    public const int Postgres = 5433;
    public const int Redis = 6379;
    public const int RabbitMq = 5672;

    public const int Api = 5115;
    public const int Web = 5194;

    /// <summary>AppHost launchSettings http profili — dashboard.</summary>
    public const int Dashboard = 15043;
}
