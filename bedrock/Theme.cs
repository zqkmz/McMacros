using System;
using System.Collections.Generic;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Text;
using System.Linq;
using System.Windows.Forms;

namespace McMacrosBE
{
    /// <summary>The dark navy and cyan look of McMacros, and drawing helpers for it.</summary>
    internal static class Theme
    {
        public static readonly Color Background = Color.FromArgb(6, 14, 24);
        public static readonly Color Grid = Color.FromArgb(20, 63, 180, 255);
        public static readonly Color Header = Color.FromArgb(8, 22, 38);
        public static readonly Color HeaderLine = Color.FromArgb(31, 79, 120);
        public static readonly Color Card = Color.FromArgb(11, 28, 45);
        public static readonly Color CardSel = Color.FromArgb(16, 48, 75);
        public static readonly Color CardLine = Color.FromArgb(31, 79, 120);
        public static readonly Color CardLineHi = Color.FromArgb(44, 127, 192);
        public static readonly Color LineBright = Color.FromArgb(76, 187, 255);
        public static readonly Color Panel = Color.FromArgb(12, 31, 49);
        public static readonly Color PanelLine = Color.FromArgb(44, 127, 192);
        public static readonly Color Text = Color.FromArgb(230, 245, 255);
        public static readonly Color Dim = Color.FromArgb(143, 177, 201);
        public static readonly Color Sub = Color.FromArgb(169, 201, 223);
        public static readonly Color Accent = Color.FromArgb(127, 203, 255);
        public static readonly Color On = Color.FromArgb(43, 212, 174);
        public static readonly Color OnDim = Color.FromArgb(15, 59, 55);
        public static readonly Color Time = Color.FromArgb(127, 232, 207);
        public static readonly Color Off = Color.FromArgb(58, 82, 102);
        public static readonly Color OffKnob = Color.FromArgb(74, 103, 128);
        public static readonly Color OffLine = Color.FromArgb(44, 74, 99);
        public static readonly Color OffFill = Color.FromArgb(10, 24, 38);
        public static readonly Color Badge = Color.FromArgb(10, 34, 54);
        public static readonly Color BadgeLine = Color.FromArgb(44, 110, 163);
        public static readonly Color BadgeText = Color.FromArgb(191, 228, 255);
        public static readonly Color Primary = Color.FromArgb(20, 81, 132);
        public static readonly Color PrimaryHi = Color.FromArgb(26, 102, 166);
        public static readonly Color PrimaryText = Color.FromArgb(233, 247, 255);
        public static readonly Color Rec = Color.FromArgb(74, 29, 27);
        public static readonly Color RecHi = Color.FromArgb(94, 37, 34);
        public static readonly Color RecLine = Color.FromArgb(224, 83, 63);
        public static readonly Color RecText = Color.FromArgb(255, 228, 222);
        public static readonly Color Danger = Color.FromArgb(194, 64, 94);
        public static readonly Color DangerFill = Color.FromArgb(58, 20, 32);
        public static readonly Color DangerHi = Color.FromArgb(80, 28, 44);
        public static readonly Color Good = Color.FromArgb(18, 62, 52);
        public static readonly Color GoodHi = Color.FromArgb(24, 82, 68);
        public static readonly Color Warn = Color.FromArgb(240, 190, 90);
        public static readonly Color Field = Color.FromArgb(7, 19, 31);

        private static string family;

        /// <summary>A Japanese-capable font that is installed: Yu Gothic UI on Windows, something similar elsewhere.</summary>
        public static string Family
        {
            get
            {
                if (family != null) return family;
                var installed = new HashSet<string>(FontFamily.Families.Select(f => f.Name), StringComparer.OrdinalIgnoreCase);
                foreach (var f in new[] { "Yu Gothic UI", "Meiryo UI", "Meiryo", "Noto Sans CJK JP", "MS UI Gothic", "Segoe UI" })
                {
                    if (installed.Contains(f)) return family = f;
                }
                return family = SystemFonts.MessageBoxFont.FontFamily.Name;
            }
        }

        private static readonly Dictionary<(float, FontStyle), Font> Fonts = new Dictionary<(float, FontStyle), Font>();

        /// <summary>A font of the given pixel size (already scaled).</summary>
        public static Font Font(float px, FontStyle style = FontStyle.Regular)
        {
            px = (float)Math.Round(px, 1);
            if (!Fonts.TryGetValue((px, style), out var f))
            {
                f = new Font(Family, px, style, GraphicsUnit.Pixel);
                Fonts[(px, style)] = f;
            }
            return f;
        }

