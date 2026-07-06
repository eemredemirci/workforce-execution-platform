using Microsoft.Extensions.DependencyInjection;

namespace Workforce.Modules.Approval.Application;

public static class ModuleRegistration
{
    public static IServiceCollection AddApprovalModule(this IServiceCollection services) => services;
}
