# 在线演示

> 部署前可以先看看 Simple IoT；在线演示需要登录。

## 演示地址

**[打开 HTTPS 演示](https://actors-creator-affecting-bidder.trycloudflare.com)**

演示使用 [Cloudflare Quick Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/)，隧道重启后地址可能变化。请收藏本页，而不是临时链接。

## 演示账号

自部署的默认账号密码不能登录在线演示。请使用维护者提供的演示账号；如果没有账号，可以按下文自行部署，体验完整功能。

## 可以看什么

登录后，可以按账号权限查看仪表盘、设备、协议驱动、规则和历史遥测数据。请不要向共享演示环境上传敏感数据。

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
