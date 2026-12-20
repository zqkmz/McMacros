using System;
using System.Drawing;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>Small question windows in the McMacros look.</summary>
    internal static class Dialogs
    {
        public static bool Confirm(IWin32Window owner, string title, string message, string okLabel)
        {
            using var d = new SmallDialog(title, message, okLabel, null);
            return d.ShowDialog(owner) == DialogResult.OK;
        }

        public static void Info(IWin32Window owner, string title, string message)
        {
            using var d = new SmallDialog(title, message, "OK", null, showCancel: false);
            d.ShowDialog(owner);
        }

        public static string AskText(IWin32Window owner, string title, string message, string initial)
        {
            using var d = new SmallDialog(title, message, "決定", initial ?? "");
            return d.ShowDialog(owner) == DialogResult.OK ? d.Value : null;
        }

        private sealed class SmallDialog : PaintedForm
        {
            private readonly string title, message, okLabel;
            private readonly TextBox field;
            private readonly bool showCancel;

            public string Value => field?.Text;

            public SmallDialog(string title, string message, string okLabel, string fieldText, bool showCancel = true)
            {
                this.title = title;
                this.message = message;
                this.okLabel = okLabel;
                this.showCancel = showCancel;
                Text = title;
                FormBorderStyle = FormBorderStyle.FixedDialog;
                MaximizeBox = MinimizeBox = false;
                ShowInTaskbar = false;
                StartPosition = FormStartPosition.CenterParent;
                KeyPreview = true;
                if (fieldText != null)
                {
                    field = MakeField(fieldText);
                    field.KeyDown += (_, e) => { if (e.KeyCode == Keys.Enter) { e.SuppressKeyPress = true; Ok(); } };
                }
            }

            protected override void OnLoad(EventArgs e)
            {
                base.OnLoad(e);
                int lines = message.Split('\n').Length;
                ClientSize = new Size((int)P(460), (int)P(150 + lines * 22 + (field != null ? 56 : 0)));
                LayoutFields();
                if (field != null)
                {
                    field.Focus();
                    field.SelectAll();
                }
            }

            protected override void OnKeyDown(KeyEventArgs e)
            {
                if (e.KeyCode == Keys.Escape) { DialogResult = DialogResult.Cancel; Close(); return; }
                if (e.KeyCode == Keys.Enter && field == null) { Ok(); return; }
                base.OnKeyDown(e);
            }

            private RectangleF FieldFrame_ => new RectangleF(P(24), P(56 + message.Split('\n').Length * 22 + 10), ClientSize.Width - P(48), P(38));

            protected override void LayoutFields()
            {
                if (field != null) PlaceField(field, FieldFrame_);
            }

            private void Ok()
            {
                DialogResult = DialogResult.OK;
                Close();
            }

            protected override void PaintContent(Graphics g)
            {
                Theme.DrawText(g, title, Theme.Font(P(18), FontStyle.Bold), Theme.Accent, new RectangleF(P(24), P(14), ClientSize.Width - P(48), P(30)));
                Theme.DrawWrapped(g, message, Theme.Font(P(15)), Theme.Text, new RectangleF(P(24), P(52), ClientSize.Width - P(48), P(message.Split('\n').Length * 22 + 8)));
                if (field != null) FieldFrame(g, field);
                float bw = P(130), bh = P(38), y = ClientSize.Height - bh - P(18);
                float x = ClientSize.Width - P(24) - bw;
                Button(g, new RectangleF(x, y, bw, bh), "ok", okLabel, okLabel.Contains("削除") ? Look.Danger : Look.Primary, Ok);
                if (showCancel)
                {
                    Button(g, new RectangleF(x - bw - P(10), y, bw, bh), "cancel", "キャンセル", Look.Normal, () => { DialogResult = DialogResult.Cancel; Close(); });
                }
            }
        }
    }
}
