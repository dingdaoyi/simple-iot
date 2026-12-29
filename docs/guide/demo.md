# Live Demo

> Try creating a product and adding a device without installing anything.

## Where

**[Open the HTTPS demo](https://actors-creator-affecting-bidder.trycloudflare.com)**

The demo uses a [Cloudflare Quick Tunnel](https://developers.cloudflare.com/cloudflare-one/networks/connectors/cloudflare-tunnel/do-more-with-tunnels/trycloudflare/).
Its address can change when the tunnel restarts. Bookmark this documentation page rather than the temporary link.

## Enter as a visitor

Sign in with **`admin` / `123456`**. These are public trial credentials, not the maintainer account.

Browse the sample records, create a product and device, and edit trial records. Deletion, changes to presets, script execution, and device commands are disabled. Do not enter real customer data, credentials, or personal information.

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
