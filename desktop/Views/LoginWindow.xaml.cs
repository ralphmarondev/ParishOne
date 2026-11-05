using System.Windows;

namespace ParishOne.Views
{
    public partial class LoginWindow : Window
    {
        public LoginWindow()
        {
            InitializeComponent();
        }

        private void LoginBtn_Click(object sender, RoutedEventArgs e)
        {
            string username = UsernameTB.Text.Trim();
            string password = PasswordTB.Password.Trim();

            if (username == "admin" && password == "adminnimda")
            {
                MainWindow mainWindow = new MainWindow(username);
                mainWindow.ShowDialog();
                this.Hide();
            }
            else
            {
                MessageBox.Show("Invalid Credentials! Please try again.", "Login Failed.", MessageBoxButton.OK, MessageBoxImage.Error);
            }
        }
    }
}