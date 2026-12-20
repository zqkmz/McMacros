using System;
using System.Drawing;
using System.IO;
using System.Threading;
using System.Windows.Forms;

namespace McMacrosBE
{
    internal static class Program
    {
        private static Icon appIcon;

        public static Icon AppIcon
        {
            get
            {
                if (appIcon == null)
                {
                    try { appIcon = Icon.ExtractAssociatedIcon(Environment.ProcessPath ?? Application.ExecutablePath); } catch { }
                }
                return appIcon;
            }
        }

        [STAThread]
        private static void Main()
        {
            using var single = new Mutex(true, "McMacrosBE-single-instance", out bool first);
            if (!first)
            {
                MessageBox.Show("McMacros 統合版はもう起動しています。", "McMacros 統合版", MessageBoxButtons.OK, MessageBoxIcon.Information);
                return;
            }

            Application.SetHighDpiMode(HighDpiMode.PerMonitorV2);
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.SetUnhandledExceptionMode(UnhandledExceptionMode.CatchException);
            Application.ThreadException += (_, e) => Report(e.Exception);
            AppDomain.CurrentDomain.UnhandledException += (_, e) => Report(e.ExceptionObject as Exception);

            Settings.Load();
            Application.Run(new MainForm());
            Input.PanicReleaseEverything();
        }

        private static void Report(Exception e)
        {
            try
            {
                Input.PanicReleaseEverything();
                File.AppendAllText(Path.Combine(Settings.Folder, "error.log"), DateTime.Now + "\n" + e + "\n\n");
                MessageBox.Show("問題が起きました。\n" + e?.Message + "\n\nくわしくは " + Path.Combine(Settings.Folder, "error.log"), "McMacros 統合版", MessageBoxButtons.OK, MessageBoxIcon.Warning);
            }
            catch
            {
            }
        }
    }
}
