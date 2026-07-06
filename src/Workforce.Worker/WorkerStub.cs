namespace Workforce.Worker;

/// <summary>
/// Outbox tüketici ve arka plan işleri Story 6.1'de eklenecek.
/// </summary>
public sealed class WorkerStub(ILogger<WorkerStub> logger) : BackgroundService
{
    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        while (!stoppingToken.IsCancellationRequested)
        {
            logger.LogDebug("Workforce.Worker iskelet çalışıyor.");
            await Task.Delay(TimeSpan.FromMinutes(1), stoppingToken);
        }
    }
}
