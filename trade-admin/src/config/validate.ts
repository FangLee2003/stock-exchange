import * as yup from "yup";
import Router from "next/router";

export default function (translate:any){
    return {
        // Xác thực biểu mẫu thêm account transaction
        addAccountTransaction:{
            schema:yup.object().shape({
                userId: yup
                    .string()
                    .required(translate.validate("required")),
                groupId: yup
                    .string()
                    .required(translate.validate("required")),
                exchangeRate: yup
                    .string()
                    .required(translate.validate("required")),
                leverageCode: yup
                    .string().required(translate.validate("required")),
                ...(Router.pathname ==="account-transaction/add" ?{
                    balance: yup
                        .string().required(translate.validate("required")),
                    currency: yup
                        .string().required(translate.validate("required")),
                    transactionAccount: yup
                        .string(),
                }:{}),
                requestMaster: yup
                    .string().required(translate.validate("required")),
            }),
            defaultValue:{
                id: "",
                transactionAccount: "",
                balance: "",
                currency: "",
                leverageCode: "",
                requestMaster: "INIT",
                created_date: "",
                updatedDate: "",
                deletedDate: "",
            }
        },
        // Xác thực biểu mẫu thêm group transaction
        addGroupTransaction:{
            schema:yup.object().shape({
                groupName: yup
                    .string()
                    .required(translate.validate("required")),
                initialDeposit: yup
                    .string()
                    .required(translate.validate("required")),
                description: yup
                    .string()
                    .required(translate.validate("required")),
                type: yup
                    .string()
                    .required(translate.validate("required")),
                icon: yup
                    .string()
                    .required(translate.validate("required")),
            }),
            defaultValue: {

            }
        },
        addSymbolToGroup:{
            schema:yup.object().shape({
                groupSymbol: yup
                    .string()
                    .required(translate.validate("required"))
            })
        }
    }
}
