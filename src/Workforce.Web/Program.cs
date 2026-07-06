var builder = WebApplication.CreateBuilder(args);

builder.AddServiceDefaults();
builder.Services.AddRazorPages();
builder.Services.AddSingleton<Workforce.Web.Demo.DemoRoleService>();
builder.Services.AddHttpClient("WorkforceApi", client =>
{
    // Aspire service discovery (container veya process)
    client.BaseAddress = new("https+http://workforce-api");
});

var app = builder.Build();

if (!app.Environment.IsDevelopment())
{
    app.UseExceptionHandler("/Error");
    app.UseHsts();
}

app.UseHttpsRedirection();
app.UseRouting();
app.UseAuthorization();
app.MapStaticAssets();
app.MapRazorPages().WithStaticAssets();
app.MapDefaultEndpoints();

app.Run();
