const _languages = {
    en: 'en',
    vn: 'vn',
} as const;


export const typeBankAccount = {
    bank: "BANK",
    usdt: "USDT"
}

export enum TypeBankAccountForm {
    BANK = "bankAccount",
    USDT = "usdtAccount",
    NAME = "typeBankAccountForm"
}

export enum TypeProfileTab {
    USER_INFORMATION = "userInformation",
    ACCOUNT_INFORMATION = "accountInformation",
    NAME = "typeProfileTab"
}

export enum TypeAccount {
    LIVE = "LIVE",
    DEMO = "DEMO",
    NAME = "TypeAccount"
}

export enum TypeMethod {
    GET = "GET",
    POST = "POST",
    PUT = "PUT",
    DELETE = "DELETE"
}

export enum TypeRequestIb {
    INIT = "INIT",
    REQUEST = "REQUEST",
    SUCCESS = "SUCCESS",
}

export enum TagType {
    Table = "Table",
    Transaction = "Transaction",
    TreeIb = "TreeIb",
    RequestIb = "RequestIb",
    GoTrade = "GoTrade",
    CopyTrading = "CopyTrading",
}
