using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;

namespace Workforce.Modules.Identity.Infrastructure.Authorization;

/// <summary>
/// UX-DR4: yetkisiz API yanıtı — ProblemDetails gövdesi.
/// </summary>
public static class ForbiddenResultHelper
{
    public const string Message = "Bu sayfaya erişim yetkiniz yok";

    public static IResult Forbidden() =>
        Results.Json(
            new ProblemDetails
            {
                Status = StatusCodes.Status403Forbidden,
                Title = "Forbidden",
                Detail = Message
            },
            statusCode: StatusCodes.Status403Forbidden,
            contentType: "application/problem+json");
}
