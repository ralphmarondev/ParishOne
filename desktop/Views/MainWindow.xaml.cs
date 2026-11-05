using System.Windows;

namespace ParishOne.Views
{
    public partial class MainWindow : Window
    {
        private string username = "";
        public MainWindow()
        {
            InitializeComponent();

            MainFrame.Navigate(new DashboardPage());
        }
       
        public MainWindow(string username)
        {
            InitializeComponent();
            this.username = username;
            MainFrame.Navigate(new DashboardPage());
        }

        private void DashboardBtn_Click(object sender, RoutedEventArgs e)
        {
            MainFrame.Navigate(new DashboardPage());
        }

        private void ParishionersBtn_Click(object sender, RoutedEventArgs e)
        {
            MainFrame.Navigate(new ParishionersPage());
        }

        private void SchedulingBtn_Click(object sender, RoutedEventArgs e)
        {
            MainFrame.Navigate(new SchedulingPage());
        }

        private void ReportsBtn_Click(object sender, RoutedEventArgs e)
        {
            MainFrame.Navigate(new ReportPage());
        }

        private void SettingsBtn_Click(object sender, RoutedEventArgs e)
        {
            MainFrame.Navigate(new SettingPage());
        }
    }
}