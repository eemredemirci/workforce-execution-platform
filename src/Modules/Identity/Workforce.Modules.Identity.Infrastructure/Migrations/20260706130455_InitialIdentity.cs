using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace Workforce.Modules.Identity.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class InitialIdentity : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "roles",
                columns: table => new
                {
                    code = table.Column<string>(type: "character varying(32)", maxLength: 32, nullable: false),
                    name = table.Column<string>(type: "character varying(128)", maxLength: 128, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_roles", x => x.code);
                });

            migrationBuilder.CreateTable(
                name: "users",
                columns: table => new
                {
                    id = table.Column<Guid>(type: "uuid", nullable: false),
                    email = table.Column<string>(type: "character varying(256)", maxLength: 256, nullable: false),
                    role_code = table.Column<string>(type: "character varying(32)", maxLength: 32, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_users", x => x.id);
                    table.CheckConstraint("ck_users_email_nonempty", "length(trim(email)) > 0");
                    table.ForeignKey(
                        name: "FK_users_roles_role_code",
                        column: x => x.role_code,
                        principalTable: "roles",
                        principalColumn: "code",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.CreateTable(
                name: "user_scopes",
                columns: table => new
                {
                    id = table.Column<Guid>(type: "uuid", nullable: false),
                    user_id = table.Column<Guid>(type: "uuid", nullable: false),
                    scope_type = table.Column<int>(type: "integer", nullable: false),
                    kkk = table.Column<string>(type: "character varying(20)", maxLength: 20, nullable: true),
                    crew_region = table.Column<string>(type: "character varying(64)", maxLength: 64, nullable: true),
                    project_code = table.Column<string>(type: "character varying(32)", maxLength: 32, nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_user_scopes", x => x.id);
                    table.CheckConstraint("ck_user_scopes_single_value", "(scope_type = 0 AND kkk IS NOT NULL AND length(trim(kkk)) > 0 AND crew_region IS NULL AND project_code IS NULL) OR\r\n(scope_type = 1 AND kkk IS NULL AND crew_region IS NOT NULL AND length(trim(crew_region)) > 0 AND project_code IS NULL) OR\r\n(scope_type = 2 AND kkk IS NULL AND crew_region IS NULL AND project_code IS NOT NULL AND length(trim(project_code)) > 0)");
                    table.ForeignKey(
                        name: "FK_user_scopes_users_user_id",
                        column: x => x.user_id,
                        principalTable: "users",
                        principalColumn: "id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.InsertData(
                table: "roles",
                columns: new[] { "code", "name" },
                values: new object[,]
                {
                    { "Admin", "Admin" },
                    { "ProjeMuduru", "Proje Müdürü" },
                    { "SahaSefi", "Saha Şefi" },
                    { "TeknikOfis", "Teknik Ofis" },
                    { "UstaBasi", "Usta Başı" }
                });

            migrationBuilder.CreateIndex(
                name: "IX_user_scopes_user_id",
                table: "user_scopes",
                column: "user_id");

            migrationBuilder.CreateIndex(
                name: "IX_users_email",
                table: "users",
                column: "email",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_users_role_code",
                table: "users",
                column: "role_code");
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "user_scopes");

            migrationBuilder.DropTable(
                name: "users");

            migrationBuilder.DropTable(
                name: "roles");
        }
    }
}
