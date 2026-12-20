using System;
using System.Collections.Generic;
using System.Drawing;
using System.IO;
using System.Linq;
using System.Text;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>Three steps to make a macro: how (write / existing file / record clicks) → key → name.</summary>
    internal sealed class NewMacroForm : PaintedForm
    {
        private enum Source { Write, Existing, Record }
        private enum RecordKind { Shop, Confirm }

        private int step = 1;
        private Source source;
        private bool loopTemplate = true;
        private string existingPath;
        private List<RecordedClick> clicks = new List<RecordedClick>();
        private RecordKind recordKind = RecordKind.Shop;
        private bool repeat = true;
        private string key = "";
        private bool capturing;
        private bool showInHud = true, autostart;
        private string error;

        private readonly TextBox fileField, commandField, rightClickField, nameField;

        public MacroConfig Created_ { get; private set; }

        public NewMacroForm(bool record)
        {
            Text = "新しいマクロ";
            FormBorderStyle = FormBorderStyle.FixedDialog;
            MaximizeBox = MinimizeBox = false;
            ShowInTaskbar = false;
            StartPosition = FormStartPosition.CenterParent;
            KeyPreview = true;
            source = record ? Source.Record : Source.Write;
            fileField = MakeField(UniqueFileName("my_macro"));
            commandField = MakeField("/shop");
            rightClickField = MakeField("0");
            nameField = MakeField("");
            Hooks.RecordingChanged += OnRecordingChanged;
        }

        protected override void OnFormClosed(FormClosedEventArgs e)
        {
            Hooks.RecordingChanged -= OnRecordingChanged;
            if (Hooks.Recording) Hooks.StopRecording();
            base.OnFormClosed(e);
        }

        private void OnRecordingChanged()
        {
            if (IsDisposed) return;
            if (!Hooks.Recording && recordingStarted)
            {
                recordingStarted = false;
                clicks = Hooks.StopRecording();
                Activate();
            }
            Invalidate();
        }

        private bool recordingStarted;

        protected override void OnLoad(EventArgs e)
        {
            base.OnLoad(e);
            ClientSize = new Size((int)P(820), (int)P(600));
            CenterToParent();
            LayoutFields();
        }

        private static string UniqueFileName(string stem)
        {
            string name = stem;
            for (int i = 2; File.Exists(Path.Combine(Settings.MacroFolder, name + ".js")); i++) name = stem + "_" + i;
            return name;
        }

        // ---- layout ----

        private float L => P(32);
        private float R_ => ClientSize.Width - P(32);
        private float ContentTop => P(130);

        private RectangleF FileFrame => new RectangleF(L + P(120), ContentTop + P(170), P(300), P(38));
        private RectangleF CommandFrame => new RectangleF(L + P(210), ContentTop + P(300), P(220), P(38));
        private RectangleF RightClickFrame => new RectangleF(L + P(210), ContentTop + P(348), P(80), P(38));
        private RectangleF NameFrame => new RectangleF(L + P(90), ContentTop + P(30), P(380), P(38));

        protected override void LayoutFields()
        {
            if (nameField == null) return;
            PlaceField(fileField, FileFrame);
            PlaceField(commandField, CommandFrame);
            PlaceField(rightClickField, RightClickFrame);
            PlaceField(nameField, NameFrame);
            fileField.Visible = step == 1 && source == Source.Write;
            bool recordDone = step == 1 && source == Source.Record && clicks.Count > 0 && !Hooks.Recording;
            commandField.Visible = recordDone && recordKind == RecordKind.Shop;
            rightClickField.Visible = recordDone && recordKind == RecordKind.Shop;
            nameField.Visible = step == 3;
        }

        private void Changed()
        {
            error = null;
            LayoutFields();
            Invalidate();
        }

        // ---- painting ----

        protected override void PaintContent(Graphics g)
        {
            Theme.DrawText(g, "新しいマクロ", Theme.Font(P(22), FontStyle.Bold), Theme.Accent, new RectangleF(L, P(18), P(300), P(36)));
            string[] steps = { "作り方", "キー", "名前と設定" };
            float sx = L;
            for (int i = 0; i < steps.Length; i++)
            {
                bool cur = i + 1 == step, done = i + 1 < step;
                var r = new RectangleF(sx, P(66), P(150), P(34));
                Theme.Shape(g, r, P(5), 1 | 4, cur ? Theme.Primary : Theme.Card, cur ? Theme.LineBright : done ? Theme.On : Theme.CardLine);
                Theme.DrawText(g, (i + 1) + "  " + steps[i], Theme.Font(P(14), cur ? FontStyle.Bold : FontStyle.Regular), cur ? Theme.PrimaryText : done ? Theme.On : Theme.Dim, r, StringAlignment.Center);
                sx += P(162);
            }

            if (step == 1) PaintStep1(g);
            else if (step == 2) PaintStep2(g);
            else PaintStep3(g);

            if (!string.IsNullOrEmpty(error))
            {
                Theme.DrawText(g, error, Theme.Font(P(14), FontStyle.Bold), Theme.Danger, new RectangleF(L, ClientSize.Height - P(100), R_ - L, P(28)));
            }

            float bw = P(130), bh = P(40), by = ClientSize.Height - bh - P(24);
            Button(g, new RectangleF(L, by, bw, bh), "cancel", "キャンセル", Look.Quiet, () => { DialogResult = DialogResult.Cancel; Close(); });
            if (step > 1) Button(g, new RectangleF(R_ - bw * 2 - P(12), by, bw, bh), "back", "戻る", Look.Normal, () => { step--; capturing = false; Changed(); });
            Button(g, new RectangleF(R_ - bw, by, bw, bh), "next", step == 3 ? "作成" : "次へ", Look.Primary, Next, !Hooks.Recording);
        }

        private void PaintStep1(Graphics g)
        {
            float y = ContentTop;
            float w = (R_ - L - P(24)) / 3, h = P(118);
            Tile(g, new RectangleF(L, y, w, h), "s_write", "新しく書く", "空のファイルか、ひな形から自分で書きます", source == Source.Write, () => { source = Source.Write; Changed(); });
            Tile(g, new RectangleF(L + w + P(12), y, w, h), "s_file", "今あるファイル", "Macrosフォルダや、ほかの場所にある .js ファイルを使います", source == Source.Existing, () => { source = Source.Existing; Changed(); });
            Tile(g, new RectangleF(L + (w + P(12)) * 2, y, w, h), "s_rec", "クリック録画で作る", "Minecraftでクリックした場所を覚えて、同じようにクリックします（ショップなど）", source == Source.Record, () => { source = Source.Record; Changed(); });
            y += h + P(30);

            var label = Theme.Font(P(14));
            if (source == Source.Write)
            {
                Theme.DrawText(g, "ファイル名", label, Theme.Dim, new RectangleF(L, FileFrame.Top, P(110), FileFrame.Height));
                FieldFrame(g, fileField);
                Theme.DrawText(g, ".js", label, Theme.Dim, new RectangleF(FileFrame.Right + P(10), FileFrame.Top, P(40), FileFrame.Height));
                float ty = FileFrame.Bottom + P(22);
                float tw = (R_ - L - P(12)) / 2;
                Tile(g, new RectangleF(L, ty, tw, P(92)), "t_loop", "ずっと動く", "オンにしている間、中身をくり返します（ふつうはこれ）", loopTemplate, () => { loopTemplate = true; Changed(); });
                Tile(g, new RectangleF(L + tw + P(12), ty, tw, P(92)), "t_empty", "空のファイル", "何も書いていないファイルから始めます", !loopTemplate, () => { loopTemplate = false; Changed(); });
            }
            else if (source == Source.Existing)
            {
                Button(g, new RectangleF(L, y, P(180), P(40)), "pick", "ファイルを選ぶ…", Look.Primary, PickFile);
                Theme.DrawText(g, existingPath == null ? "まだ選んでいません" : Path.GetFileName(existingPath), Theme.Font(P(15)),
                    existingPath == null ? Theme.Dim : Theme.Text, new RectangleF(L + P(196), y, R_ - L - P(196), P(40)));
                Theme.DrawWrapped(g, "Macrosフォルダの外のファイルを選ぶと、Macrosフォルダにコピーします。", Theme.Font(P(13)), Theme.Dim,
                    new RectangleF(L, y + P(56), R_ - L, P(40)));
            }
            else
            {
                PaintRecord(g, y);
            }
        }

        private void PaintRecord(Graphics g, float y)
        {
            if (Hooks.Recording)
            {
                Button(g, new RectangleF(L, y, P(200), P(42)), "rec", "■ 録画を終わる", Look.Rec, () => Hooks.StopRecording());
                Theme.DrawWrapped(g, $"録画中です（{Hooks.RecordedCount}回）。Minecraftに切り替えて、クリックしたい場所を順番にクリックしてください。\n終わったら {Hooks.StopRecordingKey} キーを押すか、このボタンを押します。",
                    Theme.Font(P(14)), Theme.RecText, new RectangleF(L + P(216), y - P(2), R_ - L - P(216), P(66)));
                return;
            }
            if (clicks.Count == 0)
            {
                Button(g, new RectangleF(L, y, P(200), P(42)), "rec", "● 録画を始める", Look.Rec, StartRecording);
                Theme.DrawWrapped(g, "録画を始めたらMinecraftに切り替えて、ショップなどの画面でクリックしたい場所を順番にクリックします。キー入力は録画しません。\nコマンド（/shop など）はこのあとで入れられます。",
                    Theme.Font(P(14)), Theme.Sub, new RectangleF(L + P(216), y - P(2), R_ - L - P(216), P(80)));
                return;
            }
            Button(g, new RectangleF(L, y, P(200), P(42)), "rec", "● 録画しなおす", Look.Rec, StartRecording);
            Theme.DrawText(g, $"{clicks.Count}回のクリックを録画しました", Theme.Font(P(15), FontStyle.Bold), Theme.On,
                new RectangleF(L + P(216), y, R_ - L - P(216), P(42)));
            y += P(62);
            float tw = (R_ - L - P(12)) / 2;
            Tile(g, new RectangleF(L, y, tw, P(84)), "k_shop", "ショップ型", "コマンドを送る → 順番にクリック → 閉じる → 右クリック", recordKind == RecordKind.Shop, () => { recordKind = RecordKind.Shop; Changed(); });
            Tile(g, new RectangleF(L + tw + P(12), y, tw, P(84)), "k_confirm", "確認画面型", "同じ画面が開いている間、その場所をクリックし続けます", recordKind == RecordKind.Confirm, () => { recordKind = RecordKind.Confirm; Changed(); });
            if (recordKind == RecordKind.Shop)
            {
                var label = Theme.Font(P(14));
                Theme.DrawText(g, "最初に送るコマンド", label, Theme.Dim, new RectangleF(L, CommandFrame.Top, P(200), CommandFrame.Height));
                FieldFrame(g, commandField);
                Theme.DrawText(g, "最後に右クリックする回数", label, Theme.Dim, new RectangleF(L, RightClickFrame.Top, P(200), RightClickFrame.Height));
                FieldFrame(g, rightClickField);
                CheckRow(g, new RectangleF(RightClickFrame.Right + P(40), RightClickFrame.Top, P(200), RightClickFrame.Height), "repeat", "くり返す", repeat, () => repeat = !repeat);
            }
        }

        private void PaintStep2(Graphics g)
        {
            float y = ContentTop;
            Theme.DrawText(g, "オン・オフするキー", Theme.Font(P(17), FontStyle.Bold), Theme.Text, new RectangleF(L, y, R_ - L, P(30)));
            y += P(44);
            var box = new RectangleF(L, y, P(420), P(90));
            bool hover = IsHover("keybox");
            Theme.Shape(g, box, P(8), 1 | 4, capturing ? Theme.CardSel : Theme.Field, capturing ? Theme.Warn : hover ? Theme.LineBright : Theme.CardLineHi, P(1.5f));
            string text = capturing ? "キーを押してください…" : string.IsNullOrEmpty(key) ? "クリックしてキーを押す" : Theme.KeyLabel(key);
            Theme.DrawText(g, text, Theme.Font(P(capturing || string.IsNullOrEmpty(key) ? 17 : 30), FontStyle.Bold), capturing ? Theme.Warn : string.IsNullOrEmpty(key) ? Theme.Dim : Theme.BadgeText, box, StringAlignment.Center);
            AddHit(box, "keybox", () => capturing = !capturing);
            y += P(110);
            Theme.DrawWrapped(g, "Minecraftの中でこのキーを押すと、マクロがオン・オフします。F6〜F10 などMinecraftで使わないキーがおすすめです。\nキーなしでも作れます（アプリのスイッチでオン・オフ）。Delete でキーを消せます。",
                Theme.Font(P(14)), Theme.Sub, new RectangleF(L, y, R_ - L, P(80)));
        }

        private void PaintStep3(Graphics g)
        {
            Theme.DrawText(g, "名前", Theme.Font(P(14)), Theme.Dim, new RectangleF(L, NameFrame.Top, P(80), NameFrame.Height));
            FieldFrame(g, nameField);
            float y = NameFrame.Bottom + P(30);
            CheckRow(g, new RectangleF(L, y, P(400), P(30)), "hud", "画面右上に表示する", showInHud, () => showInHud = !showInHud);
            y += P(40);
            CheckRow(g, new RectangleF(L, y, P(400), P(30)), "auto", "このアプリを起動したら開始", autostart, () => autostart = !autostart);
            y += P(60);
            string how = source == Source.Record ? (recordKind == RecordKind.Shop ? "クリック録画（ショップ型）" : "クリック録画（確認画面型）")
                : source == Source.Existing ? "今あるファイル: " + Path.GetFileName(existingPath) : "新しいファイル: " + fileField.Text.Trim() + ".js";
            Theme.DrawText(g, "作り方：" + how, Theme.Font(P(14)), Theme.Sub, new RectangleF(L, y, R_ - L, P(26)));
            Theme.DrawText(g, "キー：" + (string.IsNullOrEmpty(key) ? "なし" : Theme.KeyLabel(key)), Theme.Font(P(14)), Theme.Sub, new RectangleF(L, y + P(30), R_ - L, P(26)));
        }

        // ---- input ----

        protected override void OnKeyDown(KeyEventArgs e)
        {
            if (step == 2 && capturing)
            {
                e.Handled = e.SuppressKeyPress = true;
                Keys k = e.KeyCode;
                if (k == Keys.ShiftKey) k = Keys.LShiftKey;
                if (k == Keys.ControlKey) k = Keys.LControlKey;
                if (k == Keys.Escape) { capturing = false; Invalidate(); return; }
                key = k == Keys.Delete || k == Keys.Back ? "" : k.ToString();
                capturing = false;
                Invalidate();
                return;
            }
            if (e.KeyCode == Keys.Escape) { DialogResult = DialogResult.Cancel; Close(); return; }
            base.OnKeyDown(e);
        }

        // ---- actions ----

        private void StartRecording()
        {
            clicks.Clear();
            recordingStarted = true;
            Hooks.StartRecording();
            Changed();
        }

        private void PickFile()
        {
            using var d = new OpenFileDialog
            {
                InitialDirectory = Settings.MacroFolder,
                Filter = "マクロ (*.js)|*.js|すべてのファイル (*.*)|*.*",
                Title = "マクロのファイルを選ぶ",
            };
            if (d.ShowDialog(this) == DialogResult.OK) existingPath = d.FileName;
            Changed();
        }

        private static bool ValidFileName(string s)
        {
            return s.Length > 0 && s.IndexOfAny(Path.GetInvalidFileNameChars()) < 0;
        }

        private void Next()
        {
            error = null;
            if (step == 1)
            {
                if (source == Source.Write)
                {
                    string f = fileField.Text.Trim();
                    if (f.EndsWith(".js", StringComparison.OrdinalIgnoreCase)) f = f.Substring(0, f.Length - 3);
                    if (!ValidFileName(f)) { error = "ファイル名を入れてください（\\ / : * ? \" < > | は使えません）"; Invalidate(); return; }
                    if (File.Exists(Path.Combine(Settings.MacroFolder, f + ".js"))) { error = "同じ名前のファイルがもうあります"; Invalidate(); return; }
                    if (nameField.Text.Length == 0) nameField.Text = f;
                }
                else if (source == Source.Existing)
                {
                    if (existingPath == null) { error = "ファイルを選んでください"; Invalidate(); return; }
                    if (nameField.Text.Length == 0) nameField.Text = Path.GetFileNameWithoutExtension(existingPath);
                }
                else
                {
                    if (clicks.Count == 0) { error = "先にクリックを録画してください"; Invalidate(); return; }
                    if (recordKind == RecordKind.Shop && (!int.TryParse(rightClickField.Text.Trim(), out int n) || n < 0 || n > 50))
                    {
                        error = "右クリックの回数は 0〜50 の数字で入れてください";
                        Invalidate();
                        return;
                    }
                    if (nameField.Text.Length == 0) nameField.Text = recordKind == RecordKind.Shop ? "ショップ" : "確認画面クリック";
                }
            }
            else if (step == 3)
            {
                Create();
                return;
            }
            step++;
            capturing = false;
            Changed();
            if (step == 3) { nameField.Focus(); nameField.SelectAll(); }
        }

        private void Create()
        {
            string name = nameField.Text.Trim();
            if (name.Length == 0) { error = "名前を入れてください"; Invalidate(); return; }
            string file;
            try
            {
                Directory.CreateDirectory(Settings.MacroFolder);
                var utf8 = new UTF8Encoding(false);
                if (source == Source.Write)
                {
                    string f = fileField.Text.Trim();
                    if (f.EndsWith(".js", StringComparison.OrdinalIgnoreCase)) f = f.Substring(0, f.Length - 3);
                    file = f + ".js";
                    File.WriteAllText(Path.Combine(Settings.MacroFolder, file), loopTemplate ? Templates.Loop : Templates.Empty, utf8);
                }
                else if (source == Source.Existing)
                {
                    string full = Path.GetFullPath(existingPath);
                    string folder = Path.GetFullPath(Settings.MacroFolder).TrimEnd('\\', '/') + Path.DirectorySeparatorChar;
                    if (full.StartsWith(folder, StringComparison.OrdinalIgnoreCase))
                    {
                        file = full.Substring(folder.Length);
                    }
                    else
                    {
                        string stem = UniqueFileName(Path.GetFileNameWithoutExtension(full));
                        file = stem + ".js";
                        File.Copy(full, Path.Combine(Settings.MacroFolder, file));
                    }
                }
                else
                {
                    file = UniqueFileName(SafeStem(name)) + ".js";
                    string code = recordKind == RecordKind.Shop
                        ? Templates.Shop(clicks, commandField.Text.Trim(), int.Parse(rightClickField.Text.Trim()), repeat)
                        : Templates.Confirm(clicks);
                    File.WriteAllText(Path.Combine(Settings.MacroFolder, file), code, utf8);
                }
            }
            catch (Exception ex)
            {
                error = "ファイルを作れませんでした: " + ex.Message;
                Invalidate();
                return;
            }
            var m = new MacroConfig { Name = name, File = file, ToggleKey = key, ShowInHud = showInHud, StartWithApp = autostart };
            Settings.Current.Macros.Add(m);
            Settings.Save();
            Created_ = m;
            DialogResult = DialogResult.OK;
            Close();
        }

        private static string SafeStem(string name)
        {
            var sb = new StringBuilder();
            foreach (char c in name) sb.Append(Path.GetInvalidFileNameChars().Contains(c) ? '_' : c);
            string s = sb.ToString().Trim();
            return s.Length == 0 ? "macro" : s;
        }
    }
}
