using Microsoft.Extensions.DependencyInjection;

namespace Workforce.Modules.Reporting.Application;

public static class ModuleRegistration
{
    public static IServiceCollection AddReportingModule(this IServiceCollection services) => services;
}
