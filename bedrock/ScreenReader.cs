using System;
using System.Drawing;
using System.Drawing.Imaging;
using System.IO;
using System.Text;
using System.Text.RegularExpressions;

namespace McMacrosBE
{
    /// <summary>Reads things off the game picture: single pixel colours and text (with Windows' built-in text recognition).</summary>
    internal static class ScreenReader
    {
        private static object ocrEngine; // Windows.Media.Ocr.OcrEngine, created on first use
        private static bool ocrTried;
        private static readonly object OcrLock = new object();

        public static Bitmap Capture(Rectangle screenRect)
        {
            if (screenRect.Width <= 0 || screenRect.Height <= 0) return null;
            var bmp = new Bitmap(screenRect.Width, screenRect.Height, PixelFormat.Format32bppArgb);
            using (var g = Graphics.FromImage(bmp))
            {
                g.CopyFromScreen(screenRect.Left, screenRect.Top, 0, 0, screenRect.Size, CopyPixelOperation.SourceCopy);
            }
            return bmp;
        }

        /// <summary>A part of the game picture given as fractions (0 to 1) of its width and height.</summary>
        public static Rectangle Part(double fx, double fy, double fw, double fh)
        {
            Rectangle a = GameWindow.ClientArea();
            if (a.IsEmpty) return Rectangle.Empty;
            int x = a.Left + (int)Math.Round(Math.Clamp(fx, 0, 1) * a.Width);
            int y = a.Top + (int)Math.Round(Math.Clamp(fy, 0, 1) * a.Height);
            int w = Math.Max(1, (int)Math.Round(Math.Clamp(fw, 0, 1) * a.Width));
            int h = Math.Max(1, (int)Math.Round(Math.Clamp(fh, 0, 1) * a.Height));
            return Rectangle.Intersect(new Rectangle(x, y, w, h), a);
        }

        public static Color Pixel(double fx, double fy)
        {
            Rectangle r = Part(fx, fy, 0, 0);
            if (r.IsEmpty) return Color.Empty;
            using var bmp = Capture(new Rectangle(r.Left, r.Top, 1, 1));
            return bmp.GetPixel(0, 0);
        }

        /// <summary>The average colour of a small square (5 by 5 pixels) around a point on the screen.</summary>
        public static Color AverageAt(int screenX, int screenY)
        {
            using var bmp = Capture(new Rectangle(screenX - 2, screenY - 2, 5, 5));
            if (bmp == null) return Color.Empty;
            int r = 0, g = 0, b = 0;
            for (int y = 0; y < 5; y++)
            {
                for (int x = 0; x < 5; x++)
                {
                    var c = bmp.GetPixel(x, y);
                    r += c.R; g += c.G; b += c.B;
                }
            }
            return Color.FromArgb(r / 25, g / 25, b / 25);
        }

        /// <summary>The same, for a spot given as fractions of the game picture.</summary>
        public static Color AverageAt(double fx, double fy)
        {
            Rectangle a = GameWindow.ClientArea();
            if (a.IsEmpty) return Color.Empty;
            int sx = a.Left + (int)Math.Round(Math.Clamp(fx, 0, 1) * (a.Width - 1));
            int sy = a.Top + (int)Math.Round(Math.Clamp(fy, 0, 1) * (a.Height - 1));
            return AverageAt(sx, sy);
        }

        /// <summary>
        /// Makes Minecraft's light text black on white and blows it up, which is what the recogniser reads
        /// best. Pixels are kept sharp because the game's font is made of square pixels.
        /// </summary>
        private static Bitmap PrepareLightText(Bitmap src)
        {
            const int scale = 3;
            var dst = new Bitmap(src.Width * scale + 20, src.Height * scale + 20, PixelFormat.Format32bppArgb);
            var sd = src.LockBits(new Rectangle(0, 0, src.Width, src.Height), ImageLockMode.ReadOnly, PixelFormat.Format32bppArgb);
            var dd = dst.LockBits(new Rectangle(0, 0, dst.Width, dst.Height), ImageLockMode.WriteOnly, PixelFormat.Format32bppArgb);
            try
            {
                int sStride = sd.Stride, dStride = dd.Stride;
                byte[] s = new byte[sStride * src.Height];
                byte[] d = new byte[dStride * dst.Height];
                System.Runtime.InteropServices.Marshal.Copy(sd.Scan0, s, 0, s.Length);
                for (int i = 0; i < d.Length; i++) d[i] = 255; // white page
                for (int y = 0; y < src.Height; y++)
                {
                    for (int x = 0; x < src.Width; x++)
                    {
                        int o = y * sStride + x * 4;
                        int b = s[o], g = s[o + 1], r = s[o + 2];
                        int max = Math.Max(r, Math.Max(g, b)), min = Math.Min(r, Math.Min(g, b));
                        bool ink = max >= 200 && max - min <= 60; // bright and greyish: the game's white text
                        if (!ink) continue;
                        for (int yy = 0; yy < scale; yy++)
                        {
                            int row = (10 + y * scale + yy) * dStride;
                            for (int xx = 0; xx < scale; xx++)
                            {
                                int p = row + (10 + x * scale + xx) * 4;
                                d[p] = 0; d[p + 1] = 0; d[p + 2] = 0; d[p + 3] = 255;
                            }
                        }
                    }
                }
                System.Runtime.InteropServices.Marshal.Copy(d, 0, dd.Scan0, d.Length);
            }
            finally
            {
                src.UnlockBits(sd);
                dst.UnlockBits(dd);
            }
            return dst;
        }

