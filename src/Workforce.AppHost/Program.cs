using Workforce.AppHost;

var builder = DistributedApplication.CreateBuilder(args);

const string DevPassword = "workforce.1234";

// Yerel dev: sabit container adı, şifre, port ve kalıcı volume.
var postgresPassword = builder.AddParameter("postgres-password", DevPassword, secret: true);
var postgres = builder.AddPostgres("postgres", password: postgresPassword, port: DevPorts.Postgres)
    .WithContainerName("workforce-postgres")
    .WithLifetime(ContainerLifetime.Persistent)
    .WithDataVolume("workforce-postgres-data");
var workforceDb = postgres.AddDatabase("workforce");

builder.AddParameter("redis-password", DevPassword, secret: true);
var redis = builder.AddRedis("redis", port: DevPorts.Redis)
    .WithContainerName("workforce-redis")
    .WithLifetime(ContainerLifetime.Persistent)
    .WithDataVolume("workforce-redis-data");

var rabbitmqUser = builder.AddParameter("rabbitmq-user", "workforce");
var rabbitmqPassword = builder.AddParameter("rabbitmq-password", DevPassword, secret: true);
var rabbitmq = builder.AddRabbitMQ("rabbitmq", rabbitmqUser, rabbitmqPassword, port: DevPorts.RabbitMq)
    .WithContainerName("workforce-rabbitmq")
    .WithLifetime(ContainerLifetime.Persistent)
    .WithDataVolume("workforce-rabbitmq-data");

// launchProfileName: null — launchSettings port enjekte edilmez; WithHttpEndpoint sabit host portu verir.
var api = builder.AddProject<Projects.Workforce_Api>("workforce-api", launchProfileName: null)
    .WithHttpEndpoint(port: DevPorts.Api, name: "http")
    .WithExternalHttpEndpoints()
    .WithEnvironment("ASPNETCORE_ENVIRONMENT", "Development")
    .WithEnvironment("DOTNET_ENVIRONMENT", "Development")
    .WithReference(workforceDb)
    .WithReference(redis)
    .WithReference(rabbitmq)
    .WaitFor(workforceDb)
    .WaitFor(redis)
    .WaitFor(rabbitmq);

builder.AddProject<Projects.Workforce_Worker>("workforce-worker", launchProfileName: null)
    .WithEnvironment("DOTNET_ENVIRONMENT", "Development")
    .WithReference(workforceDb)
    .WithReference(rabbitmq)
    .WithReference(api)
    .WaitFor(workforceDb)
    .WaitFor(rabbitmq)
    .WaitFor(api);

builder.AddProject<Projects.Workforce_Web>("workforce-web", launchProfileName: null)
    .WithHttpEndpoint(port: DevPorts.Web, name: "http")
    .WithExternalHttpEndpoints()
    .WithEnvironment("ASPNETCORE_ENVIRONMENT", "Development")
    .WithEnvironment("DOTNET_ENVIRONMENT", "Development")
    .WithReference(api)
    .WaitFor(api);

builder.Build().Run();
