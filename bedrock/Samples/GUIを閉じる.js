// 5秒ごとに、開いている画面（チェストなど）を閉じます

const INTERVAL = 5000;   // 間隔（ミリ秒）

while (true) {
    if (screen.isOpen()) screen.close();
    wait(INTERVAL);
}
