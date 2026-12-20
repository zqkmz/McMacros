// ブレイズトラップ用：毎秒、剣を持って正面を殴る / 10回に1回、真後ろを向いて殴ってから正面に戻る
// 正面を向いてからオンにしてください
// 先に「設定」→「視点の回り方」でテストして、180度きっちり回るようにしておきます

const SWORD_SLOT = 9;    // 剣を入れているホットバーの位置（1〜9。左から数える）
const INTERVAL = 1000;   // 1回の長さ（ミリ秒）
const BACK_EVERY = 10;   // 何回に1回、真後ろを殴るか
const LOOK_WAIT = 100;   // 向きを変えてから殴るまで（ミリ秒）

let count = 0;
while (true) {
    if (screen.isOpen()) {   // 画面が開いている間は休む
        wait(200);
        continue;
    }
    count++;
    hotbar(SWORD_SLOT);
    if (count % BACK_EVERY === 0) {
        mouse.turn(180);           // 真後ろを向く
        wait(LOOK_WAIT);
        mouse.click("left");
        wait(LOOK_WAIT);
        mouse.turn(-180);          // 正面に戻る
        wait(INTERVAL - LOOK_WAIT * 2);
    } else {
        mouse.click("left");
        wait(INTERVAL);
    }
}
