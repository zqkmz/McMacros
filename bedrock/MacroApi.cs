using System;
using System.Threading;
using System.Windows.Forms;
using Jint;
using Jint.Native;

namespace McMacrosBE
{
    /// <summary>
    /// What a macro can use. Every action that touches the game first waits until Minecraft is the window
    /// in front, so a macro never types or clicks into another window.
    /// </summary>
    internal sealed class MacroApi
    {
        private readonly MacroRunner runner;
        private readonly Engine engine;
        private readonly CancellationToken token;
        private readonly int owner;

        public MacroApi(MacroRunner runner, Engine engine, CancellationToken token, int owner)
        {
            this.runner = runner;
            this.engine = engine;
            this.token = token;
            this.owner = owner;
        }

        public void Install()
        {
            engine.SetValue("wait", new Action<double>(ms => Sleep(ms)));
            engine.SetValue("waitTick", new Action<double>(t => Sleep(t * 50)));
            engine.SetValue("log", new Action<JsValue>(v => runner.Log(v.IsString() ? v.AsString() : v.ToString())));
            engine.SetValue("hotbar", new Action<double>(Hotbar));
            engine.SetValue("key", new KeyApi(this));
            engine.SetValue("mouse", new MouseApi(this));
            engine.SetValue("chat", new ChatApi(this));
            engine.SetValue("screen", new ScreenApi(this));
            engine.SetValue("player", new PlayerApi(this));
            engine.SetValue("game", new GameApi(this));
        }

        // ---- helpers shared by the parts below ----

        internal void Sleep(double ms)
        {
            if (ms < 0 || double.IsNaN(ms)) ms = 0;
            if (token.WaitHandle.WaitOne(TimeSpan.FromMilliseconds(Math.Min(ms, int.MaxValue))))
            {
                token.ThrowIfCancellationRequested();
            }
        }

        /// <summary>Waits until Minecraft is the window in front.</summary>
        internal void Gate()
        {
            token.ThrowIfCancellationRequested();
            if (GameWindow.IsActive) return;
            runner.WaitingForGame = true;
            runner.Log("Minecraftが前に来るのを待っています");
            while (!GameWindow.IsActive)
            {
                Sleep(150);
            }
            runner.WaitingForGame = false;
            runner.Log("再開します");
            Sleep(800); // give the game a moment after it comes back (and the pause screen time to close)
        }

        internal int Owner => owner;
        internal Engine Engine => engine;

        internal void Hotbar(double slot)
        {
            int n = (int)Math.Round(slot);
            if (n < 1 || n > 9) throw new ArgumentException("ホットバーは 1〜9 で指定します: " + slot);
            Gate();
            Input.KeyDown(n.ToString(), owner);
            Sleep(40);
            Input.KeyUp(n.ToString(), owner);
        }

        internal static JsValue Obj(Engine e, params (string, JsValue)[] fields)
        {
            var o = new JsObject(e);
            foreach (var (k, v) in fields) o.Set(k, v);
            return o;
        }

        // ---------------------------------------------------------------------------------------------

        public sealed class KeyApi
        {
            private readonly MacroApi a;
            internal KeyApi(MacroApi a) { this.a = a; }

            /// <summary>Presses a key once (or holds it for the given time).</summary>
            public void press(string name) => press(name, 50);

            public void press(string name, double ms)
            {
                Input.KeyFromName(name);
                a.Gate();
                Input.KeyDown(name, a.Owner);
                try { a.Sleep(ms); }
                finally { Input.KeyUp(name, a.Owner); }
            }

            public void hold(string name, double ms) => press(name, ms);

            public void down(string name)
            {
                Input.KeyFromName(name);
                a.Gate();
                Input.KeyDown(name, a.Owner);
            }

            public void up(string name) => Input.KeyUp(name, a.Owner);
        }

        public sealed class MouseApi
        {
            private readonly MacroApi a;
            internal MouseApi(MacroApi a) { this.a = a; }

            public void click() => click("left", 40);
            public void click(string button) => click(button, 40);

            public void click(string button, double ms)
            {
                a.Gate();
                Input.MouseDown(button, a.Owner);
                try { a.Sleep(ms); }
                finally { Input.MouseUp(button, a.Owner); }
            }

            public void hold(string button, double ms) => click(button, ms);

            public void down() => down("left");

