// 自動攻撃：決まった間隔で左クリック（攻撃）します
// 間隔は下の数字で変えられます

const INTERVAL = 650;   // 攻撃の間隔（ミリ秒。1000 = 1秒）

while (true) {
    if (screen.isOpen()) {   // チェストなどの画面が開いている間は休む
        wait(200);
        continue;
    }
    mouse.click("left");
    wait(INTERVAL);
}
