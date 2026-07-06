namespace Workforce.Modules.Identity.Application.Abstractions;

/// <summary>
/// JWT claim kapsamlarına göre kaynak erişim doğrulaması (Admin bypass).
/// </summary>
public interface IScopeAuthorizer
{
    void EnsureKkk(string kkk);

    void EnsureCrewRegion(string crewRegion);

    void EnsureProject(string projectCode);
}
