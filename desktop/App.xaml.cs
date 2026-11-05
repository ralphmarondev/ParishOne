using ParishOne.Services;
using System.Windows;

namespace ParishOne
{
    public partial class App : Application
    {
        protected override void OnStartup(StartupEventArgs e)
        {
            base.OnStartup(e);
            DatabaseInitializer.InitializeDatabase();
        }
    }
}