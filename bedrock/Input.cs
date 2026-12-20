using System;
using System.Collections.Generic;
using System.Runtime.InteropServices;
using System.Threading;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>
    /// Sends key and mouse input to the game, and keeps track of anything a macro is holding down so it
    /// can be let go when Minecraft loses focus (otherwise a held mouse button would drag things in other
    /// windows) and pressed again when Minecraft comes back.
    /// </summary>
    internal static class Input
    {
        private static readonly object Lock = new object();
        // what is held, and which macros hold it
        private static readonly Dictionary<string, HashSet<int>> Held = new Dictionary<string, HashSet<int>>();
        private static bool suspended;

        private static readonly Dictionary<string, Keys> Names = new Dictionary<string, Keys>(StringComparer.OrdinalIgnoreCase)
        {
            ["space"] = Keys.Space, ["スペース"] = Keys.Space,
            ["shift"] = Keys.LShiftKey, ["lshift"] = Keys.LShiftKey, ["rshift"] = Keys.RShiftKey,
            ["ctrl"] = Keys.LControlKey, ["control"] = Keys.LControlKey, ["lctrl"] = Keys.LControlKey, ["rctrl"] = Keys.RControlKey,
            ["alt"] = Keys.LMenu, ["lalt"] = Keys.LMenu, ["ralt"] = Keys.RMenu,
            ["enter"] = Keys.Enter, ["return"] = Keys.Enter,
            ["esc"] = Keys.Escape, ["escape"] = Keys.Escape,
            ["tab"] = Keys.Tab, ["backspace"] = Keys.Back, ["delete"] = Keys.Delete, ["insert"] = Keys.Insert,
            ["home"] = Keys.Home, ["end"] = Keys.End, ["pageup"] = Keys.PageUp, ["pagedown"] = Keys.PageDown,
            ["up"] = Keys.Up, ["down"] = Keys.Down, ["left"] = Keys.Left, ["right"] = Keys.Right,
            ["capslock"] = Keys.CapsLock,
            ["/"] = Keys.Oem2, ["slash"] = Keys.Oem2, ["-"] = Keys.OemMinus, ["."] = Keys.OemPeriod, [","] = Keys.Oemcomma,
            [";"] = Keys.Oem1, ["["] = Keys.Oem4, ["]"] = Keys.Oem6, ["'"] = Keys.Oem7, ["`"] = Keys.Oem3,
        };

        private static readonly HashSet<Keys> Extended = new HashSet<Keys>
        {
            Keys.RControlKey, Keys.RMenu, Keys.Insert, Keys.Delete, Keys.Home, Keys.End, Keys.PageUp, Keys.PageDown,
            Keys.Up, Keys.Down, Keys.Left, Keys.Right, Keys.Divide, Keys.NumLock,
        };

        public static Keys KeyFromName(string name)
        {
            if (string.IsNullOrWhiteSpace(name)) throw new ArgumentException("キーの名前がありません");
            name = name.Trim();
            if (Names.TryGetValue(name, out var k)) return k;
            if (name.Length == 1)
            {
                char c = char.ToUpperInvariant(name[0]);
                if (c >= 'A' && c <= 'Z') return (Keys)c;
                if (c >= '0' && c <= '9') return (Keys)c;
            }
            if (Enum.TryParse<Keys>(name, true, out var parsed)) return parsed; // F1, NumPad1 ...
            throw new ArgumentException("知らないキーの名前です: " + name);
        }

        private static int InputSize => Marshal.SizeOf<Native.INPUT>();

        private static void Send(params Native.INPUT[] inputs)
        {
            Native.SendInput((uint)inputs.Length, inputs, InputSize);
        }

        private static Native.INPUT KeyInput(Keys key, bool up)
        {
            uint scan = Native.MapVirtualKey((uint)key, 0);
            uint flags = Native.KEYEVENTF_SCANCODE | (up ? Native.KEYEVENTF_KEYUP : 0);
            if (Extended.Contains(key)) flags |= Native.KEYEVENTF_EXTENDEDKEY;
            return new Native.INPUT
            {
                type = Native.INPUT_KEYBOARD,
                U = new Native.InputUnion
                {
                    ki = new Native.KEYBDINPUT { wVk = (ushort)key, wScan = (ushort)scan, dwFlags = flags, dwExtraInfo = Native.OwnInputTag }
                }
            };
        }

        private static Native.INPUT MouseInput(uint flags, int dx = 0, int dy = 0, int data = 0)
        {
            return new Native.INPUT
            {
                type = Native.INPUT_MOUSE,
                U = new Native.InputUnion
                {
                    mi = new Native.MOUSEINPUT { dx = dx, dy = dy, mouseData = data, dwFlags = flags, dwExtraInfo = Native.OwnInputTag }
                }
            };
        }

        private static uint ButtonFlag(string button, bool up)
        {
            switch ((button ?? "left").Trim().ToLowerInvariant())
            {
                case "left": case "l": case "左": return up ? Native.MOUSEEVENTF_LEFTUP : Native.MOUSEEVENTF_LEFTDOWN;
                case "right": case "r": case "右": return up ? Native.MOUSEEVENTF_RIGHTUP : Native.MOUSEEVENTF_RIGHTDOWN;
                case "middle": case "m": case "中": return up ? Native.MOUSEEVENTF_MIDDLEUP : Native.MOUSEEVENTF_MIDDLEDOWN;
                default: throw new ArgumentException("マウスのボタンは \"left\" / \"right\" / \"middle\" のどれかです: " + button);
            }
        }

        // ---- raw sends (no bookkeeping) ----
        private static void RawDown(string id)
        {
            if (id.StartsWith("mouse:")) Send(MouseInput(ButtonFlag(id.Substring(6), false)));
            else Send(KeyInput(KeyFromName(id.Substring(4)), false));
        }

        private static void RawUp(string id)
        {
            if (id.StartsWith("mouse:")) Send(MouseInput(ButtonFlag(id.Substring(6), true)));
            else Send(KeyInput(KeyFromName(id.Substring(4)), true));
        }

        private static string KeyId(string name) => "key:" + KeyFromName(name);
        private static string MouseId(string button) { ButtonFlag(button, false); return "mouse:" + button.Trim().ToLowerInvariant(); }

        // ---- holding ----
        private static void Hold(string id, int owner)
        {
            lock (Lock)
            {
                if (!Held.TryGetValue(id, out var owners))
                {
                    owners = new HashSet<int>();
                    Held[id] = owners;
                }
                owners.Add(owner);
                if (!suspended) RawDown(id); // send again even if already held: games forget held keys after a reconnect
            }
        }

        private static void Release(string id, int owner)
        {
            lock (Lock)
            {
                if (Held.TryGetValue(id, out var owners))
                {
                    owners.Remove(owner);
                    if (owners.Count > 0) return;
                    Held.Remove(id);
                }
                if (!suspended) RawUp(id);
            }
        }

        public static void KeyDown(string name, int owner) => Hold(KeyId(name), owner);
        public static void KeyUp(string name, int owner) => Release(KeyId(name), owner);
        public static void MouseDown(string button, int owner) => Hold(MouseId(button), owner);
        public static void MouseUp(string button, int owner) => Release(MouseId(button), owner);

        /// <summary>Lets go of everything one macro holds (when it stops).</summary>
        public static void ReleaseAll(int owner)
        {
            lock (Lock)
            {
                foreach (var id in new List<string>(Held.Keys))
                {
                    if (Held[id].Contains(owner)) Release(id, owner);
                }
            }
        }

        /// <summary>Called often: lets go of held input when Minecraft loses focus, presses it again when it comes back.</summary>
        public static void FocusTick(bool gameActive)
        {
            lock (Lock)
            {
                if (!gameActive && !suspended)
                {
                    suspended = true;
                    foreach (var id in Held.Keys) RawUp(id);
                }
                else if (gameActive && suspended)
                {
                    suspended = false;
                    foreach (var id in Held.Keys) RawDown(id);
                }
            }
        }

        public static bool IsHolding(int owner)
        {
            lock (Lock)
            {
                foreach (var o in Held.Values) if (o.Contains(owner)) return true;
                return false;
            }
        }

        // ---- one-shot actions ----
        public static void MoveRelative(int dx, int dy)
        {
            if (dx == 0 && dy == 0) return;
            Send(MouseInput(Native.MOUSEEVENTF_MOVE, dx, dy));
        }

        public static void MoveTo(int screenX, int screenY)
        {
            // absolute coordinates run 0..65535 over the whole virtual desktop
            int vx = Native.GetSystemMetrics(Native.SM_XVIRTUALSCREEN), vy = Native.GetSystemMetrics(Native.SM_YVIRTUALSCREEN);
            int vw = Math.Max(1, Native.GetSystemMetrics(Native.SM_CXVIRTUALSCREEN)), vh = Math.Max(1, Native.GetSystemMetrics(Native.SM_CYVIRTUALSCREEN));
            int ax = (int)Math.Round((screenX - vx + 0.5) * 65535.0 / vw);
            int ay = (int)Math.Round((screenY - vy + 0.5) * 65535.0 / vh);
            Native.SetCursorPos(screenX, screenY);
            Send(MouseInput(Native.MOUSEEVENTF_MOVE | Native.MOUSEEVENTF_ABSOLUTE | Native.MOUSEEVENTF_VIRTUALDESK, ax, ay));
        }

        public static void Wheel(int notches)
        {
            Send(MouseInput(Native.MOUSEEVENTF_WHEEL, 0, 0, notches * 120));
        }

        public static void TypeText(string text)
        {
            foreach (char ch in text)
            {
                var down = new Native.INPUT
                {
                    type = Native.INPUT_KEYBOARD,
                    U = new Native.InputUnion { ki = new Native.KEYBDINPUT { wVk = 0, wScan = ch, dwFlags = Native.KEYEVENTF_UNICODE, dwExtraInfo = Native.OwnInputTag } }
                };
                var up = down;
                up.U.ki.dwFlags |= Native.KEYEVENTF_KEYUP;
                Send(down, up);
                Thread.Sleep(Settings.Current.TypeDelayMs);
            }
        }

        public static void TapKeyRaw(Keys key, int holdMs = 40)
        {
            Send(KeyInput(key, false));
            Thread.Sleep(holdMs);
            Send(KeyInput(key, true));
        }

        public static void ClickRaw(string button, int holdMs = 40)
        {
            Send(MouseInput(ButtonFlag(button, false)));
            Thread.Sleep(holdMs);
            Send(MouseInput(ButtonFlag(button, true)));
        }

        /// <summary>Emergency: lets go of every key and button the app has pressed.</summary>
        public static void PanicReleaseEverything()
        {
            lock (Lock)
            {
                foreach (var id in Held.Keys) { try { RawUp(id); } catch { } }
                Held.Clear();
            }
        }
    }
}