            public void down(string button)
            {
                a.Gate();
                Input.MouseDown(button, a.Owner);
            }

            public void up() => up("left");
            public void up(string button) => Input.MouseUp(button, a.Owner);

            /// <summary>Clicks a spot on a screen (chest, shop...). x and y are fractions (0 to 1) of the game picture.</summary>
            public void clickAt(double x, double y) => clickAt(x, y, "left");

            public void clickAt(double x, double y, string button)
            {
                a.Gate();
                var area = GameWindow.ClientArea();
                if (area.IsEmpty) return;
                int sx = area.Left + (int)Math.Round(Math.Clamp(x, 0, 1) * (area.Width - 1));
                int sy = area.Top + (int)Math.Round(Math.Clamp(y, 0, 1) * (area.Height - 1));
                Input.MoveTo(sx, sy);
                a.Sleep(35);
                Input.MoveRelative(1, 0); // a small wiggle so the game notices the pointer moved
                Input.MoveRelative(-1, 0);
                a.Sleep(25);
                Input.MouseDown(button, a.Owner);
                try { a.Sleep(40); }
                finally { Input.MouseUp(button, a.Owner); }
            }

            /// <summary>Moves the pointer to a spot of the game picture without clicking.</summary>
            public void moveTo(double x, double y)
            {
                a.Gate();
                var area = GameWindow.ClientArea();
                if (area.IsEmpty) return;
                int sx = area.Left + (int)Math.Round(Math.Clamp(x, 0, 1) * (area.Width - 1));
                int sy = area.Top + (int)Math.Round(Math.Clamp(y, 0, 1) * (area.Height - 1));
                Input.MoveTo(sx, sy);
                Input.MoveRelative(1, 0);
                Input.MoveRelative(-1, 0);
            }

            /// <summary>Moves the mouse by a raw amount (turns the view while playing).</summary>
            public void move(double dx, double dy)
            {
                a.Gate();
                Input.MoveRelative((int)Math.Round(dx), (int)Math.Round(dy));
            }

            /// <summary>
            /// Turns the view. Positive yaw turns right, positive pitch looks down (degrees).
            /// How far one degree is depends on the mouse sensitivity in Minecraft: set it once in 設定.
            /// </summary>
            public void turn(double yaw) => turn(yaw, 0);

            public void turn(double yaw, double pitch)
            {
                a.Gate();
                double per = Settings.Current.TurnPerDegree;
                double remX = yaw * per, remY = pitch * per;
                const int step = 25;
                while (Math.Abs(remX) >= 1 || Math.Abs(remY) >= 1)
                {
                    int dx = (int)Math.Clamp(Math.Truncate(remX), -step, step);
                    int dy = (int)Math.Clamp(Math.Truncate(remY), -step, step);
                    Input.MoveRelative(dx, dy);
                    remX -= dx;
                    remY -= dy;
                    a.Sleep(4);
                    if (!GameWindow.IsActive) a.Gate();
                }
            }

            public void scroll(double notches)
            {
                a.Gate();
                Input.Wheel((int)Math.Round(notches));
            }
        }

        public sealed class ChatApi
        {
            private readonly MacroApi a;
            internal ChatApi(MacroApi a) { this.a = a; }

            /// <summary>Sends a chat message or a command (e.g. "/sell all").</summary>
            public void say(string text)
            {
                if (string.IsNullOrEmpty(text)) return;
                a.Gate();
                if (GameWindow.ScreenOpen())
                {
                    Input.TapKeyRaw(Keys.Escape);
                    a.Sleep(300);
                }
                Input.TapKeyRaw(Input.KeyFromName(Settings.Current.ChatKey));
                a.Sleep(450);
                a.Gate();
                if (Settings.Current.PasteChat)
                {
                    Paste(text);
                }
                else
                {
                    Input.TypeText(text);
                }
                a.Sleep(120);
                a.Gate();
                Input.TapKeyRaw(Keys.Enter);
                a.Sleep(300);
            }

            private void Paste(string text)
            {
                // the clipboard needs a thread of its own kind
                var t = new Thread(() => { try { Clipboard.SetText(text); } catch { } });
                t.SetApartmentState(ApartmentState.STA);
                t.Start();
                t.Join(2000);
                Input.KeyDown("ctrl", a.Owner);
                Input.KeyDown("v", a.Owner);
                a.Sleep(40);
                Input.KeyUp("v", a.Owner);
                Input.KeyUp("ctrl", a.Owner);
            }
        }

