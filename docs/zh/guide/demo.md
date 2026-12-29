# 在线演示

> 无需部署，直接浏览真实仪表盘、样例设备和告警。

## 演示地址

**[打开 HTTPS 演示](https://actors-creator-affecting-bidder.trycloudflare.com)**

演示使用 [Cloudflare Quick Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/)，隧道重启后地址可能变化。请收藏本页，而不是临时链接。

## 访客怎么进入

打开登录页，点击 **进入公开演示**，不用填写账号密码。访客可以浏览真实仪表盘、样例设备和告警；不能修改配置或下发指令，方便下一位访客看到同样的演示。

## 想完整试用？

任何 2 GB 内存的 VPS，60 秒能跑起来：

```bash
git clone https://github.com/dingdaoyi/simple-iot.git
cd simple-iot
cp .env.example .env
./deploy.sh deploy
```

打开 `http://localhost`，用 `admin / 123456` 登录（**外网部署前请务必改密码！**），
就是完整的读写功能，没有演示限制，没有共享数据，也不会每晚被清。

## 反馈问题

如果演示挂了、卡了或者行为异常，提个 issue：
<https://github.com/dingdaoyi/simple-iot/issues>

（标题随便起，「demo is broken」就行。）
