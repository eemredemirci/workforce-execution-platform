using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Workforce.Modules.Identity.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class ScopeAuthorizationIndexes : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateIndex(
                name: "ix_user_scopes_crew_region",
                table: "user_scopes",
                column: "crew_region");

            migrationBuilder.CreateIndex(
                name: "ix_user_scopes_kkk",
                table: "user_scopes",
                column: "kkk");

            migrationBuilder.CreateIndex(
                name: "ix_user_scopes_project_code",
                table: "user_scopes",
                column: "project_code");

            migrationBuilder.CreateIndex(
                name: "ux_user_scopes_user_crew_region",
                table: "user_scopes",
                columns: new[] { "user_id", "scope_type", "crew_region" },
                unique: true,
                filter: "crew_region IS NOT NULL");

            migrationBuilder.CreateIndex(
                name: "ux_user_scopes_user_kkk",
                table: "user_scopes",
                columns: new[] { "user_id", "scope_type", "kkk" },
                unique: true,
                filter: "kkk IS NOT NULL");

            migrationBuilder.CreateIndex(
                name: "ux_user_scopes_user_project",
                table: "user_scopes",
                columns: new[] { "user_id", "scope_type", "project_code" },
                unique: true,
                filter: "project_code IS NOT NULL");

            migrationBuilder.InsertData(
                table: "users",
                columns: new[] { "id", "email", "password_hash", "role_code" },
                values: new object[] { new Guid("a4444444-4444-4444-4444-444444444444"), "dev.ustabasi@workforce.local", "AQAAAAIAAYagAAAAEEPks+huiYyo5hGK5/Vvn/TAq+PlHzxdaSjHcQyFDbn6xGCUE6F/9CTCWIFp8yyDFw==", "UstaBasi" });

            migrationBuilder.InsertData(
                table: "user_scopes",
                columns: new[] { "id", "crew_region", "kkk", "project_code", "scope_type", "user_id" },
                values: new object[] { new Guid("a5555555-5555-5555-5555-555555555555"), null, "KKK-01", null, 0, new Guid("a4444444-4444-4444-4444-444444444444") });
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DeleteData(
                table: "user_scopes",
                keyColumn: "id",
                keyValue: new Guid("a5555555-5555-5555-5555-555555555555"));

            migrationBuilder.DeleteData(
                table: "users",
                keyColumn: "id",
                keyValue: new Guid("a4444444-4444-4444-4444-444444444444"));

            migrationBuilder.DropIndex(
                name: "ux_user_scopes_user_project",
                table: "user_scopes");

            migrationBuilder.DropIndex(
                name: "ux_user_scopes_user_kkk",
                table: "user_scopes");

            migrationBuilder.DropIndex(
                name: "ux_user_scopes_user_crew_region",
                table: "user_scopes");

            migrationBuilder.DropIndex(
                name: "ix_user_scopes_project_code",
                table: "user_scopes");

            migrationBuilder.DropIndex(
                name: "ix_user_scopes_kkk",
                table: "user_scopes");

            migrationBuilder.DropIndex(
                name: "ix_user_scopes_crew_region",
                table: "user_scopes");
        }
    }
}