        private static Windows.Media.Ocr.OcrEngine Engine()
        {
            lock (OcrLock)
            {
                if (!ocrTried)
                {
                    ocrTried = true;
                    try
                    {
                        object e = null;
                        try { e = Windows.Media.Ocr.OcrEngine.TryCreateFromLanguage(new Windows.Globalization.Language("en-US")); } catch { }
                        if (e == null) e = Windows.Media.Ocr.OcrEngine.TryCreateFromUserProfileLanguages();
                        ocrEngine = e;
                    }
                    catch
                    {
                        ocrEngine = null;
                    }
                }
                return ocrEngine as Windows.Media.Ocr.OcrEngine;
            }
        }

        public static bool OcrAvailable => Engine() != null;

        /// <summary>Reads light-coloured text in a part of the game picture. Returns "" if nothing could be read.</summary>
        public static string ReadText(Rectangle screenRect, bool lightText = true)
        {
            var engine = Engine();
            if (engine == null || screenRect.IsEmpty) return "";
            using var shot = Capture(screenRect);
            if (shot == null) return "";
            using var prepared = lightText ? PrepareLightText(shot) : (Bitmap)shot.Clone();
            using var ms = new MemoryStream();
            prepared.Save(ms, ImageFormat.Png);
            ms.Position = 0;
            var ras = ms.AsRandomAccessStream();
            var decoder = Windows.Graphics.Imaging.BitmapDecoder.CreateAsync(ras).AsTask().GetAwaiter().GetResult();
            using var sb = decoder.GetSoftwareBitmapAsync(Windows.Graphics.Imaging.BitmapPixelFormat.Bgra8, Windows.Graphics.Imaging.BitmapAlphaMode.Premultiplied).AsTask().GetAwaiter().GetResult();
            var result = engine.RecognizeAsync(sb).AsTask().GetAwaiter().GetResult();
            var text = new StringBuilder();
            foreach (var line in result.Lines)
            {
                if (text.Length > 0) text.Append('\n');
                text.Append(line.Text);
            }
            return text.ToString();
        }

        private static readonly Regex Coords = new Regex(@"(-?\d+)\s*[,.，、]\s*(-?\d+)\s*[,.，、]\s*(-?\d+)");

        /// <summary>Turns the text the recogniser saw into three whole numbers, or null.</summary>
        public static int[] ParseCoords(string text)
        {
            if (string.IsNullOrEmpty(text)) return null;
            // the recogniser sometimes reads the minus sign as a long dash, and puts spaces inside numbers
            string t = text.Replace('—', '-').Replace('–', '-').Replace('ー', '-').Replace('−', '-').Replace('一', '-');
            t = Regex.Replace(t, @"(?<=\d) (?=\d)", "");
            t = Regex.Replace(t, @"- (?=\d)", "-");
            t = t.Replace('O', '0').Replace('o', '0');
            var m = Coords.Match(t);
            if (!m.Success) return null;
            try
            {
                return new[] { int.Parse(m.Groups[1].Value), int.Parse(m.Groups[2].Value), int.Parse(m.Groups[3].Value) };
            }
            catch
            {
                return null;
            }
        }

        /// <summary>
        /// Reads the player's position from the on-screen coordinates (Minecraft settings → 座標を表示).
        /// They are drawn in the top-left corner.
        /// </summary>
        public static int[] ReadPosition(out string seen)
        {
            seen = "";
            Rectangle area = Part(0, 0, 0.45, 0.22);
            if (area.IsEmpty) return null;
            seen = ReadText(area);
            return ParseCoords(seen);
        }
    }
}