        public sealed class ScreenApi
        {
            private readonly MacroApi a;
            internal ScreenApi(MacroApi a) { this.a = a; }

            /// <summary>True while a screen (chest, inventory, chat, menu...) is open in Minecraft.</summary>
            public bool isOpen() => GameWindow.IsActive && GameWindow.ScreenOpen();

            /// <summary>Closes the open screen with Esc. Does nothing while you are just playing.</summary>
            public void close()
            {
                a.Gate();
                if (!GameWindow.ScreenOpen()) return;
                Input.TapKeyRaw(Keys.Escape);
                a.Sleep(200);
            }

            /// <summary>Waits until a screen opens. Returns false if none opened in time.</summary>
            public bool waitOpen(double ms)
            {
                var until = DateTime.Now.AddMilliseconds(ms);
                while (DateTime.Now < until)
                {
                    if (isOpen()) return true;
                    a.Sleep(50);
                }
                return isOpen();
            }

            public bool waitClosed(double ms)
            {
                var until = DateTime.Now.AddMilliseconds(ms);
                while (DateTime.Now < until)
                {
                    if (GameWindow.IsActive && !GameWindow.ScreenOpen()) return true;
                    a.Sleep(50);
                }
                return GameWindow.IsActive && !GameWindow.ScreenOpen();
            }

            /// <summary>The colour at a spot of the game picture: {r, g, b}.</summary>
            public JsValue pixel(double x, double y)
            {
                a.Gate();
                var c = ScreenReader.Pixel(x, y);
                return Obj(a.Engine, ("r", (int)c.R), ("g", (int)c.G), ("b", (int)c.B));
            }

            /// <summary>The average colour of a small square around a spot: {r, g, b}.</summary>
            public JsValue color(double x, double y)
            {
                a.Gate();
                var c = ScreenReader.AverageAt(x, y);
                return Obj(a.Engine, ("r", (int)c.R), ("g", (int)c.G), ("b", (int)c.B));
            }

            /// <summary>True if the colour around a spot is close to the given one ([r, g, b] or {r, g, b}).</summary>
            public bool matches(double x, double y, JsValue color) => matches(x, y, color, 40);

            public bool matches(double x, double y, JsValue color, double tolerance)
            {
                a.Gate();
                int r, g, b;
                if (color.IsArray())
                {
                    var arr = color.AsArray();
                    r = (int)arr[0].AsNumber(); g = (int)arr[1].AsNumber(); b = (int)arr[2].AsNumber();
                }
                else if (color.IsObject())
                {
                    var o = color.AsObject();
                    r = (int)o.Get("r").AsNumber(); g = (int)o.Get("g").AsNumber(); b = (int)o.Get("b").AsNumber();
                }
                else
                {
                    throw new ArgumentException("色は [r, g, b] の形で書きます");
                }
                var c = ScreenReader.AverageAt(x, y);
                return Math.Abs(c.R - r) <= tolerance && Math.Abs(c.G - g) <= tolerance && Math.Abs(c.B - b) <= tolerance;
            }

            /// <summary>Reads white text in a part of the game picture (fractions 0 to 1).</summary>
            public string text(double x, double y, double w, double h)
            {
                a.Gate();
                return ScreenReader.ReadText(ScreenReader.Part(x, y, w, h));
            }
        }

        public sealed class PlayerApi
        {
            private readonly MacroApi a;
            internal PlayerApi(MacroApi a) { this.a = a; }

            /// <summary>
            /// Your position {x, y, z}, read from the coordinates on screen (Minecraft settings → 座標を表示),
            /// or null when they cannot be read.
            /// </summary>
            public JsValue pos()
            {
                a.Gate();
                var p = ScreenReader.ReadPosition(out _);
                if (p == null) return JsValue.Null;
                return Obj(a.Engine, ("x", p[0]), ("y", p[1]), ("z", p[2]));
            }
        }

        public sealed class GameApi
        {
            private readonly MacroApi a;
            internal GameApi(MacroApi a) { this.a = a; }

            public bool isActive() => GameWindow.IsActive;

            /// <summary>Waits until Minecraft is the window in front.</summary>
            public void waitActive() => a.Gate();
        }
    }
}
