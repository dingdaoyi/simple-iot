# 在线演示

> 无需部署，体验从创建产品到添加设备、查看设备详情的流程。

## 演示地址

**[打开 HTTPS 演示](https://actors-creator-affecting-bidder.trycloudflare.com)**

演示使用 [Cloudflare Quick Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/)，隧道重启后地址可能变化。请收藏本页，而不是临时链接。

## 访客怎么进入

打开演示站，使用 **`admin` / `123456`** 登录。这是公开测试身份，不是维护者账号。

可以查看已有样例，也可以新增产品和设备，并编辑新建的试用记录。平台禁止删除、修改预置记录、运行脚本或下发设备指令。请勿输入真实客户数据、设备凭证或个人信息。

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
