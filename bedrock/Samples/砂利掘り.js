// 砂利掘り：東西南北の4方向を順番に向いて、それぞれ決まった時間掘ります
// 4方向の真ん中に立ち、最初の方向（例：北）の砂利を真っすぐ見てからオンにしてください
// 先に「設定」→「視点の回り方」でテストして、90度きっちり回るようにしておきます

const DIG_TIME = 2500;         // 1方向を掘る時間（ミリ秒）。砂利が残るなら長く
const TURN = 90;               // 1回に回る角度（右回り。左回りにしたいなら -90）
const TURN_WAIT = 150;         // 向きを変えてから掘り始めるまで（ミリ秒）
const GUI_CLOSE_AFTER = 5000;  // 画面が開いたら止まり、この時間たっても開いていたら閉じる（ミリ秒）

function handleScreen() {
    if (!screen.isOpen()) return false;
    mouse.up("left");
    const since = Date.now();
    while (screen.isOpen()) {
        if (Date.now() - since > GUI_CLOSE_AFTER) screen.close();
        wait(100);
    }
    return true;
}

while (true) {
    if (handleScreen()) continue;
    mouse.down("left");
    const start = Date.now();
    while (Date.now() - start < DIG_TIME) {
        if (screen.isOpen()) break;
        wait(100);
    }
    mouse.up("left");
    if (handleScreen()) continue;
    mouse.turn(TURN);
    wait(TURN_WAIT);
}
