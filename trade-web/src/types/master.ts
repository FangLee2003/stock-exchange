export type ITransactionMaster  = {
    id: string;
    user: string;
    transactionAccount: string;
    requestMaster: string;
    createdDate: string;
    updatedDate: string;
    name: string;
    email: string;
    linkAvatar: string;
    profitDate: { [date: string]: number }[];
    profitMonthly: number;
}
