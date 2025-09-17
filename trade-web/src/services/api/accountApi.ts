import {IGenericResponse} from "src/types";
import {checkAccepts} from "@/utils/help";
import {
    IAddAccountTransaction,
    IBankQrCodePayload,
    IChangeLeveragePayload,
    IDepositPayload,
    IQrCodePayload,
    IReturnBankQrCode,
    IReturnUsdtQrCode,
    IReturnWithDrawBankAccount,
    ITransactionAccount,
    ITransferAccountTransactionPayload,
    IWithdrawAccountTransactionPayload,
    IWithDrawBankAccountPayload,
} from "@/types/account";
import {isEmpty} from "@firebase/util";
import Router from "next/router";
import {baseApi} from "@/services/api/base/baseApi";
import get from "lodash.get";
import {makeEndpointTable} from "@/services/api/base/makeEndpointTable";
import {TagType} from "@/types/enums";
import {makeEndpoint} from "@/services/api/base/makeEndpoint";

export const accountApi = baseApi.setup({
    reducerPath: "accountApi",
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
}).injectEndpoints({
    endpoints: (builder) => ({
        getListGroup: builder.query<IGenericResponse<any>, null>({
            query() {
                return {
                    url: 'acct/get-list-group',
                    method: 'GET',
                };
            },
            transformResponse(result: any) {
                if (checkAccepts(result)) {
                    return result.data
                }
            },
        }),
        getListPaymentHistory: builder.query<IGenericResponse<any>, {
            transId: string,
            page: number,
            size: number
        }>({
            ...makeEndpointTable({
                args: {
                    url: 'acct/get-list-payment-history',
                    method: 'POST',
                },
                isTable: true,
            },),
        }),
        getListLedgers: builder.query<IGenericResponse<any>, {
            transId: string,
            page: number,
            size: number
        }>({
            ...makeEndpointTable({
                args: {
                    url: 'acct/get-list-ledgers',
                    method: 'POST',
                },
                isTable: true
            },),
        }),
        getListOpenPosition: builder.query<IGenericResponse<any>, {
            transId: string,
            type?: string,
            page?: number,
            size?: number
        }>({
            ...makeEndpointTable({
                args: {
                    url: 'acct/get-list-trade-position',
                    method: 'POST',
                },
                isTable: true,
            },),
        }),
        getListClosePosition: builder.query<IGenericResponse<any>, {
            transId: string,
            type?: string,
            page?: number,
            size?: number
        }>({
            ...makeEndpointTable({
                args: {
                    url: 'acct/get-list-trade-position',
                    method: 'POST',
                },
                isTable: true,
            },),
        }),
        getListActivePosition: builder.query<IGenericResponse<any>, {
            transId: string,
            type?: string,
            page?: number,
            size?: number
        }>({
            ...makeEndpointTable({
                args: {
                    url: 'acct/get-list-trade-position',
                    method: 'POST',
                },
                isTable: true,
            },),
        }),
        getListLeverage: builder.query<IGenericResponse<any>, null>({
            query() {
                return {
                    url: 'acct/get-list-leverage',
                    method: 'GET',
                };
            },
            transformResponse(result: any) {
                if (checkAccepts(result)) {
                    return result.data
                }
            }
        }),
        getAccountTransactionById: builder.query<ITransactionAccount | any, {
            id: string
        }>({
            ...makeEndpoint({
                args:{
                    url: `user/get-account-transaction-by-id`,
                    method: 'GET',
                },
                isInvalidatesTags:false
            }),
            async transformResponse(result: any, meta: any, arg: any) {
                if (isEmpty(result.data) && !Router.query.id) {
                    Router.push("/")
                }
                return result.data || {};
            },
            serializeQueryArgs:({endpointName,queryArgs})=>endpointName+`_${queryArgs?.id}`,
            providesTags: (result: any, error: any, arg: any) => {
                return [{type: 'Transaction', id: arg.id}]
            },
        }),
        addAccountTransaction: builder.mutation<IGenericResponse<any>, IAddAccountTransaction>({
            query(body) {
                return {
                    url: 'acct/add-account-transaction',
                    method: 'POST',
                    body
                };
            },
        }),
        getQrCodeDeposit: builder.mutation<IGenericResponse<IReturnBankQrCode>, IQrCodePayload>({
            query(body) {
                // @ts-ignore
                const arg = new URLSearchParams(body).toString()
                return {
                    url: `acct/get-qr-code-deposit?${arg}`,
                    method: 'GET',
                };
            }
        }),
        getUsdtAccountAdmin: builder.mutation<IGenericResponse<IReturnUsdtQrCode>, IQrCodePayload>({
            query(body) {
                // @ts-ignore
                const arg = new URLSearchParams(body).toString()
                return {
                    url: `acct/get-usdt-account-admin?${arg}`,
                    method: 'GET',
                };
            }
        }),
        depositAccountTransaction: builder.mutation<IGenericResponse<any>, IDepositPayload | IBankQrCodePayload>({
            query(body) {
                return {
                    url: 'acct/deposit-account-transaction',
                    method: 'POST',
                    body
                };
            }
        }),
        getWithdrawBankAccount: builder.query<IReturnWithDrawBankAccount, IWithDrawBankAccountPayload>({
            query(body) {
                // @ts-ignore
                const arg = new URLSearchParams(body).toString()
                return {
                    url: `acct/get-withdraw-bank-account?${arg}`,
                    method: 'GET',
                };
            },
            async transformResponse(result: any, meta: any, arg: any) {
                if (get(result, "responseCode") === '15') {
                    return result;
                }
                return result.data || [];
            },
        }),
        withdrawAccountTransaction: builder.mutation<IGenericResponse<any>, IWithdrawAccountTransactionPayload>({
            query(body) {
                return {
                    url: 'acct/withdraw-account-transaction',
                    method: 'POST',
                    body
                };
            }
        }),
        getListAccountInternalTransfer: builder.query<Array<ITransactionAccount>, {
            id: string
        }>({
            query(body) {
                // @ts-ignore
                const arg = new URLSearchParams(body).toString()
                return {
                    url: `user/list-account-internal-transfer?${arg}`,
                    method: 'GET',
                };
            },
            async transformResponse(result: any, meta: any, arg: any) {
                return result.data || []
            },
        }),
        transferAccountTransaction: builder.mutation<IGenericResponse<any>, ITransferAccountTransactionPayload>({
            query(body) {
                return {
                    url: 'acct/transfer-account-transaction',
                    method: 'POST',
                    body
                };
            },
            invalidatesTags: (result: any, error: any, arg: any) => {
                return [
                    {type: 'Transaction', id: arg?.transIdDebit},
                ]
            },
        }),
        changeLeverage: builder.mutation<IGenericResponse<any>, IChangeLeveragePayload>({
            query(body) {
                return {
                    url: 'acct/change-leverage',
                    method: 'PUT',
                    body
                };
            },
            invalidatesTags: (result: any, error: any, arg: any) => {
                return [
                    {type: 'Transaction', id: arg?.transIdDebit},
                ]
            },
        }),
    }),
});


