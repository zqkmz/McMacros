using System;
using System.Diagnostics;
using System.Drawing;
using System.Globalization;
using System.Threading;
using System.Threading.Tasks;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>Settings: turning calibration, chat, reading coordinates, and a check that Minecraft is found.</summary>
    internal sealed class SettingsForm : PaintedForm
    {
        private readonly TextBox turnField;
        private readonly System.Windows.Forms.Timer timer;
        private string testMessage = "";
        private Color testColor = Theme.Sub;
        private bool testing;
        private bool capturingChat;
        private bool sawGame;

        public SettingsForm()
        {
            Text = "設定";
            FormBorderStyle = FormBorderStyle.FixedDialog;
            MaximizeBox = MinimizeBox = false;
            ShowInTaskbar = false;
            StartPosition = FormStartPosition.CenterParent;
            KeyPreview = true;
            turnField = MakeField(Settings.Current.TurnPerDegree.ToString("0.###", CultureInfo.InvariantCulture));
            turnField.Leave += (_, __) => ReadTurn();
            turnField.KeyDown += (_, e) => { if (e.KeyCode == Keys.Enter) { e.SuppressKeyPress = true; ReadTurn(); } };
            timer = new System.Windows.Forms.Timer { Interval = 300 };
            timer.Tick += (_, __) =>
            {
                if (GameWindow.IsActive) sawGame = true;
                Invalidate();
            };
        }

        protected override void OnLoad(EventArgs e)
        {
            base.OnLoad(e);
            ClientSize = new Size((int)P(780), (int)P(680));
            CenterToParent();
            LayoutFields();
            timer.Start();
        }

        protected override void OnFormClosed(FormClosedEventArgs e)
        {
            timer.Stop();
            ReadTurn();
            Settings.Save();
            base.OnFormClosed(e);
        }

        private float L => P(32);
        private float R_ => ClientSize.Width - P(32);
        private RectangleF TurnFrame => new RectangleF(L + P(170), P(214), P(100), P(38));

        protected override void LayoutFields()
        {
            if (turnField != null) PlaceField(turnField, TurnFrame);
        }

        private void ReadTurn()
        {
            if (double.TryParse(turnField.Text.Trim(), NumberStyles.Float, CultureInfo.InvariantCulture, out double v) && v > 0.01 && v < 500)
            {
                Settings.Current.TurnPerDegree = v;
            }
            turnField.Text = Settings.Current.TurnPerDegree.ToString("0.###", CultureInfo.InvariantCulture);
        }

        private void SetTurn(double v)
        {
            Settings.Current.TurnPerDegree = Math.Round(Math.Clamp(v, 0.05, 500), 3);
            turnField.Text = Settings.Current.TurnPerDegree.ToString("0.###", CultureInfo.InvariantCulture);
            Settings.Save();
        }

        private void Section(Graphics g, ref float y, string title)
        {
            Theme.DrawText(g, title, Theme.Font(P(16), FontStyle.Bold), Theme.Accent, new RectangleF(L, y, R_ - L, P(28)));
            y += P(30);
            using var pen = new Pen(Theme.CardLine);
            g.DrawLine(pen, L, y, R_, y);
            y += P(10);
        }

        protected override void PaintContent(Graphics g)
        {
            float y = P(20);
            Theme.DrawText(g, "設定", Theme.Font(P(22), FontStyle.Bold), Theme.Accent, new RectangleF(L, y, P(200), P(34)));
            y += P(50);

            // --- Minecraft found? ---
            Section(g, ref y, "Minecraftの見つけ方");
            string found = sawGame ? "● Minecraft（統合版）を見つけられました" : "○ Minecraftに切り替えると、ここで見つかったか分かります";
            Theme.DrawText(g, found, Theme.Font(P(14), FontStyle.Bold), sawGame ? Theme.On : Theme.Dim, new RectangleF(L, y, R_ - L, P(26)));
            y += P(30);
            Theme.DrawText(g, "対象のプログラム名: " + string.Join(", ", Settings.Current.GameProcesses), Theme.Font(P(13)), Theme.Dim, new RectangleF(L, y, R_ - L, P(22)));
            y += P(40);

            // --- turning ---
            Section(g, ref y, "視点の回り方（ブレイズXP・玄武岩掘りなどで使います）");
            Theme.DrawText(g, "1度あたりの移動量", Theme.Font(P(14)), Theme.Dim, new RectangleF(L, TurnFrame.Top, P(170), TurnFrame.Height));
            FieldFrame(g, turnField);
            float bx = TurnFrame.Right + P(16);
            Button(g, new RectangleF(bx, TurnFrame.Top, P(44), TurnFrame.Height), "minus", "−", Look.Normal, () => SetTurn(Settings.Current.TurnPerDegree * 0.95));
            Button(g, new RectangleF(bx + P(52), TurnFrame.Top, P(44), TurnFrame.Height), "plus", "＋", Look.Normal, () => SetTurn(Settings.Current.TurnPerDegree * 1.05));
            Button(g, new RectangleF(bx + P(110), TurnFrame.Top, P(200), TurnFrame.Height), "turntest", "テスト（真後ろを向く）", Look.Primary, TurnTest, !testing);
            y = TurnFrame.Bottom + P(10);
            Theme.DrawWrapped(g, "テストを押してから10秒以内にMinecraftに切り替えると、180度回ります。真後ろを向けばOK。回りすぎなら「−」、足りなければ「＋」。Minecraftのマウス感度を変えたら、やり直してください。",
                Theme.Font(P(13)), Theme.Sub, new RectangleF(L, y, R_ - L, P(44)));
            y += P(58);

            // --- chat ---
            Section(g, ref y, "チャット・コマンド");
            var chatBox = new RectangleF(L + P(170), y, P(140), P(34));
            Theme.DrawText(g, "チャットを開くキー", Theme.Font(P(14)), Theme.Dim, new RectangleF(L, y, P(170), P(34)));
            Theme.Shape(g, chatBox, P(4), 1 | 4, capturingChat ? Theme.CardSel : Theme.Field, capturingChat ? Theme.Warn : IsHover("chatkey") ? Theme.LineBright : Theme.CardLineHi);
            Theme.DrawText(g, capturingChat ? "キーを押す…" : Theme.KeyLabel(Settings.Current.ChatKey), Theme.Font(P(15), FontStyle.Bold), capturingChat ? Theme.Warn : Theme.BadgeText, chatBox, StringAlignment.Center);
            AddHit(chatBox, "chatkey", () => capturingChat = !capturingChat);
            CheckRow(g, new RectangleF(chatBox.Right + P(30), y, P(320), P(34)), "paste", "貼り付けで入力する（文字が打てない時）", Settings.Current.PasteChat,
                () => { Settings.Current.PasteChat = !Settings.Current.PasteChat; Settings.Save(); });
            y += P(54);

            // --- coordinates ---
            Section(g, ref y, "座標の読み取り（Minecraftの設定で「座標を表示」をオンにします）");
            Button(g, new RectangleF(L, y, P(220), P(38)), "postest", "読み取りテスト", Look.Primary, PosTest, !testing);
            Theme.DrawWrapped(g, ScreenReader.OcrAvailable ? "押してから10秒以内にMinecraftに切り替えると、画面左上の座標を読みます。" : "このPCでは文字の読み取り（Windowsの機能）が使えないようです。",
                Theme.Font(P(13)), Theme.Sub, new RectangleF(L + P(236), y - P(2), R_ - L - P(236), P(44)));
            y += P(54);

            // --- others ---
            CheckRow(g, new RectangleF(L, y, P(420), P(30)), "hud", "動いているマクロを画面右上に表示する", Settings.Current.HudEnabled,
                () => { Settings.Current.HudEnabled = !Settings.Current.HudEnabled; Settings.Save(); });
            y += P(36);
            CheckRow(g, new RectangleF(L, y, R_ - L, P(30)), "unpause", "Minecraftに戻った時、ポーズ画面を自動で閉じる（マクロが動いている時だけ）", Settings.Current.AutoUnpause,
                () => { Settings.Current.AutoUnpause = !Settings.Current.AutoUnpause; Settings.Save(); });

            if (testMessage.Length > 0)
            {
                Theme.DrawText(g, testMessage, Theme.Font(P(14), FontStyle.Bold), testColor, new RectangleF(L, ClientSize.Height - P(96), R_ - L, P(28)));
            }
            float bw = P(130);
            Button(g, new RectangleF(R_ - bw, ClientSize.Height - P(60), bw, P(40)), "close", "閉じる", Look.Primary, Close);
        }

        protected override void OnKeyDown(KeyEventArgs e)
        {
            if (capturingChat)
            {
                e.Handled = e.SuppressKeyPress = true;
                if (e.KeyCode != Keys.Escape)
                {
                    Settings.Current.ChatKey = e.KeyCode == Keys.Oem2 ? "/" : e.KeyCode.ToString();
                    Settings.Save();
                }
                capturingChat = false;
                Invalidate();
                return;
            }
            if (e.KeyCode == Keys.Escape) { Close(); return; }
            base.OnKeyDown(e);
        }

        private void Message(string text, Color color)
        {
            if (IsDisposed) return;
            BeginInvoke(new Action(() => { testMessage = text; testColor = color; Invalidate(); }));
        }

        /// <summary>Waits up to 10 seconds for Minecraft to come to the front.</summary>
        private bool WaitForGame()
        {
            for (int i = 0; i < 100; i++)
            {
                if (GameWindow.IsActive) return true;
                Message($"Minecraftに切り替えてください…（あと{10 - i / 10}秒）", Theme.Warn);
                Thread.Sleep(100);
            }
            return false;
        }

        private void TurnTest()
        {
            ReadTurn();
            testing = true;
            Task.Run(() =>
            {
                try
                {
                    if (!WaitForGame()) { Message("Minecraftが見つからなかったので、テストをやめました", Theme.Danger); return; }
                    Thread.Sleep(700);
                    double remain = 180 * Settings.Current.TurnPerDegree;
                    while (Math.Abs(remain) >= 1 && GameWindow.IsActive)
                    {
                        int dx = (int)Math.Clamp(Math.Truncate(remain), -25, 25);
                        Input.MoveRelative(dx, 0);
                        remain -= dx;
                        Thread.Sleep(4);
                    }
                    Message("回しました。真後ろを向いたか確かめて、ずれていたら数字を調整してください", Theme.On);
                }
                finally
                {
                    testing = false;
                }
            });
        }

        private void PosTest()
        {
            testing = true;
            Task.Run(() =>
            {
                try
                {
                    if (!WaitForGame()) { Message("Minecraftが見つからなかったので、テストをやめました", Theme.Danger); return; }
                    Thread.Sleep(500);
                    var p = ScreenReader.ReadPosition(out string seen);
                    if (p != null) Message($"読めました：X {p[0]} / Y {p[1]} / Z {p[2]}", Theme.On);
                    else Message("読めませんでした（見えた文字：" + (string.IsNullOrWhiteSpace(seen) ? "なし" : seen.Replace("\n", " ")) + "）", Theme.Danger);
                }
                catch (Exception ex)
                {
                    Message("読み取りでエラー: " + ex.Message, Theme.Danger);
                }
                finally
                {
                    testing = false;
                }
            });
        }
    }
}
