using ParishOne.Models;
using ParishOne.Services;
using System.Windows;

namespace ParishOne.Views
{
    public partial class LoginWindow : Window
    {
        public LoginWindow()
        {
            InitializeComponent();
        }

        private async void LoginBtn_Click(object sender, RoutedEventArgs e)
        {
            string username = UsernameTB.Text.Trim();
            string password = PasswordTB.Password.Trim();

            if (string.IsNullOrEmpty(username) || string.IsNullOrEmpty(password))
            {
                MessageBox.Show("Please fill in both fields.", "Validation Error", MessageBoxButton.OK, MessageBoxImage.Error);
                return;
            }

            LoginBtn.IsEnabled = false;

            try
            {
                var userService = new UserService();
                User? user = await userService.AuthenticateAsync(username, password);

                if (user != null)
                {
                    MainWindow mainWindow = new MainWindow(username);
                    mainWindow.Show();
                    this.Close();
                }
                else
                {
                    MessageBox.Show("Invalid Credentials! Please try again.", "Login Failed.", MessageBoxButton.OK, MessageBoxImage.Error);
                }
            }
            catch (Exception ex)
            {
                MessageBox.Show($"Login failed. Error: {ex.Message}", "Exception", MessageBoxButton.OK, MessageBoxImage.Error);
            } 
            finally
            {
                LoginBtn.IsEnabled = true;
            }
        }
    }
}