using System;
using System.Collections.Generic;
using System.Drawing;
using System.Windows.Forms;

namespace McMacrosBE
{
    internal enum Look { Normal, Primary, Rec, Good, Danger, Quiet }

    /// <summary>
    /// A window that draws everything itself in the McMacros look. Clickable parts are registered while
    /// painting; text boxes are the only real controls.
    /// </summary>
    internal abstract class PaintedForm : Form
    {
        private sealed class Hit
        {
            public RectangleF R;
            public string Id;
            public Action Click;
        }

        private readonly List<Hit> hits = new List<Hit>();
        private string hoverId;

        protected PaintedForm()
        {
            SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.OptimizedDoubleBuffer | ControlStyles.ResizeRedraw | ControlStyles.UserPaint, true);
            DoubleBuffered = true;
            BackColor = Theme.Background;
            ForeColor = Theme.Text;
            Font = Theme.Font(14);
            AutoScaleMode = AutoScaleMode.None;
            try { Icon = Program.AppIcon; } catch { }
        }

        protected float S => DeviceDpi / 96f;
        protected float P(float v) => v * S;

        protected override void OnHandleCreated(EventArgs e)
        {
            base.OnHandleCreated(e);
            try
            {
                int on = 1;
                Native.DwmSetWindowAttribute(Handle, 20, ref on, sizeof(int)); // dark title bar
            }
            catch
            {
            }
        }

        protected override void OnDpiChanged(DpiChangedEventArgs e)
        {
            base.OnDpiChanged(e);
            LayoutFields();
            Invalidate();
        }

        protected override void OnResize(EventArgs e)
        {
            base.OnResize(e);
            LayoutFields();
        }

        protected override void OnPaint(PaintEventArgs e)
        {
            hits.Clear();
            var g = e.Graphics;
            Theme.Prepare(g);
            Theme.Background_(g, ClientRectangle, S);
            PaintContent(g);
        }

        /// <summary>Draws the window. Register clickable parts with <see cref="AddHit"/>.</summary>
        protected abstract void PaintContent(Graphics g);

        /// <summary>Places the text boxes (called on resize and whenever the layout changes).</summary>
        protected virtual void LayoutFields()
        {
        }

        protected void AddHit(RectangleF r, string id, Action click)
        {
            hits.Add(new Hit { R = r, Id = id, Click = click });
        }

        protected bool IsHover(string id) => id != null && hoverId == id;

        private Hit HitAt(Point p)
        {
            for (int i = hits.Count - 1; i >= 0; i--)
            {
                if (hits[i].R.Contains(p)) return hits[i];
            }
            return null;
        }

        protected override void OnMouseMove(MouseEventArgs e)
        {
            base.OnMouseMove(e);
            var h = HitAt(e.Location);
            string id = h?.Id;
            Cursor = h != null && h.Click != null ? Cursors.Hand : Cursors.Default;
            if (id != hoverId)
            {
                hoverId = id;
                Invalidate();
            }
        }

        protected override void OnMouseLeave(EventArgs e)
        {
            base.OnMouseLeave(e);
            if (hoverId != null)
            {
                hoverId = null;
                Invalidate();
            }
        }

        protected override void OnMouseDown(MouseEventArgs e)
        {
            base.OnMouseDown(e);
            if (e.Button != MouseButtons.Left) return;
            var h = HitAt(e.Location);
            if (h?.Click != null)
            {
                h.Click();
                Invalidate();
            }
        }

        // ---- drawing helpers ----

