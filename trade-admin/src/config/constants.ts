export const statusAccepts = ["00", "19"]
export const listTypeAccount = [
    {
        id: "LIVE",
        value: "LIVE",
    },
    {
        id: "DEMO",
        value: "DEMO",
    },
]

export  const statusTransactionList = [
    {
        id: "transactionInit",
        value: "INIT",
    },
    {
        id: "transactionSuccess",
        value: "SUCCESS",
    },
]

export const BASE_TRADING_VIEW_SOCKET = process.env.BASE_TRADING_VIEW_SOCKET as string;
export const BASE_GO_TRADE_SOCKET = process.env.BASE_GO_TRADE_SOCKET as string;
