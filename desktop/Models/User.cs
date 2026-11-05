namespace ParishOne.Models
{
    public class User
    {
        public int Id { get; set; }
        public string Username { get; set; } = string.Empty;
        public string DisplayName {  get; set; } = string.Empty;
        public string Role { get; set; } = string.Empty;
        public bool IsActive { get; set; } = true;

        // Used for passing input during user creation/password change operations.
        // Left null or empty when fetching existing user records.
        public string? Password { get; set; }
    }
}