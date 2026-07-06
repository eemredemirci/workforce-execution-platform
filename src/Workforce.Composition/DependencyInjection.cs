using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Workforce.Modules.Approval.Application;
using Workforce.Modules.Approval.Infrastructure;
using Workforce.Modules.Fact.Application;
using Workforce.Modules.Fact.Infrastructure;
using Workforce.Modules.Field.Application;
using Workforce.Modules.Field.Infrastructure;
using Workforce.Modules.Identity.Application;
using Workforce.Modules.Identity.Infrastructure;
using Workforce.Modules.MasterData.Application;
using Workforce.Modules.MasterData.Infrastructure;
using Workforce.Modules.Notification.Application;
using Workforce.Modules.Notification.Infrastructure;
using Workforce.Modules.Overtime.Application;
using Workforce.Modules.Overtime.Infrastructure;
using Workforce.Modules.Planning.Application;
using Workforce.Modules.Planning.Infrastructure;
using Workforce.Modules.Reporting.Application;
using Workforce.Modules.Reporting.Infrastructure;

namespace Workforce.Composition;

/// <summary>
/// Modüler monolit kompozisyon kökü — Api ve Worker buradan modülleri kaydeder (AD-1, AD-2).
/// </summary>
public static class DependencyInjection
{
    public static IHostApplicationBuilder AddWorkforceModules(this IHostApplicationBuilder builder)
    {
        builder.Services
            .AddIdentityModule()
            .AddIdentityInfrastructure(builder.Configuration)
            .AddMasterDataModule()
            .AddMasterDataInfrastructure()
            .AddPlanningModule()
            .AddPlanningInfrastructure()
            .AddFieldModule()
            .AddFieldInfrastructure()
            .AddFactModule()
            .AddFactInfrastructure()
            .AddOvertimeModule()
            .AddOvertimeInfrastructure()
            .AddApprovalModule()
            .AddApprovalInfrastructure()
            .AddReportingModule()
            .AddReportingInfrastructure()
            .AddNotificationModule()
            .AddNotificationInfrastructure();

        return builder;
    }
}
