using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.Drawing;
using System.IO;
using System.Linq;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>The main window: macro cards on the left, details of the selected one on the right.</summary>
    internal sealed class MainForm : PaintedForm
    {
        private readonly TextBox search;
        private readonly Timer timer;
        private readonly HudForm hud;
        private MacroConfig selected;
        private float scroll;
        private bool capturingKey;

        // keys Minecraft already uses: warn when one of these is picked as a toggle key
        private static readonly HashSet<Keys> GameKeys = new HashSet<Keys>
        {
            Keys.W, Keys.A, Keys.S, Keys.D, Keys.Space, Keys.LShiftKey, Keys.ShiftKey, Keys.E, Keys.Q, Keys.T, Keys.Escape,
            Keys.D1, Keys.D2, Keys.D3, Keys.D4, Keys.D5, Keys.D6, Keys.D7, Keys.D8, Keys.D9, Keys.Enter, Keys.Oem2,
            Keys.LControlKey, Keys.ControlKey, Keys.F1, Keys.F2, Keys.F3, Keys.F5, Keys.F11,
        };

        public MainForm()
        {
            Text = "McMacros 統合版";
            KeyPreview = true;
            MinimumSize = new Size(900, 560);
            StartPosition = FormStartPosition.CenterScreen;
            search = MakeField();
            search.TextChanged += (_, __) => { scroll = 0; Invalidate(); };
            timer = new Timer { Interval = 500 };
            timer.Tick += (_, __) => { Invalidate(); hud?.Refresh_(); };
            hud = new HudForm();
            MacroManager.Changed += () => { if (IsHandleCreated) BeginInvoke(new Action(Invalidate)); };
            Hooks.RecordingChanged += () => Invalidate();
            selected = Settings.Current.Macros.FirstOrDefault();
        }

        protected override void OnLoad(EventArgs e)
        {
            base.OnLoad(e);
            ClientSize = new Size((int)P(1160), (int)P(720));
            CenterToScreen();
            Hooks.Install(this);
            MacroManager.StartFocusWatcher();
            timer.Start();
            hud.Show();
            foreach (var m in Settings.Current.Macros.Where(m => m.StartWithApp)) MacroManager.RunnerFor(m).Start();
            LayoutFields();
        }

        protected override void OnFormClosing(FormClosingEventArgs e)
        {
            timer.Stop();
            MacroManager.StopAll();
            Hooks.Uninstall();
            Settings.Save();
            hud.Close();
            base.OnFormClosing(e);
        }

        // ---- layout ----

        private RectangleF HeaderRect => new RectangleF(0, 0, ClientSize.Width, P(56));
        private float Margin_ => P(20);
        private float PanelWidth => P(380);
        private RectangleF ListArea => RectangleF.FromLTRB(Margin_, P(128), ClientSize.Width - PanelWidth - Margin_ * 2, ClientSize.Height - P(40));
        private RectangleF PanelRect => RectangleF.FromLTRB(ClientSize.Width - PanelWidth - Margin_, P(72), ClientSize.Width - Margin_, ClientSize.Height - P(40));
        private RectangleF SearchFrame
        {
            get
            {
                var l = ListArea;
                float w = Math.Min(P(300), l.Width * 0.4f);
                return new RectangleF(l.Right - w, P(74), w, P(38));
            }
        }

        private float CardH => P(64);
        private float CardGap => P(10);

        protected override void LayoutFields()
        {
            if (search == null) return;
            PlaceField(search, SearchFrame);
        }

        private List<MacroConfig> VisibleMacros()
        {
            string q = search.Text.Trim();
            var all = Settings.Current.Macros;
            if (q.Length == 0) return all.ToList();
            return all.Where(m => m.Name.IndexOf(q, StringComparison.OrdinalIgnoreCase) >= 0 || m.File.IndexOf(q, StringComparison.OrdinalIgnoreCase) >= 0).ToList();
        }

        // ---- painting ----

        protected override void PaintContent(Graphics g)
        {
            PaintHeader(g);
            PaintToolbar(g);
            PaintList(g);
            PaintPanel(g);
            string hint = Hooks.Recording
                ? $"● 録画中：Minecraftの中でクリックした場所を覚えています（{Hooks.RecordedCount}回）。{Hooks.StopRecordingKey}で終わります"
                : "マクロはMinecraftが前にある時だけ動きます。オン・オフのキーはMinecraftの中で押してください。";
            Theme.DrawText(g, hint, Theme.Font(P(13)), Hooks.Recording ? Theme.RecLine : Theme.Dim,
                new RectangleF(Margin_, ClientSize.Height - P(34), ClientSize.Width - Margin_ * 2, P(28)));
        }

        private void PaintHeader(Graphics g)
        {
            var h = HeaderRect;
            using (var b = new SolidBrush(Theme.Header)) g.FillRectangle(b, h);
            using (var pen = new Pen(Theme.HeaderLine)) g.DrawLine(pen, h.Left, h.Bottom - 1, h.Right, h.Bottom - 1);

            var titleFont = Theme.Font(P(22), FontStyle.Bold);
            Theme.DrawText(g, "McMacros", titleFont, Theme.Accent, new RectangleF(Margin_, 0, P(200), h.Height));
            float tw = Theme.TextWidth(g, "McMacros", titleFont);
            var tag = new RectangleF(Margin_ + tw + P(10), h.Height / 2 - P(11), P(58), P(22));
            Theme.Shape(g, tag, P(3), 1 | 4, Theme.Badge, Theme.BadgeLine);
            Theme.DrawText(g, "統合版", Theme.Font(P(12), FontStyle.Bold), Theme.BadgeText, tag, StringAlignment.Center);

            int running = MacroManager.RunningCount;
            string count = $"動作中 {running} / 登録 {Settings.Current.Macros.Count}";
            var cf = Theme.Font(P(15));
            float cw = Theme.TextWidth(g, count, cf) + P(22);
            float cx = (ClientSize.Width - cw) / 2;
            using (var b = new SolidBrush(running > 0 ? Theme.On : Theme.Off)) g.FillRectangle(b, cx, h.Height / 2 - P(5), P(10), P(10));
            Theme.DrawText(g, count, cf, Theme.Text, new RectangleF(cx + P(18), 0, cw, h.Height));

            float bw = P(110), bh = P(34), by = (h.Height - bh) / 2, x = ClientSize.Width - Margin_ - bw;
            Button(g, new RectangleF(x, by, bw, bh), "h_settings", "設定", Look.Normal, OpenSettings);
            x -= bw + P(10);
            Button(g, new RectangleF(x, by, bw, bh), "h_folder", "フォルダを開く", Look.Normal, OpenFolder);
            x -= bw + P(10);
            Button(g, new RectangleF(x, by, bw, bh), "h_stop", "全部止める", Look.Danger, () => MacroManager.StopAll(), running > 0);
        }

        private void PaintToolbar(Graphics g)
        {
            var l = ListArea;
            float y = P(74), h = P(38);
            Button(g, new RectangleF(l.Left, y, P(170), h), "t_new", "＋ 新しいマクロ", Look.Primary, () => OpenWizard(false));
            Button(g, new RectangleF(l.Left + P(182), y, P(160), h), "t_rec", "● クリック録画", Look.Rec, () => OpenWizard(true));
            var sf = SearchFrame;
            Theme.DrawText(g, "検索", Theme.Font(P(14)), Theme.Dim, new RectangleF(sf.Left - P(52), y, P(44), h), StringAlignment.Far);
            FieldFrame(g, search);
        }

        private void PaintList(Graphics g)
        {
            var area = ListArea;
            var list = VisibleMacros();
            float content = list.Count * (CardH + CardGap);
            float maxScroll = Math.Max(0, content - area.Height);
            scroll = Math.Clamp(scroll, 0, maxScroll);

            var clip = g.Clip;
            g.SetClip(RectangleF.Inflate(area, P(2), P(2)));
            if (list.Count == 0)
            {
                Theme.DrawText(g, Settings.Current.Macros.Count == 0 ? "マクロがありません。「＋ 新しいマクロ」から作れます。" : "見つかりません",
                    Theme.Font(P(15)), Theme.Dim, new RectangleF(area.Left, area.Top + P(20), area.Width, P(30)), StringAlignment.Center);
            }
            float y = area.Top - scroll;
            foreach (var m in list)
            {
                var r = new RectangleF(area.Left, y, area.Width - (maxScroll > 0 ? P(12) : 0), CardH);
                if (r.Bottom >= area.Top && r.Top <= area.Bottom) PaintCard(g, r, m);
                y += CardH + CardGap;
            }
            g.Clip = clip;

            if (maxScroll > 0)
            {
                float trackH = area.Height;
                float thumbH = Math.Max(P(30), trackH * area.Height / content);
                float thumbY = area.Top + (trackH - thumbH) * (scroll / maxScroll);
                using var b = new SolidBrush(Theme.CardLine);
                g.FillRectangle(b, area.Right - P(5), area.Top, P(4), trackH);
                using var b2 = new SolidBrush(Theme.CardLineHi);
                g.FillRectangle(b2, area.Right - P(6), thumbY, P(6), thumbH);
            }
        }

        private void PaintCard(Graphics g, RectangleF r, MacroConfig m)
        {
            var runner = MacroManager.RunnerFor(m);
            bool on = runner.Running;
            bool sel = m == selected;
            string id = "card_" + m.GetHashCode();
            string swId = "sw_" + m.GetHashCode();
            bool hover = IsHover(id);

            Theme.Shape(g, r, P(8), 1 | 4, sel ? Theme.CardSel : Theme.Card, sel ? Theme.LineBright : hover ? Theme.CardLineHi : Theme.CardLine, sel ? P(1.6f) : 1);
            AddHit(r, id, () => { selected = m; capturingKey = false; });

            float pad = P(16);
            using (var b = new SolidBrush(on ? (runner.WaitingForGame ? Theme.Warn : Theme.On) : Theme.Off))
                g.FillRectangle(b, r.Left + pad, r.Top + r.Height / 2 - P(5), P(10), P(10));

            float x = r.Left + pad + P(24);
            float nameW = Math.Max(P(120), r.Width * 0.34f);
            Theme.DrawText(g, m.Name, Theme.Font(P(16), FontStyle.Bold), Theme.Text, new RectangleF(x, r.Top + P(9), nameW, P(24)));
            Theme.DrawText(g, m.File, Theme.Font(P(13)), Theme.Dim, new RectangleF(x, r.Top + P(34), nameW, P(20)));

            float colHow = x + nameW + P(12);
            float swW = P(46), swH = P(22);
            float swX = r.Right - pad - swW;
            float statusX = swX - P(150);
            float badgeX = statusX - P(70);
            if (badgeX - colHow > P(90))
            {
                Theme.DrawText(g, "キーでオン・オフ", Theme.Font(P(13)), Theme.Sub, new RectangleF(colHow, r.Top, badgeX - colHow - P(8), r.Height));
            }

            var badge = new RectangleF(badgeX, r.Top + r.Height / 2 - P(14), P(56), P(28));
            Theme.Shape(g, badge, P(3), 1 | 4, Theme.Badge, Theme.BadgeLine);
            Theme.DrawText(g, Theme.KeyLabel(m.ToggleKey), Theme.Font(P(14), FontStyle.Bold), Theme.BadgeText, badge, StringAlignment.Center);

            string status;
            Color sc;
            if (on && runner.WaitingForGame) { status = "待機中 " + Theme.FormatTime(runner.RunningTime); sc = Theme.Warn; }
            else if (on) { status = "動作中 " + Theme.FormatTime(runner.RunningTime); sc = Theme.Time; }
            else if (runner.LastError != null) { status = "エラー"; sc = Theme.Danger; }
            else { status = "停止中"; sc = Theme.Dim; }
            Theme.DrawText(g, status, Theme.Font(P(14), on ? FontStyle.Bold : FontStyle.Regular), sc, new RectangleF(statusX, r.Top, P(140), r.Height));

            var sw = new RectangleF(swX, r.Top + (r.Height - swH) / 2, swW, swH);
            PaintSwitch(g, sw, on, IsHover(swId));
            AddHit(RectangleF.Inflate(sw, P(4), P(8)), swId, () => MacroManager.Toggle(m));
        }

        private void PaintSwitch(Graphics g, RectangleF r, bool on, bool hover)
        {
            Theme.Shape(g, r, P(3), 1 | 4, on ? Theme.OnDim : Theme.OffFill, on ? Theme.On : hover ? Theme.CardLineHi : Theme.OffLine, P(1.4f));
            float k = r.Height - P(8);
            var knob = new RectangleF(on ? r.Right - k - P(4) : r.Left + P(4), r.Top + P(4), k, k);
            using var b = new SolidBrush(on ? Theme.On : Theme.OffKnob);
            g.FillRectangle(b, knob);
        }

        private void PaintPanel(Graphics g)
        {
            var p = PanelRect;
            Theme.Shape(g, p, P(14), 2 | 8, Theme.Panel, Theme.PanelLine);
            float pad = P(22);
            float x1 = p.Left + pad, x2 = p.Right - pad;
            if (selected == null || !Settings.Current.Macros.Contains(selected))
            {
                selected = null;
                Theme.DrawText(g, "マクロを選んでください", Theme.Font(P(15)), Theme.Dim, new RectangleF(x1, p.Top + P(30), x2 - x1, P(30)), StringAlignment.Center);
                return;
            }
            var m = selected;
            var runner = MacroManager.RunnerFor(m);
            float y = p.Top + P(20);

            // title (click to rename)
            using (var b = new SolidBrush(runner.Running ? Theme.On : Theme.Off)) g.FillRectangle(b, x1, y + P(11), P(11), P(11));
            var titleR = new RectangleF(x1 + P(22), y, x2 - x1 - P(22), P(34));
            bool th = IsHover("p_title");
            Theme.DrawText(g, m.Name + (th ? "  ✎" : ""), Theme.Font(P(20), FontStyle.Bold), th ? Theme.Accent : Theme.Text, titleR);
            AddHit(titleR, "p_title", () => Rename(m));
            y += P(50);

            float labelW = P(110);
            void Row(string label, string value, Color color, string id, Action click)
            {
                var rr = new RectangleF(x1, y, x2 - x1, P(32));
                bool hv = id != null && IsHover(id);
                if (hv) Theme.Shape(g, RectangleF.Inflate(rr, P(6), 0), P(3), 1 | 4, Theme.CardSel, Color.Empty);
                Theme.DrawText(g, label, Theme.Font(P(14)), Theme.Dim, new RectangleF(x1, y, labelW, rr.Height));
                Theme.DrawText(g, value, Theme.Font(P(15)), color, new RectangleF(x1 + labelW, y, rr.Width - labelW - P(26), rr.Height));
                if (click != null)
                {
                    Theme.DrawText(g, "✎", Theme.Font(P(14)), hv ? Theme.Accent : Theme.Dim, new RectangleF(rr.Right - P(22), y, P(22), rr.Height), StringAlignment.Far);
                    AddHit(rr, id, click);
                }
                y += P(38);
            }

            Row("ファイル", m.File, Theme.Text, null, null);
            Row("起動のしかた", "キーでオン・オフ", Theme.Text, null, null);
            string keyText = capturingKey ? "キーを押してください…（Deleteで消す）" : string.IsNullOrEmpty(m.ToggleKey) ? "なし（クリックで設定）" : Theme.KeyLabel(m.ToggleKey);
            Row("キー", keyText, capturingKey ? Theme.Warn : Theme.Text, "p_key", () => capturingKey = !capturingKey);
            if (!capturingKey && Enum.TryParse<Keys>(m.ToggleKey ?? "", out var tk) && GameKeys.Contains(tk))
            {
                Theme.DrawText(g, "※ Minecraftでも使うキーです。F6〜F10などがおすすめ", Theme.Font(P(12)), Theme.Warn, new RectangleF(x1 + labelW, y - P(10), x2 - x1 - labelW, P(18)));
                y += P(12);
            }
            string state = runner.Running ? (runner.WaitingForGame ? "Minecraftが前に来るのを待っています" : "動作中 " + Theme.FormatTime(runner.RunningTime)) : "停止中";
            Row("動作時間", state, runner.Running ? Theme.Time : Theme.Dim, null, null);

            y += P(4);
            using (var pen = new Pen(Theme.CardLine)) g.DrawLine(pen, x1, y, x2, y);
            y += P(14);
            CheckRow(g, new RectangleF(x1, y, x2 - x1, P(30)), "p_hud", "画面右上に表示する", m.ShowInHud, () => { m.ShowInHud = !m.ShowInHud; Settings.Save(); });
            y += P(36);
            CheckRow(g, new RectangleF(x1, y, x2 - x1, P(30)), "p_auto", "このアプリを起動したら開始", m.StartWithApp, () => { m.StartWithApp = !m.StartWithApp; Settings.Save(); });
            y += P(44);

            // log
            float bottomButtons = p.Bottom - pad - P(40);
            var logR = RectangleF.FromLTRB(x1, y, x2, bottomButtons - P(16));
            if (logR.Height > P(50))
            {
                Theme.DrawText(g, "ログ", Theme.Font(P(13), FontStyle.Bold), Theme.Dim, new RectangleF(x1, y, P(60), P(20)));
                var box = RectangleF.FromLTRB(x1, y + P(24), x2, logR.Bottom);
                Theme.Shape(g, box, P(4), 1 | 4, Theme.Field, Theme.CardLine);
                var lines = runner.RecentLog();
                float lh = P(19);
                int fit = Math.Max(0, (int)((box.Height - P(12)) / lh));
                var show = lines.Skip(Math.Max(0, lines.Length - fit)).ToArray();
                float ly = box.Top + P(6);
                if (show.Length == 0)
                {
                    Theme.DrawText(g, "（まだ何もありません）", Theme.Font(P(12)), Theme.Off, new RectangleF(box.Left + P(8), ly, box.Width - P(16), lh));
                }
                foreach (var line in show)
                {
                    bool err = line.Contains("エラー") || line.Contains("まちがい");
                    Theme.DrawText(g, line, Theme.Font(P(12)), err ? Theme.Danger : Theme.Sub, new RectangleF(box.Left + P(8), ly, box.Width - P(16), lh));
                    ly += lh;
                }
            }

            float bw = (x2 - x1 - P(20)) / 3;
            Button(g, new RectangleF(x1, bottomButtons, bw, P(40)), "p_edit", "編集", Look.Primary, () => EditFile(m));
            Button(g, new RectangleF(x1 + bw + P(10), bottomButtons, bw, P(40)), "p_run", runner.Running ? "停止" : "開始",
                runner.Running ? Look.Rec : Look.Good, () => MacroManager.Toggle(m));
            Button(g, new RectangleF(x1 + (bw + P(10)) * 2, bottomButtons, bw, P(40)), "p_del", "削除", Look.Danger, () => Delete(m));
        }

        // ---- input ----

        protected override void OnMouseWheel(MouseEventArgs e)
        {
            base.OnMouseWheel(e);
            if (ListArea.Contains(e.Location))
            {
                scroll -= e.Delta / 120f * (CardH + CardGap);
                Invalidate();
            }
        }

        protected override void OnKeyDown(KeyEventArgs e)
        {
            if (capturingKey && selected != null)
            {
                e.Handled = true;
                e.SuppressKeyPress = true;
                Keys k = e.KeyCode;
                if (k == Keys.ShiftKey) k = Keys.LShiftKey;
                if (k == Keys.ControlKey) k = Keys.LControlKey;
                if (k == Keys.Escape) { capturingKey = false; Invalidate(); return; }
                if (k == Keys.Delete || k == Keys.Back) selected.ToggleKey = "";
                else selected.ToggleKey = k.ToString();
                capturingKey = false;
                Settings.Save();
                Invalidate();
                return;
            }
            base.OnKeyDown(e);
        }

        // ---- actions ----

        private void OpenFolder()
        {
            try { Process.Start(new ProcessStartInfo("explorer.exe", "\"" + Settings.MacroFolder + "\"") { UseShellExecute = true }); } catch { }
        }

        private void OpenSettings()
        {
            using var f = new SettingsForm();
            f.ShowDialog(this);
            Invalidate();
        }

        private void OpenWizard(bool record)
        {
            using var f = new NewMacroForm(record);
            if (f.ShowDialog(this) == DialogResult.OK && f.Created_ != null)
            {
                selected = f.Created_;
                scroll = float.MaxValue; // new macros are at the end
            }
            Invalidate();
        }

        public static void EditFile(MacroConfig m)
        {
            string path = Path.Combine(Settings.MacroFolder, m.File);
            try { Process.Start(new ProcessStartInfo("notepad.exe", "\"" + path + "\"") { UseShellExecute = true }); } catch { }
        }

        private void Rename(MacroConfig m)
        {
            string name = Dialogs.AskText(this, "名前を変える", "新しい名前", m.Name);
            if (string.IsNullOrWhiteSpace(name)) return;
            m.Name = name.Trim();
            Settings.Save();
        }

        private void Delete(MacroConfig m)
        {
            if (!Dialogs.Confirm(this, "削除", $"「{m.Name}」を一覧から削除しますか？\nスクリプトのファイルは残ります。", "削除する")) return;
            MacroManager.Forget(m);
            Settings.Current.Macros.Remove(m);
            Settings.Save();
            selected = Settings.Current.Macros.FirstOrDefault();
        }
    }
}
