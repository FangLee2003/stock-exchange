export type typeBankAccount = "BANK" | "USDT";
export interface IAddAccountTransaction {
    groupId: string,
    exchangeRate?: number
}

// Deposit

export type IQrCodePayload = {
    "amount": number,
}

export type IBankQrCodePayload = {
    "accountName": string,
    "qrCode": string,
    "bankName": string,
    "amount": number,
    "exchangeRate": number,
    "transactionCode": string
}

export type IReturnBankQrCode = {
    "accountName": string,
    "accountNumber":string,
    "qrCode": string,
    "bankName": string,
    "amount": number,
    "exchangeRate": number,
    "transactionCode": string,
    "imageTransfer"?:string
}

export type IReturnUsdtQrCode = {
    "digitalCurrency": string,
    "qrCodeDigitalCurrency": string,
    "transactionCode": string,
    "amount"?:number,
    "exchangeRate"?: number,
    "imageTransfer"?:string
}

export type IDepositPayload = {
    "transactionCode": string,
    "transId": string,
    "amount": number,
    "exchangeRate": number,
    "imageTransfer": string,
    "type": typeBankAccount
}


// withdraw

export type IWithDrawBankAccountPayload = {
    "typeBankAccount":typeBankAccount
}
export type IListBankAccounts ={
    "id": string,
    "accountName": string,
    "bankName": string,
    "accountNumber": number,
    "typeBankAccount": typeBankAccount,
    "addressDigitalCurrency"?: string,
    "networkDigitalCurrency"?: string,
    "qrCodeDigital"?: null,
    "createdDate": string,
    "updatedDate": string
}
export type IReturnWithDrawBankAccount = {
    "transactionCode": string,
    "listBankAccounts": Array<IListBankAccounts>
}

export type IWithdrawAccountTransactionPayload = {
    "transactionCode": string, // code transaction
    "transId": string, // With draw from transID
    "bankAccountId" :string, // To Account Bank
    "amount": number,
    "exchangeRate": number,
    "currency": "USD"
}

// transfer

export type ITransferAccountTransactionPayload = {
    "transIdDebit": string,
    "transIdCredit": string,
    "amount": number,
    "exchangeRate": number,
    "currency": "USD"
}


export type ITransactionAccount = {
    "id": string,
    "transactionAccount": string,
    "groupName": string,
    "groupType": string,
    "type"?: string,
    "groupIcon": string,
    "currency": "USD" | "VND",
    "balance": number,
    "leverageCode": string,
    "requestMaster": string,
    "equity": number,
    "margin": number,
    "credit": number,
    "profit": number,
    "freeFunds": number,
    "marginLevel": number,
    "forWithdrawal": number,
    "createdDate": string,
    "updatedDate": string,
    "payments": Array<{
        "paymentContext": string,
        "createDate": string,
        "amount": string,
        "currency": "USD" | "VND"
    }>
}

export type IChangeLeveragePayload = {
    "transTranId": string,
    "leverageCode": string,
}

export type IPaymentHistory = {
    amount:string,
    date:string,
    id:string,
    paymentType:typeBankAccount,
    status:"REJECT" | "APPROVE"
    type:"DEPOSIT" | "WITHDRAW"
}

export type IReturnTransactionAccount = Array<ITransactionAccount>
