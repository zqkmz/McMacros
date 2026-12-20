using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.Text;

namespace McMacrosBE
{
    /// <summary>
    /// Finds the Minecraft (Bedrock) window and tells whether it is the window in front.
    /// Works for the GDK build (Minecraft.Windows.exe owns its own window) and the older UWP build
    /// (the window belongs to ApplicationFrameHost and the game lives in a child window).
    /// </summary>
    internal static class GameWindow
    {
        private static readonly Dictionary<uint, string> NameCache = new Dictionary<uint, string>();
        private static IntPtr lastForeground = IntPtr.Zero;
        private static IntPtr lastContent = IntPtr.Zero;
        private static long lastCheck;

        private static string ProcessName(uint pid)
        {
            lock (NameCache)
            {
                if (NameCache.TryGetValue(pid, out var n)) return n;
                try
                {
                    using var p = Process.GetProcessById((int)pid);
                    n = p.ProcessName;
                }
                catch
                {
                    n = "";
                }
                if (NameCache.Count > 512) NameCache.Clear();
                NameCache[pid] = n;
                return n;
            }
        }

        private static string NameOf(IntPtr hwnd)
        {
            Native.GetWindowThreadProcessId(hwnd, out uint pid);
            return ProcessName(pid);
        }

        private static bool IsTarget(string processName)
        {
            if (string.IsNullOrEmpty(processName)) return false;
            foreach (var t in Settings.Current.GameProcesses)
            {
                if (string.Equals(processName, t, StringComparison.OrdinalIgnoreCase)) return true;
            }
            return false;
        }

        /// <summary>The window that holds the game picture, if Minecraft is the window in front; otherwise zero.</summary>
        private static readonly object CheckLock = new object();

        public static IntPtr ActiveContent()
        {
            lock (CheckLock) return ActiveContentLocked();
        }

        private static IntPtr ActiveContentLocked()
        {
            IntPtr fg = Native.GetForegroundWindow();
            long now = Environment.TickCount64;
            if (fg == lastForeground && now - lastCheck < 1000) return lastContent;
            lastForeground = fg;
            lastCheck = now;
            lastContent = IntPtr.Zero;
            if (fg == IntPtr.Zero) return IntPtr.Zero;

            string name = NameOf(fg);
            if (IsTarget(name))
            {
                lastContent = fg;
            }
            else if (string.Equals(name, "ApplicationFrameHost", StringComparison.OrdinalIgnoreCase))
            {
                IntPtr found = IntPtr.Zero;
                Native.EnumChildWindows(fg, (child, _) =>
                {
                    if (IsTarget(NameOf(child)))
                    {
                        found = child;
                        return false;
                    }
                    return true;
                }, IntPtr.Zero);
                lastContent = found;
            }
            return lastContent;
        }

        /// <summary>True when Minecraft is the window in front (and not minimised).</summary>
        public static bool IsActive
        {
            get
            {
                IntPtr c = ActiveContent();
                return c != IntPtr.Zero && Native.IsWindow(c);
            }
        }

        /// <summary>The game picture's area on the screen, or empty if Minecraft is not in front.</summary>
        public static Rectangle ClientArea()
        {
            IntPtr c = ActiveContent();
            if (c == IntPtr.Zero) return Rectangle.Empty;
            if (!Native.GetClientRect(c, out var r)) return Rectangle.Empty;
            var p = new Native.POINT { X = 0, Y = 0 };
            Native.ClientToScreen(c, ref p);
            return new Rectangle(p.X, p.Y, r.Right - r.Left, r.Bottom - r.Top);
        }

        /// <summary>
        /// True when a screen (inventory, chest, chat, pause menu...) is open. Minecraft hides the mouse
        /// pointer while you play and shows it on every screen, so the pointer tells us.
        /// </summary>
        public static bool ScreenOpen()
        {
            var ci = new Native.CURSORINFO { cbSize = System.Runtime.InteropServices.Marshal.SizeOf<Native.CURSORINFO>() };
            if (!Native.GetCursorInfo(ref ci)) return false;
            return (ci.flags & Native.CURSOR_SHOWING) != 0 && ci.hCursor != IntPtr.Zero;
        }

        /// <summary>A short description of what is in front, for the settings screen.</summary>
        public static string Describe()
        {
            IntPtr fg = Native.GetForegroundWindow();
            var sb = new StringBuilder(256);
            Native.GetWindowText(fg, sb, 256);
            return NameOf(fg) + " / " + sb;
        }
    }
}
