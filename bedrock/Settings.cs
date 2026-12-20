using System;
using System.Collections.Generic;
using System.IO;
using System.Reflection;
using System.Text;
using System.Text.Encodings.Web;
using System.Text.Json;
using System.Text.Unicode;

namespace McMacrosBE
{
    internal sealed class MacroConfig
    {
        public string Name { get; set; } = "";
        public string File { get; set; } = "";
        /// <summary>Name of the key that turns the macro on and off (a System.Windows.Forms.Keys name), or empty.</summary>
        public string ToggleKey { get; set; } = "";
        public bool ShowInHud { get; set; } = true;
        public bool StartWithApp { get; set; }
    }

    internal sealed class Settings
    {
        public List<MacroConfig> Macros { get; set; } = new List<MacroConfig>();
        public List<string> GameProcesses { get; set; } = new List<string> { "Minecraft.Windows" };
        /// <summary>Key that opens the chat in Minecraft.</summary>
        public string ChatKey { get; set; } = "T";
        /// <summary>Paste chat text with Ctrl+V instead of typing it letter by letter.</summary>
        public bool PasteChat { get; set; }
        public int TypeDelayMs { get; set; } = 12;
        /// <summary>How far the mouse moves (in mouse units) to turn the view by one degree.</summary>
        public double TurnPerDegree { get; set; } = 5.0;
        public bool HudEnabled { get; set; } = true;
        /// <summary>Close the pause screen Minecraft opens when you switch away, as soon as you come back (only while a macro runs).</summary>
        public bool AutoUnpause { get; set; } = true;
        public bool SamplesInstalled { get; set; }

        // ---------------------------------------------------------------------------------------------

        public static Settings Current { get; private set; } = new Settings();

        public static string Folder { get; } = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), "McMacrosBE");
        public static string MacroFolder => Path.Combine(Folder, "Macros");
        private static string FilePath => Path.Combine(Folder, "settings.json");

        private static readonly JsonSerializerOptions Json = new JsonSerializerOptions
        {
            WriteIndented = true,
            Encoder = JavaScriptEncoder.Create(UnicodeRanges.All),
        };

        public static void Load()
        {
            Directory.CreateDirectory(MacroFolder);
            try
            {
                if (System.IO.File.Exists(FilePath))
                {
                    Current = JsonSerializer.Deserialize<Settings>(System.IO.File.ReadAllText(FilePath, Encoding.UTF8), Json) ?? new Settings();
                }
            }
            catch
            {
                // a broken settings file: keep a copy and start fresh
                try { System.IO.File.Copy(FilePath, FilePath + ".broken", true); } catch { }
                Current = new Settings();
            }
            if (Current.GameProcesses == null || Current.GameProcesses.Count == 0) Current.GameProcesses = new List<string> { "Minecraft.Windows" };
            if (!Current.SamplesInstalled)
            {
                InstallSamples();
                Current.SamplesInstalled = true;
                Save();
            }
            WriteGuide();
        }

        public static void Save()
        {
            try
            {
                Directory.CreateDirectory(Folder);
                string tmp = FilePath + ".tmp";
                System.IO.File.WriteAllText(tmp, JsonSerializer.Serialize(Current, Json), new UTF8Encoding(false));
                System.IO.File.Move(tmp, FilePath, true);
            }
            catch
            {
                // nothing sensible to do; the next save will try again
            }
        }

        private static readonly (string file, string name)[] Samples =
        {
            ("自動攻撃.js", "自動攻撃"),
            ("右クリック長押し.js", "右クリック長押し"),
            ("前進し続ける.js", "前進し続ける"),
            ("苔の上を連打.js", "苔の上を連打"),
            ("砂利掘り.js", "砂利掘り"),
            ("玄武岩掘り.js", "玄武岩掘り"),
            ("ブレイズXP.js", "ブレイズXP"),
            ("GUIを閉じる.js", "GUIを閉じる"),
            ("サバイバルに戻る.js", "サバイバルに戻る"),
        };

        public static string ReadResource(string name)
        {
            using var s = Assembly.GetExecutingAssembly().GetManifestResourceStream("Samples." + name);
            if (s == null) return null;
            using var r = new StreamReader(s, Encoding.UTF8);
            return r.ReadToEnd();
        }

        private static void InstallSamples()
        {
            foreach (var (file, name) in Samples)
            {
                string path = Path.Combine(MacroFolder, file);
                string text = ReadResource(file);
                if (text == null) continue;
                if (!System.IO.File.Exists(path)) System.IO.File.WriteAllText(path, text, new UTF8Encoding(false));
                if (Current.Macros.Exists(m => m.File == file)) continue;
                Current.Macros.Add(new MacroConfig { Name = name, File = file, ShowInHud = true });
            }
        }

        private static void WriteGuide()
        {
            try
            {
                string text = ReadResource("_使い方.txt");
                if (text != null) System.IO.File.WriteAllText(Path.Combine(MacroFolder, "_使い方.txt"), text, new UTF8Encoding(false));
            }
            catch
            {
            }
        }
    }
}
