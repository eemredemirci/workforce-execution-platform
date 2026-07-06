namespace Workforce.Web.Demo;

public static class DemoData
{
    public const string ProjectCode = "KKK-001";
    public const string RegionCode = "REG-NORTH";

    public static readonly DemoUser Ayse = new("ayse.demir", "Ayşe Demir", "Teknik Ofis", "AD");
    public static readonly DemoUser Mehmet = new("mehmet.yilmaz", "Mehmet Yılmaz", "Usta Başı", "MY");
    public static readonly DemoUser Selin = new("selin.kaya", "Selin Kaya", "Saha Şefi", "SK");
    public static readonly DemoUser Can = new("can.ozturk", "Can Öztürk", "Proje Müdürü", "CÖ");

    public static DemoUser GetUserForRole(DemoRole role) => role switch
    {
        DemoRole.TeknikOfis => Ayse,
        DemoRole.SahaSefi => Selin,
        DemoRole.ProjeMuduru => Can,
        DemoRole.Admin => Ayse,
        _ => Ayse
    };

    public static IReadOnlyList<DemoApprovalRow> ApprovalRows { get; } =
    [
        new("2026-07-05", ProjectCode, "Kuzey Bölge", Mehmet.Name, StitchStatus.Pending),
        new("2026-07-04", ProjectCode, "Kuzey Bölge", Mehmet.Name, StitchStatus.Pending),
        new("2026-07-03", ProjectCode, "Güney Bölge", Mehmet.Name, StitchStatus.Approved)
    ];

    public static IReadOnlyList<DemoDailyPlanRow> DailyPlanRows { get; } =
    [
        new("2026-07-06", ProjectCode, "Yayınlandı", StitchStatus.Published, 12),
        new("2026-07-05", ProjectCode, "Taslak", StitchStatus.Draft, 8),
        new("2026-07-04", ProjectCode, "Onaylandı", StitchStatus.Approved, 10)
    ];

    public static IReadOnlyList<DemoUserRow> UserRows { get; } =
    [
        new(Ayse, StitchStatus.Active),
        new(Selin, StitchStatus.Active),
        new(Can, StitchStatus.Active),
        new(Mehmet, StitchStatus.Active)
    ];
}

public record DemoUser(string Username, string Name, string Role, string Initials);

public record DemoApprovalRow(string Date, string Project, string Location, string Foreman, StitchStatus Status);

public record DemoDailyPlanRow(string Date, string Project, string StatusLabel, StitchStatus Status, int LineCount);

public record DemoUserRow(DemoUser User, StitchStatus Status);
