export type ISymbol = {
    symbol: string,
    spread: number,
    bid: number,
    volume: number,
    contractSize: number,
    "logo_id": string,
    "base_currency_logo_id": string,
    "full_name": string,
    "sub_type": string,
    "isSymbolFavourite": number,
    "spreadMax": number,
    "ask": number,
    "spreadMin": number,
    "exchange": string,
    "id": string,
    "contract_size": number,
    "created_date": string,
    "group": string,
    "timeframe"?:string
}
export type IOrderTable = {
    id: number
    symbol: string
    openTime: string
    volume: number
    side: string // mua hoặc bán
    sideBefore: string // mua hoặc bán
    openPrice: number
    currentPrice: number
    stopLoss: number,
    takeProfit: number,
    profit: number,
    swap: number,
    commission: number,
    contractSize: number,
    activationPrice: number,
}
export type IGroupSymbol = {
    "group": string,
    "listSymbol": null | IMarketData
}

export type IMarketData = Array<ISymbol>

export enum IMatchCommandGoTrade  {
    TP="TP",
    SL="SL",
}

export enum IOrderGoTrade {
    BUY= "BUY",
    SELL= "SELL",
    "CANCEL"="CANCEL",
}

export enum IOrderPosition {
    "CLOSE"="CLOSE",
    "ACTIVE"="ACTIVE",
    "OPEN"="OPEN"
}
