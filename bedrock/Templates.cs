using System.Collections.Generic;
using System.Globalization;
using System.Text;

namespace McMacrosBE
{
    /// <summary>The starting text of new macro files.</summary>
    internal static class Templates
    {
        public const string Empty = "// 新しいマクロ\n// 書き方は Macros フォルダの「_使い方.txt」を見てください\n\n";

        public const string Loop =
@"// 新しいマクロ
// オン・オフはアプリ（キーまたはスイッチ）で切り替えます
// 書き方は Macros フォルダの「_使い方.txt」を見てください

while (true) {
    // ここに、くり返したいことを書きます。例：
    // mouse.click(""left"");    // 左クリック
    // chat.say(""/sell all"");  // コマンドを送る
    wait(1000);                 // 1秒待つ
}
";

        private static string Num(double v) => v.ToString("0.####", CultureInfo.InvariantCulture);

        private static string ClickList(List<RecordedClick> clicks)
        {
            var sb = new StringBuilder();
            sb.AppendLine("// [横の位置, 縦の位置, ボタン, 前のクリックからの待ち(ミリ秒), その場所の色]");
            sb.AppendLine("// 位置は画面の幅・高さに対する割合（0〜1）です");
            sb.AppendLine("const CLICKS = [");
            foreach (var c in clicks)
            {
                sb.AppendLine($"    [{Num(c.X)}, {Num(c.Y)}, \"{c.Button}\", {c.DelayMs}, [{c.R}, {c.G}, {c.B}]],");
            }
            sb.AppendLine("];");
            return sb.ToString();
        }

        private static string Quote(string s) => "\"" + (s ?? "").Replace("\\", "\\\\").Replace("\"", "\\\"") + "\"";

        /// <summary>Shop style: send a command, click the recorded spots in order, close, then right-click.</summary>
        public static string Shop(List<RecordedClick> clicks, string command, int rightClicks, bool repeat)
        {
            return
$@"// クリック録画で作ったマクロ（ショップ型）
// 1) コマンドを送る → 2) 録画した場所を順番にクリック → 3) 画面を閉じる → 4) 右クリック
// 上の数字を変えると動きを調整できます

const COMMAND = {Quote(command)};        // 最初に送るコマンド（"""" なら送らない）
const RIGHT_CLICKS = {rightClicks};          // 最後に右クリックする回数
const RIGHT_CLICK_WAIT = 2000;  // 右クリックの間隔（ミリ秒）
const REPEAT = {(repeat ? "true" : "false")};          // くり返すなら true
const CHECK_COLOR = true;       // 録画した時と同じ色が出るまで待ってからクリックする（ラグ対策）

{ClickList(clicks)}
// 録画した時と同じものがその場所に出るまで待ってクリック。出なければ false
function clickStep(c) {{
    wait(c[3]);
    if (CHECK_COLOR) {{
        mouse.moveTo(c[0], c[1]);
        let ok = false;
        for (let t = 0; t < 50 && !ok; t++) {{   // 最大5秒待つ
            ok = screen.matches(c[0], c[1], c[4]);
            if (!ok) wait(100);
        }}
        if (!ok) return false;
    }}
    mouse.clickAt(c[0], c[1], c[2]);
    return true;
}}

do {{
    if (COMMAND) {{
        chat.say(COMMAND);
        if (!screen.waitOpen(5000)) {{
            log(""画面が開かなかったのでやり直します"");
            wait(1000);
            continue;
        }}
        wait(400);
    }}
    let done = true;
    for (let i = 0; i < CLICKS.length; i++) {{
        if (!clickStep(CLICKS[i])) {{
            log((i + 1) + ""回目のクリックの場所に、録画した時のものが出てこないのでやり直します"");
            done = false;
            break;
        }}
    }}
    wait(400);
    screen.close();
    if (!done) {{ wait(1000); continue; }}
    wait(800);
    for (let i = 0; i < RIGHT_CLICKS; i++) {{
        if (i > 0) wait(RIGHT_CLICK_WAIT);
        mouse.click(""right"");
    }}
    if (RIGHT_CLICKS > 0) {{
        wait(300);
        screen.close();
    }}
    wait(500);
}} while (REPEAT);
";
        }

        /// <summary>Confirm style: while a screen is open and the recorded thing is there, keep clicking it.</summary>
        public static string Confirm(List<RecordedClick> clicks)
        {
            return
$@"// クリック録画で作ったマクロ（確認画面型）
// Minecraftで画面が開いていて、録画した時と同じものがその場所にある時だけクリックします
// （ポーズ画面やチャットでは押しません）

const INTERVAL = 150;   // クリックの間隔（ミリ秒）

{ClickList(clicks)}
while (true) {{
    if (screen.isOpen()) {{
        for (const c of CLICKS) {{
            mouse.moveTo(c[0], c[1]);
            wait(60);
            if (screen.matches(c[0], c[1], c[4])) mouse.clickAt(c[0], c[1], c[2]);
        }}
        wait(INTERVAL);
    }} else {{
        wait(100);
    }}
}}
";
        }
    }
}
