const _languages = {
    en: 'en',
    vn: 'vn',
} as const;


export enum FormActive {
    "LOGIN",
    "REGISTER",
    "FORGOT_PW",
    "VERIFY_OTP",
    "ALERT_DIALOG",
}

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

export enum TransactionType {
    DEPOSIT="DEPOSIT",
    WITHDRAW="WITHDRAW"
}