        protected void Button(Graphics g, RectangleF r, string id, string label, Look look, Action click, bool enabled = true)
        {
            bool hover = enabled && IsHover(id);
            Color fill, line, text;
            switch (look)
            {
                case Look.Primary: fill = hover ? Theme.PrimaryHi : Theme.Primary; line = Theme.LineBright; text = Theme.PrimaryText; break;
                case Look.Rec: fill = hover ? Theme.RecHi : Theme.Rec; line = Theme.RecLine; text = Theme.RecText; break;
                case Look.Good: fill = hover ? Theme.GoodHi : Theme.Good; line = Theme.On; text = Theme.Text; break;
                case Look.Danger: fill = hover ? Theme.DangerHi : Theme.DangerFill; line = Theme.Danger; text = Theme.Text; break;
                case Look.Quiet: fill = hover ? Theme.CardSel : Color.FromArgb(0, 0, 0, 0); line = hover ? Theme.CardLineHi : Theme.CardLine; text = Theme.Sub; break;
                default: fill = hover ? Theme.CardSel : Theme.Card; line = hover ? Theme.LineBright : Theme.CardLineHi; text = Theme.Text; break;
            }
            if (!enabled)
            {
                fill = Theme.Card;
                line = Theme.OffLine;
                text = Theme.Off;
            }
            Theme.Shape(g, r, P(5), 1 | 4, fill, line);
            Theme.DrawText(g, label, Theme.Font(P(14), FontStyle.Bold), text, r, StringAlignment.Center);
            AddHit(r, id, enabled ? click : null);
        }

        protected void CheckRow(Graphics g, RectangleF r, string id, string label, bool on, Action toggle)
        {
            bool hover = IsHover(id);
            float box = P(18);
            var b = new RectangleF(r.Left, r.Top + (r.Height - box) / 2, box, box);
            Theme.Shape(g, b, P(3), 1 | 4, on ? Theme.Primary : Theme.Field, hover ? Theme.LineBright : Theme.CardLineHi);
            if (on)
            {
                using var pen = new Pen(Theme.Accent, P(2.2f));
                g.DrawLines(pen, new[]
                {
                    new PointF(b.Left + box * 0.22f, b.Top + box * 0.52f),
                    new PointF(b.Left + box * 0.43f, b.Top + box * 0.72f),
                    new PointF(b.Left + box * 0.8f, b.Top + box * 0.28f),
                });
            }
            Theme.DrawText(g, label, Theme.Font(P(14)), hover ? Theme.Text : Theme.Sub, new RectangleF(b.Right + P(10), r.Top, r.Width - box - P(10), r.Height));
            AddHit(r, id, toggle);
        }

        protected void Tile(Graphics g, RectangleF r, string id, string title, string desc, bool selected, Action click)
        {
            bool hover = IsHover(id);
            Theme.Shape(g, r, P(8), 1 | 4, selected ? Theme.CardSel : Theme.Card, selected ? Theme.LineBright : hover ? Theme.CardLineHi : Theme.CardLine, selected ? P(1.6f) : 1);
            float pad = P(14);
            Theme.DrawText(g, title, Theme.Font(P(16), FontStyle.Bold), selected ? Theme.Accent : Theme.Text,
                new RectangleF(r.Left + pad, r.Top + P(10), r.Width - pad * 2, P(26)));
            if (!string.IsNullOrEmpty(desc))
            {
                Theme.DrawWrapped(g, desc, Theme.Font(P(13)), Theme.Dim,
                    new RectangleF(r.Left + pad, r.Top + P(40), r.Width - pad * 2, r.Height - P(46)));
            }
            AddHit(r, id, click);
        }

        /// <summary>Draws the frame around a real text box.</summary>
        protected void FieldFrame(Graphics g, Control field)
        {
            if (!field.Visible) return;
            var r = RectangleF.FromLTRB(field.Left - P(8), field.Top - P(7), field.Right + P(8), field.Bottom + P(6));
            Theme.Shape(g, r, P(4), 1 | 4, Theme.Field, field.Focused ? Theme.LineBright : Theme.CardLineHi);
        }

        protected TextBox MakeField(string text = "")
        {
            var t = new TextBox
            {
                BorderStyle = BorderStyle.None,
                BackColor = Theme.Field,
                ForeColor = Theme.Text,
                Font = Theme.Font(P(15)),
                Text = text,
            };
            t.GotFocus += (_, __) => Invalidate();
            t.LostFocus += (_, __) => Invalidate();
            Controls.Add(t);
            return t;
        }

        /// <summary>Places a text box so its frame fills the given area.</summary>
        protected void PlaceField(TextBox t, RectangleF frame)
        {
            t.Font = Theme.Font(P(15));
            int h = t.PreferredHeight;
            t.SetBounds((int)(frame.Left + P(8)), (int)(frame.Top + (frame.Height - h) / 2 + P(1)), (int)(frame.Width - P(16)), h);
        }
    }
}
