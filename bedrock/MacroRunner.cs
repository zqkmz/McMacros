using System;
using System.Collections.Generic;
using System.IO;
using System.Text;
using System.Threading;
using Jint;
using Jint.Native;
using Jint.Runtime;

namespace McMacrosBE
{
    /// <summary>Runs one macro file on its own thread.</summary>
    internal sealed class MacroRunner
    {
        private static int nextId = 1;

        /// <summary>Changes on every start, so a run that is still winding down cannot let go of keys the next run holds.</summary>
        public int RunId { get; private set; }
        public readonly MacroConfig Config;
        private CancellationTokenSource cts;
        private Thread thread;
        private DateTime startedAt;
        private readonly List<string> log = new List<string>();

        public bool Running { get; private set; }
        /// <summary>True while the macro is paused because Minecraft is not the window in front.</summary>
        public volatile bool WaitingForGame;
        public string LastError { get; private set; }
        public TimeSpan RunningTime => Running ? DateTime.Now - startedAt : TimeSpan.Zero;

        public event Action Changed;

        public MacroRunner(MacroConfig config)
        {
            Config = config;
        }

        public string[] RecentLog()
        {
            lock (log) return log.ToArray();
        }

        public void Log(string text)
        {
            lock (log)
            {
                log.Add(DateTime.Now.ToString("HH:mm:ss") + "  " + text);
                if (log.Count > 40) log.RemoveAt(0);
            }
            Changed?.Invoke();
        }

        public void Start()
        {
            if (Running) return;
            string path = Path.Combine(Settings.MacroFolder, Config.File);
            if (!File.Exists(path))
            {
                LastError = "ファイルが見つかりません: " + Config.File;
                Changed?.Invoke();
                return;
            }
            LastError = null;
            cts = new CancellationTokenSource();
            startedAt = DateTime.Now;
            Running = true;
            RunId = Interlocked.Increment(ref nextId);
            int runId = RunId;
            var token = cts.Token;
            thread = new Thread(() => Run(path, token, runId)) { IsBackground = true, Name = "macro " + Config.Name };
            thread.Start();
            Changed?.Invoke();
        }

        public void Stop()
        {
            if (!Running) return;
            try { cts?.Cancel(); } catch { }
            Input.ReleaseAll(RunId);
            // the thread notices the cancel at its next statement or wait
            Running = false;
            WaitingForGame = false;
            Changed?.Invoke();
        }

        private void Run(string path, CancellationToken token, int runId)
        {
            try
            {
                string code = File.ReadAllText(path, Encoding.UTF8);
                var engine = new Engine(o =>
                {
                    o.CancellationToken(token);
                    o.LimitRecursion(1000);
                    o.Strict(false);
                });
                var api = new MacroApi(this, engine, token, runId);
                api.Install();
                engine.Execute(code, Config.File);
                Log("おわりました");
            }
            catch (Exception e) when (IsCancel(e, token))
            {
                // stopped from the app
            }
            catch (JavaScriptException e)
            {
                LastError = "エラー（" + e.Location.Start.Line + "行目）: " + e.Error;
                Log(LastError);
            }
            catch (Exception e)
            {
                string msg = e.GetType().Name.Contains("Parse") || e.GetType().Name.Contains("Syntax")
                    ? "書き方のまちがい: " + e.Message
                    : e.Message;
                LastError = "エラー: " + msg;
                Log(LastError);
            }
            finally
            {
                Input.ReleaseAll(runId);
                if (!token.IsCancellationRequested)
                {
                    Running = false;
                    WaitingForGame = false;
                    Changed?.Invoke();
                }
            }
        }

        private static bool IsCancel(Exception e, CancellationToken token)
        {
            if (token.IsCancellationRequested) return true;
            for (var x = e; x != null; x = x.InnerException)
            {
                if (x is OperationCanceledException || x is ExecutionCanceledException) return true;
            }
            return false;
        }
    }

    /// <summary>Starts, stops and finds the runners for all registered macros.</summary>
    internal static class MacroManager
    {
        private static readonly Dictionary<MacroConfig, MacroRunner> Runners = new Dictionary<MacroConfig, MacroRunner>();
        public static event Action Changed;
        private static Thread focusThread;

        public static MacroRunner RunnerFor(MacroConfig c)
        {
            lock (Runners)
            {
                if (!Runners.TryGetValue(c, out var r))
                {
                    r = new MacroRunner(c);
                    r.Changed += () => Changed?.Invoke();
                    Runners[c] = r;
                }
                return r;
            }
        }

        public static bool IsRunning(MacroConfig c) => RunnerFor(c).Running;

        public static void Toggle(MacroConfig c)
        {
            var r = RunnerFor(c);
            if (r.Running) r.Stop(); else r.Start();
        }

        public static void Forget(MacroConfig c)
        {
            lock (Runners)
            {
                if (Runners.TryGetValue(c, out var r))
                {
                    r.Stop();
                    Runners.Remove(c);
                }
            }
            Changed?.Invoke();
        }

        public static int RunningCount
        {
            get
            {
                int n = 0;
                foreach (var c in Settings.Current.Macros) if (IsRunning(c)) n++;
                return n;
            }
        }

        public static void StopAll()
        {
            lock (Runners)
            {
                foreach (var r in Runners.Values) r.Stop();
            }
            Input.PanicReleaseEverything();
        }

        /// <summary>
        /// Minecraft (Bedrock) opens the pause screen whenever another window comes to the front. When you come
        /// back while a macro is running, close it so the macro can carry on.
        /// </summary>
        private static void AfterComingBack()
        {
            if (!Settings.Current.AutoUnpause || RunningCount == 0) return;
            Thread.Sleep(450);
            if (GameWindow.IsActive && GameWindow.ScreenOpen())
            {
                Input.TapKeyRaw(System.Windows.Forms.Keys.Escape);
            }
        }

        /// <summary>Watches whether Minecraft is in front, so held keys are let go when you switch away.</summary>
        public static void StartFocusWatcher()
        {
            if (focusThread != null) return;
            focusThread = new Thread(() =>
            {
                bool wasActive = true;
                while (true)
                {
                    try
                    {
                        bool active = GameWindow.IsActive;
                        Input.FocusTick(active);
                        if (active && !wasActive) AfterComingBack();
                        wasActive = active;
                    }
                    catch
                    {
                    }
                    Thread.Sleep(40);
                }
            }) { IsBackground = true, Name = "focus watcher" };
            focusThread.Start();
        }
    }
}
