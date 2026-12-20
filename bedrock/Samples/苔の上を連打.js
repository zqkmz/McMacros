// 苔の上に生えた草・苔のじゅうたん・ツツジなどを壊し続けます
// 「長押し」ではなく短い「連打」なので、苔ブロックそのものは壊れません
// 植物が生えてくる場所（苔の上）を見てからオンにしてください
//
// ※ 統合版ではブロックの種類を調べられないので、照準の先だけを連打します
// ※ クワ（ホー）を持つと苔ブロックも一瞬で壊れてしまうので、素手か別のアイテムで使ってください

const INTERVAL = 60;           // クリックの間隔（ミリ秒）
const GUI_CLOSE_AFTER = 5000;  // 画面が開いたら止まり、この時間たっても開いていたら閉じる（ミリ秒）

let openSince = 0;
while (true) {
    if (screen.isOpen()) {
        if (openSince === 0) openSince = Date.now();
        if (Date.now() - openSince > GUI_CLOSE_AFTER) {
            screen.close();
            openSince = 0;
        }
        wait(100);
        continue;
    }
    openSince = 0;
    mouse.click("left", 30);   // 30ミリ秒だけ押す
    wait(INTERVAL);
}
