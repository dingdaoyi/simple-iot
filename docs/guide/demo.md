# Live Demo

> Preview Simple IoT before installing it yourself. The demo requires a login.

## Where

**[Open the HTTPS demo](https://actors-creator-affecting-bidder.trycloudflare.com)**

The demo uses a [Cloudflare Quick Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/).
Its address can change when the tunnel restarts. Bookmark this documentation page rather than the temporary link.

## Demo access

The self-hosted default credentials do not work on the online demo. Use a demo account provided by the maintainer, or follow the self-hosting instructions below to try the full platform.

## What to look at

After signing in, explore your account's available features, such as the dashboard, devices, protocol drivers, rules, and telemetry history. Do not upload sensitive data to the shared demo.

## Want the full thing?

Spin up your own copy on any 2 GB VPS in 60 seconds:

```bash
git clone https://github.com/dingdaoyi/simple-iot.git
cd simple-iot
cp .env.example .env
./deploy.sh deploy
```

Open `http://localhost`, log in with `admin / 123456` (please change this
before exposing it to the internet!), and you have a full read-write platform
— no demo limits, no shared state, no nightly reset.

## Reporting issues

If the demo is down, slow, or behaving oddly, open an issue:
<https://github.com/dingdaoyi/simple-iot/issues>

(Don't worry about being polite — "demo is broken" is a perfectly fine title.)
