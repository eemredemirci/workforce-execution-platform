using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace Workforce.Modules.Identity.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class AddUserPasswordHash : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.AddColumn<string>(
                name: "password_hash",
                table: "users",
                type: "character varying(512)",
                maxLength: 512,
                nullable: false,
                defaultValue: "");

            migrationBuilder.InsertData(
                table: "users",
                columns: new[] { "id", "email", "password_hash", "role_code" },
                values: new object[,]
                {
                    { new Guid("a1111111-1111-1111-1111-111111111111"), "dev.admin@workforce.local", "AQAAAAIAAYagAAAAEEPks+huiYyo5hGK5/Vvn/TAq+PlHzxdaSjHcQyFDbn6xGCUE6F/9CTCWIFp8yyDFw==", "Admin" },
                    { new Guid("a2222222-2222-2222-2222-222222222222"), "dev.teknik@workforce.local", "AQAAAAIAAYagAAAAEEPks+huiYyo5hGK5/Vvn/TAq+PlHzxdaSjHcQyFDbn6xGCUE6F/9CTCWIFp8yyDFw==", "TeknikOfis" }
                });

            migrationBuilder.InsertData(
                table: "user_scopes",
                columns: new[] { "id", "crew_region", "kkk", "project_code", "scope_type", "user_id" },
                values: new object[] { new Guid("a3333333-3333-3333-3333-333333333333"), "Kuzey", null, null, 1, new Guid("a2222222-2222-2222-2222-222222222222") });
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DeleteData(
                table: "user_scopes",
                keyColumn: "id",
                keyValue: new Guid("a3333333-3333-3333-3333-333333333333"));

            migrationBuilder.DeleteData(
                table: "users",
                keyColumn: "id",
                keyValue: new Guid("a1111111-1111-1111-1111-111111111111"));

            migrationBuilder.DeleteData(
                table: "users",
                keyColumn: "id",
                keyValue: new Guid("a2222222-2222-2222-2222-222222222222"));

            migrationBuilder.DropColumn(
                name: "password_hash",
                table: "users");
        }
    }
}
