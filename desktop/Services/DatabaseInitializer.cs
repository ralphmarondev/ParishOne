using Microsoft.Data.Sqlite;

namespace ParishOne.Services
{
    public static class DatabaseInitializer
    {
        public static string ConnectionString => "Data Source=parishone.db";

        public static void InitializeDatabase()
        {
            using (var connection = new SqliteConnection(ConnectionString))
            {
                connection.Open();

                // 1. Create Tables
                var createTablesCommand = @"
                    CREATE TABLE IF NOT EXISTS Roles (
                        Id INTEGER PRIMARY KEY AUTOINCREMENT,
                        Name TEXT NOT NULL UNIQUE
                    );

                    CREATE TABLE IF NOT EXISTS Users (
                        Id INTEGER PRIMARY KEY AUTOINCREMENT,
                        Username TEXT NOT NULL UNIQUE,
                        DisplayName TEXT NOT NULL,
                        Role TEXT NOT NULL,
                        IsActive INTEGER NOT NULL,
                        PasswordHash TEXT NOT NULL
                    );";

                using (var command = new SqliteCommand(createTablesCommand, connection))
                {
                    command.ExecuteNonQuery();
                }

                // 2. Seed Default Roles (Admin, Staff)
                var seedRolesCommand = @"
                    INSERT OR IGNORE INTO Roles (Name) VALUES ('Admin');
                    INSERT OR IGNORE INTO Roles (Name) VALUES ('Staff');";

                using (var command = new SqliteCommand(seedRolesCommand, connection))
                {
                    command.ExecuteNonQuery();
                }

                // 3. Seed Default Admin User if it doesn't already exist
                // Username: admin | Password: adminnimda | DisplayName: Administrator
                var checkAdminCommand = "SELECT COUNT(1) FROM Users WHERE Username = 'admin';";
                using (var checkCommand = new SqliteCommand(checkAdminCommand, connection))
                {
                    long adminExists = (long)checkCommand.ExecuteScalar()!;

                    if (adminExists == 0)
                    {
                        // Hash the default password securely
                        string defaultPasswordHash = BCrypt.Net.BCrypt.HashPassword("adminnimda");

                        var insertAdminCommand = @"
                            INSERT INTO Users (Username, DisplayName, Role, IsActive, PasswordHash)
                            VALUES ($username, $displayName, $role, $isActive, $passwordHash);";

                        using (var insertCmd = new SqliteCommand(insertAdminCommand, connection))
                        {
                            insertCmd.Parameters.AddWithValue("$username", "admin");
                            insertCmd.Parameters.AddWithValue("$displayName", "Administrator");
                            insertCmd.Parameters.AddWithValue("$role", "Admin");
                            insertCmd.Parameters.AddWithValue("$isActive", 1);
                            insertCmd.Parameters.AddWithValue("$passwordHash", defaultPasswordHash);

                            insertCmd.ExecuteNonQuery();
                        }
                    }
                }
            }
        }
    }
}