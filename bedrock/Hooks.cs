using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.Runtime.InteropServices;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>One recorded click: where (fractions of the game picture), which button, and how long after the previous one.</summary>
    internal sealed class RecordedClick
    {
        public double X, Y;
        public string Button;
        public int DelayMs;
        /// <summary>The colour under the pointer when it was clicked, so a macro can wait until the same thing is there.</summary>
        public int R, G, B;
    }

    /// <summary>
    /// Listens to the keyboard and mouse everywhere (without taking anything away from other programs):
    /// the toggle keys of the macros while Minecraft is in front, and clicks while recording.
    /// Must be installed on the window thread.
    /// </summary>
    internal static class Hooks
    {
        private static IntPtr keyHook, mouseHook;
        private static Native.HookProc keyProc, mouseProc; // kept alive so they are not collected
        private static readonly HashSet<int> Down = new HashSet<int>();
        private static Control ui;

        public static bool Recording { get; private set; }
        private static readonly List<RecordedClick> recorded = new List<RecordedClick>();
        private static long lastClickTick;
        public static event Action RecordingChanged;
        /// <summary>Key that ends a recording.</summary>
        public const Keys StopRecordingKey = Keys.F8;

        public static void Install(Control uiControl)
        {
            ui = uiControl;
            keyProc = KeyCallback;
            mouseProc = MouseCallback;
            IntPtr mod = Native.GetModuleHandle(null);
            keyHook = Native.SetWindowsHookEx(Native.WH_KEYBOARD_LL, keyProc, mod, 0);
            mouseHook = Native.SetWindowsHookEx(Native.WH_MOUSE_LL, mouseProc, mod, 0);
        }

        public static void Uninstall()
        {
            if (keyHook != IntPtr.Zero) Native.UnhookWindowsHookEx(keyHook);
            if (mouseHook != IntPtr.Zero) Native.UnhookWindowsHookEx(mouseHook);
            keyHook = mouseHook = IntPtr.Zero;
        }

        public static void StartRecording()
        {
            recorded.Clear();
            lastClickTick = 0;
            Recording = true;
            RecordingChanged?.Invoke();
        }

        public static List<RecordedClick> StopRecording()
        {
            Recording = false;
            RecordingChanged?.Invoke();
            return new List<RecordedClick>(recorded);
        }

        public static int RecordedCount => recorded.Count;

        private static IntPtr KeyCallback(int nCode, IntPtr wParam, IntPtr lParam)
        {
            if (nCode >= 0)
            {
                try
                {
                    var k = Marshal.PtrToStructure<Native.KBDLLHOOKSTRUCT>(lParam);
                    bool injected = (k.flags & Native.LLKHF_INJECTED) != 0;
                    int msg = wParam.ToInt32();
                    int vk = (int)k.vkCode;
                    if (msg == Native.WM_KEYDOWN || msg == Native.WM_SYSKEYDOWN)
                    {
                        bool firstPress = Down.Add(vk);
                        if (firstPress && !injected) OnKey((Keys)vk);
                    }
                    else if (msg == Native.WM_KEYUP || msg == Native.WM_SYSKEYUP)
                    {
                        Down.Remove(vk);
                    }
                }
                catch
                {
                    // never let an error here break the keyboard
                }
            }
            return Native.CallNextHookEx(keyHook, nCode, wParam, lParam);
        }

        private static void OnKey(Keys key)
        {
            if (Recording && key == StopRecordingKey)
            {
                ui.BeginInvoke(new Action(() => { Recording = false; RecordingChanged?.Invoke(); }));
                return;
            }
            if (!GameWindow.IsActive) return;
            string name = key.ToString();
            foreach (var m in Settings.Current.Macros)
            {
                if (!string.IsNullOrEmpty(m.ToggleKey) && string.Equals(m.ToggleKey, name, StringComparison.OrdinalIgnoreCase))
                {
                    var target = m;
                    ui.BeginInvoke(new Action(() => MacroManager.Toggle(target)));
                }
            }
        }

        private static IntPtr MouseCallback(int nCode, IntPtr wParam, IntPtr lParam)
        {
            if (nCode >= 0 && Recording)
            {
                try
                {
                    int msg = wParam.ToInt32();
                    var m = Marshal.PtrToStructure<Native.MSLLHOOKSTRUCT>(lParam);
                    bool injected = (m.flags & Native.LLMHF_INJECTED) != 0;
                    string button = msg == Native.WM_LBUTTONDOWN ? "left" : msg == Native.WM_RBUTTONDOWN ? "right" : null;
                    if (button != null && !injected && GameWindow.IsActive)
                    {
                        Rectangle a = GameWindow.ClientArea();
                        if (!a.IsEmpty && a.Contains(m.pt.X, m.pt.Y))
                        {
                            long now = Stopwatch.GetTimestamp();
                            int delay = lastClickTick == 0 ? 1000 : (int)((now - lastClickTick) * 1000 / Stopwatch.Frequency);
                            lastClickTick = now;
                            System.Drawing.Color c = System.Drawing.Color.Empty;
                            try { c = ScreenReader.AverageAt(m.pt.X, m.pt.Y); } catch { }
                            recorded.Add(new RecordedClick
                            {
                                R = c.R, G = c.G, B = c.B,
                                X = Math.Round((m.pt.X - a.Left) / (double)Math.Max(1, a.Width - 1), 4),
                                Y = Math.Round((m.pt.Y - a.Top) / (double)Math.Max(1, a.Height - 1), 4),
                                Button = button,
                                DelayMs = Math.Clamp(delay, 150, 10000),
                            });
                            ui.BeginInvoke(new Action(() => RecordingChanged?.Invoke()));
                        }
                    }
                }
                catch
                {
                }
            }
            return Native.CallNextHookEx(mouseHook, nCode, wParam, lParam);
        }
    }
}
