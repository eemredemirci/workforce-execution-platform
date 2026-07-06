using Microsoft.Extensions.DependencyInjection;

namespace Workforce.Modules.Notification.Application;

public static class ModuleRegistration
{
    public static IServiceCollection AddNotificationModule(this IServiceCollection services) => services;
}
