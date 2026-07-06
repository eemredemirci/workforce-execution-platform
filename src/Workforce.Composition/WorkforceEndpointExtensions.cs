using Microsoft.AspNetCore.Routing;
using Workforce.Modules.Identity.Infrastructure.Endpoints;

namespace Workforce.Composition;

/// <summary>
/// Modül HTTP endpoint haritalama — Api ince kabuk buradan çağırır.
/// </summary>
public static class WorkforceEndpointExtensions
{
    public static IEndpointRouteBuilder MapWorkforceEndpoints(this IEndpointRouteBuilder app)
    {
        app.MapIdentityAuthEndpoints();
        return app;
    }
}
