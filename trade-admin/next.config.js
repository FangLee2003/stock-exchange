const path = require('path');

const nextConfig = {
    output: 'standalone',
    reactStrictMode: true,
    env: {
        BASE_URL: "https://api.tcmarkets.co/api/admin",
        BASE_TRADING_VIEW_SOCKET:"https://trading.tcmarkets.co",
        BASE_GO_TRADE_SOCKET:"https://websockets.tcmarkets.co/our-websocket",
    },
    sassOptions: {},
    typescript: {
        // !! WARN !!
        // Dangerously allow production builds to successfully complete even if
        // your project has type errors.
        // !! WARN !!
        ignoreBuildErrors: true,
    }
};
module.exports = nextConfig;
