// 玄武岩製造機（北・西・南・東）を回って掘り続けます
// 4つの製造機の真ん中に立ち、北の玄武岩を真っすぐ見てからオンにしてください
// 先に「設定」→「視点の回り方」でテストして、90度きっちり回るようにしておきます

const DIG_TIME = 800;    // 1方向を掘る時間（ミリ秒）。掘りきれないなら長く
const TURN = -90;        // 1回に回る角度（北→西→南→東 は左回りなので -90）
const TURN_WAIT = 100;   // 向きを変えてから掘り始めるまで（ミリ秒）

while (true) {
    if (screen.isOpen()) {   // 画面が開いている間は休む
        mouse.up("left");
        wait(200);
        continue;
    }
    mouse.down("left");
    wait(DIG_TIME);
    mouse.up("left");
    mouse.turn(TURN);
    wait(TURN_WAIT);
}
