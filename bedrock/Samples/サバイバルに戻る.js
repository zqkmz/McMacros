// 30秒ごとに「/server survival」を送ります（落ちてロビーに戻されても、サバイバルに戻るため）
// liteserver に戻りたいときは、下の SERVER を "liteserver" に変えてください

const SERVER = "survival";
const INTERVAL = 30000;   // 間隔（ミリ秒。30000 = 30秒）

while (true) {
    chat.say("/server " + SERVER);
    wait(INTERVAL);
}
