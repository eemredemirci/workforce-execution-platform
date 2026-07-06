using Workforce.Composition;
using Workforce.Worker;

var builder = Host.CreateApplicationBuilder(args);

builder.AddServiceDefaults();
builder.AddWorkforceModules();
builder.Services.AddHostedService<WorkerStub>();

var host = builder.Build();
host.Run();
