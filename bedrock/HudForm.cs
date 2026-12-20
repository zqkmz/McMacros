using System;
using System.Collections.Generic;
using System.Drawing;
using System.Linq;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>
    /// A small see-through list of running macros in the top-right corner of Minecraft. Clicks pass through it,
    /// and it only shows while Minecraft is in front.
    /// </summary>
    internal sealed class HudForm : Form
    {
        private List<(string name, string time, bool waiting)> rows = new List<(string, string, bool)>();

        public HudForm()
        {
            FormBorderStyle = FormBorderStyle.None;
            ShowInTaskbar = false;
            TopMost = true;
            StartPosition = FormStartPosition.Manual;
            BackColor = Theme.Background;
            Opacity = 0.88;
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.OptimizedDoubleBuffer | ControlStyles.UserPaint, true);
            Size = new Size(1, 1);
        }

        protected override bool ShowWithoutActivation => true;

        protected override CreateParams CreateParams
        {
            get
            {
                var cp = base.CreateParams;
                cp.ExStyle |= Native.WS_EX_LAYERED | Native.WS_EX_TRANSPARENT | Native.WS_EX_TOOLWINDOW | Native.WS_EX_NOACTIVATE | Native.WS_EX_TOPMOST;
                return cp;
            }
        }

        private float S => DeviceDpi / 96f;

        /// <summary>Updates the list and position (called twice a second).</summary>
        public void Refresh_()
        {
            rows = Settings.Current.Macros
                .Where(m => m.ShowInHud && MacroManager.IsRunning(m))
                .Select(m =>
                {
                    var r = MacroManager.RunnerFor(m);
                    return (m.Name, Theme.FormatTime(r.RunningTime), r.WaitingForGame);
                })
                .ToList();
            var area = GameWindow.ClientArea();
            bool show = Settings.Current.HudEnabled && rows.Count > 0 && !area.IsEmpty && !Native.IsIconic(GameWindow.ActiveContent());
            if (!show)
            {
                if (Visible) Hide();
                return;
            }
            float s = S;
            int w = (int)(230 * s), lineH = (int)(22 * s);
            int h = (int)(12 * s) + rows.Count * lineH + (int)(6 * s);
            var bounds = new Rectangle(area.Right - w - (int)(10 * s), area.Top + (int)(10 * s), w, h);
            if (Bounds != bounds) Bounds = bounds;
            if (!Visible) Show();
            Invalidate();
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            var g = e.Graphics;
            Theme.Prepare(g);
            float s = S;
            g.Clear(Theme.Background);
            using (var pen = new Pen(Theme.PanelLine)) g.DrawRectangle(pen, 0, 0, Width - 1, Height - 1);
            float y = 8 * s;
            foreach (var (name, time, waiting) in rows)
            {
                using (var b = new SolidBrush(waiting ? Theme.Warn : Theme.On)) g.FillRectangle(b, 10 * s, y + 7 * s, 8 * s, 8 * s);
                Theme.DrawText(g, name, Theme.Font(14 * s, FontStyle.Bold), Theme.Text, new RectangleF(26 * s, y, Width - 100 * s, 22 * s));
                Theme.DrawText(g, time, Theme.Font(13 * s), waiting ? Theme.Warn : Theme.Time, new RectangleF(Width - 76 * s, y, 66 * s, 22 * s), StringAlignment.Far);
                y += 22 * s;
            }
        }
    }
}
