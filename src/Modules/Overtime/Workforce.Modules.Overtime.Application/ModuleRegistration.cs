using Microsoft.Extensions.DependencyInjection;

namespace Workforce.Modules.Overtime.Application;

public static class ModuleRegistration
{
    public static IServiceCollection AddOvertimeModule(this IServiceCollection services) => services;
}
