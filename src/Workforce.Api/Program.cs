using Workforce.Composition;

var builder = WebApplication.CreateBuilder(args);

builder.AddServiceDefaults();
builder.AddWorkforceModules();
builder.Services.AddProblemDetails();

var app = builder.Build();

app.UseExceptionHandler();
app.UseAuthentication();
app.UseAuthorization();

app.MapGet("/", () => Results.Ok("Workforce API"));
app.MapDefaultEndpoints();
app.MapWorkforceEndpoints();

app.Run();