        public static void Prepare(Graphics g)
        {
            g.SmoothingMode = SmoothingMode.AntiAlias;
            g.TextRenderingHint = TextRenderingHint.ClearTypeGridFit;
            g.PixelOffsetMode = PixelOffsetMode.Half;
        }

        /// <summary>
        /// A rectangle with cut corners. Corners: 1 = top-left, 2 = top-right, 4 = bottom-right, 8 = bottom-left.
        /// </summary>
        public static GraphicsPath Cut(RectangleF r, float cut, int corners)
        {
            float tl = (corners & 1) != 0 ? cut : 0, tr = (corners & 2) != 0 ? cut : 0;
            float br = (corners & 4) != 0 ? cut : 0, bl = (corners & 8) != 0 ? cut : 0;
            var p = new GraphicsPath();
            p.AddPolygon(new[]
            {
                new PointF(r.Left + tl, r.Top), new PointF(r.Right - tr, r.Top), new PointF(r.Right, r.Top + tr),
                new PointF(r.Right, r.Bottom - br), new PointF(r.Right - br, r.Bottom), new PointF(r.Left + bl, r.Bottom),
                new PointF(r.Left, r.Bottom - bl), new PointF(r.Left, r.Top + tl),
            });
            return p;
        }

        public static void Shape(Graphics g, RectangleF r, float cut, int corners, Color fill, Color line, float width = 1f)
        {
            using var path = Cut(r, cut, corners);
            using (var b = new SolidBrush(fill)) g.FillPath(b, path);
            if (line.A > 0)
            {
                using var pen = new Pen(line, width);
                g.DrawPath(pen, path);
            }
        }

        public static void DrawText(Graphics g, string text, Font font, Color color, RectangleF r,
            StringAlignment h = StringAlignment.Near, StringAlignment v = StringAlignment.Center, bool ellipsis = true)
        {
            using var sf = new StringFormat(StringFormatFlags.NoWrap)
            {
                Alignment = h,
                LineAlignment = v,
                Trimming = ellipsis ? StringTrimming.EllipsisCharacter : StringTrimming.None,
            };
            using var b = new SolidBrush(color);
            g.DrawString(text ?? "", font, b, r, sf);
        }

        public static void DrawWrapped(Graphics g, string text, Font font, Color color, RectangleF r)
        {
            using var sf = new StringFormat { Alignment = StringAlignment.Near, LineAlignment = StringAlignment.Near, Trimming = StringTrimming.EllipsisWord };
            using var b = new SolidBrush(color);
            g.DrawString(text ?? "", font, b, r, sf);
        }

        public static float TextWidth(Graphics g, string text, Font font)
        {
            return TextRenderer.MeasureText(g, text ?? "", font, Size.Empty, TextFormatFlags.NoPadding).Width;
        }

        public static void Background_(Graphics g, Rectangle r, float s)
        {
            g.Clear(Background);
            float step = 32 * s;
            using var pen = new Pen(Grid, 1);
            for (float x = r.Left; x < r.Right; x += step) g.DrawLine(pen, x, r.Top, x, r.Bottom);
            for (float y = r.Top; y < r.Bottom; y += step) g.DrawLine(pen, r.Left, y, r.Right, y);
        }

        public static string FormatTime(TimeSpan t)
        {
            if (t.TotalHours >= 1) return $"{(int)t.TotalHours}:{t.Minutes:00}:{t.Seconds:00}";
            return $"{t.Minutes}:{t.Seconds:00}";
        }

        /// <summary>How a key name is shown on a badge.</summary>
        public static string KeyLabel(string key)
        {
            if (string.IsNullOrEmpty(key)) return "—";
            if (Enum.TryParse<Keys>(key, true, out var k))
            {
                if (k >= Keys.D0 && k <= Keys.D9) return ((int)(k - Keys.D0)).ToString();
                if (k >= Keys.NumPad0 && k <= Keys.NumPad9) return "テンキー" + (int)(k - Keys.NumPad0);
                switch (k)
                {
                    case Keys.Space: return "Space";
                    case Keys.LShiftKey: case Keys.ShiftKey: return "Shift";
                    case Keys.LControlKey: case Keys.ControlKey: return "Ctrl";
                    case Keys.Oemtilde: return "@";
                    case Keys.Oem5: return "\\";
                    case Keys.OemMinus: return "-";
                    case Keys.Oemplus: return ";";
                }
            }
            return key;
        }
    }
}
