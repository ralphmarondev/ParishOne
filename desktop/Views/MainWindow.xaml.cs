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
    }
}