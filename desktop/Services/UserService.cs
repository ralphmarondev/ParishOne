using Microsoft.Data.Sqlite;
using ParishOne.Models;

namespace ParishOne.Services
{
    public class UserService
    {
        private readonly string _connectionString = DatabaseInitializer.ConnectionString;

        // 1. Authenticate User
        public async Task<User?> AuthenticateAsync(string username, string password)
        {
            using (var connection = new SqliteConnection(_connectionString))
            {
                await connection.OpenAsync();

                var command = connection.CreateCommand();
                command.CommandText = @"
                    SELECT Id, Username, DisplayName, Role, IsActive, PasswordHash 
                    FROM Users 
                    WHERE Username = $username AND IsActive = 1 LIMIT 1;";

                command.Parameters.AddWithValue("$username", username);

                using (var reader = await command.ExecuteReaderAsync())
                {
                    if (await reader.ReadAsync())
                    {
                        string storedHash = reader.GetString(5);

                        // Simple password verification (replace with BCrypt.Verify in production)
                        bool isPasswordValid = BCrypt.Net.BCrypt.Verify(password, storedHash);

                        if (isPasswordValid)
                        {
                            return new User
                            {
                                Id = reader.GetInt32(0),
                                Username = reader.GetString(1),
                                DisplayName = reader.GetString(2),
                                Role = reader.GetString(3),
                                IsActive = reader.GetInt32(4) == 1,
                                Password = null // Keep cleared
                            };
                        }
                    }
                }
            }
            return null;
        }

        // 2. Create User
        public async Task<bool> CreateUserAsync(User user)
        {
            if (string.IsNullOrEmpty(user.Password))
                throw new ArgumentException("Password is required.");

            string passwordHash = BCrypt.Net.BCrypt.HashPassword(user.Password);

            using (var connection = new SqliteConnection(_connectionString))
            {
                await connection.OpenAsync();

                var command = connection.CreateCommand();
                command.CommandText = @"
                    INSERT INTO Users (Username, DisplayName, Role, IsActive, PasswordHash)
                    VALUES ($username, $displayName, $role, $isActive, $passwordHash);";

                command.Parameters.AddWithValue("$username", user.Username);
                command.Parameters.AddWithValue("$displayName", user.DisplayName);
                command.Parameters.AddWithValue("$role", user.Role);
                command.Parameters.AddWithValue("$isActive", user.IsActive ? 1 : 0);
                command.Parameters.AddWithValue("$passwordHash", passwordHash);

                int rowsAffected = await command.ExecuteNonQueryAsync();
                return rowsAffected > 0;
            }
        }

        // 3. Get All Users (For your DataGrid)
        public async Task<List<User>> GetAllUsersAsync()
        {
            var users = new List<User>();

            using (var connection = new SqliteConnection(_connectionString))
            {
                await connection.OpenAsync();

                var command = connection.CreateCommand();
                command.CommandText = "SELECT Id, Username, DisplayName, Role, IsActive FROM Users;";

                using (var reader = await command.ExecuteReaderAsync())
                {
                    while (await reader.ReadAsync())
                    {
                        users.Add(new User
                        {
                            Id = reader.GetInt32(0),
                            Username = reader.GetString(1),
                            DisplayName = reader.GetString(2),
                            Role = reader.GetString(3),
                            IsActive = reader.GetInt32(4) == 1,
                            Password = null
                        });
                    }
                }
            }
            return users;
        }
    }
}