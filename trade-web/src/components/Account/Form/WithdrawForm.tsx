import React, {useEffect, useMemo} from 'react';
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import useAccountApi from "@/hooks/useAccountApi";
import {IWithdrawAccountTransactionPayload} from "@/types/account";
import {InputField} from "@/Fields/InputField";
import {typeBankAccount} from "@/types/enums";
import get from "lodash.get";
import {css} from "@emotion/css";
import {OptionProps} from "react-select/dist/declarations/src/components/Option";
import {SelectField} from "@/components/Common/Field/SelectField";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import i18n from "i18next";
import {toast} from "react-toastify";

const Option = (props: Partial<OptionProps<any, any, any>>) => {
    const {getStyles, children, innerProps, innerRef, isFocused, isSelected, data} = props;
    const {bankName, accountNumber, addressDigitalCurrency,} = data;
    return (
        <div
            ref={innerRef}
            // @ts-ignore
            className={`${css(getStyles('option', props))} ${isSelected ? "bg-blue-200" : ""}`}
            {...innerProps}
        >
            <div className={"grid grid-cols-4 gap-3 content-center"}>
                <div
                    className="col-span-1 bg-blue-100 text-blue-800 text-xs rounded p-1 truncate">{data.typeBankAccount === typeBankAccount.bank ? bankName : data.typeBankAccount}
                </div>
                <div className={'col-span-3 flex items-center'}>
                    {data.typeBankAccount === typeBankAccount.bank ? accountNumber : addressDigitalCurrency}
                </div>
            </div>
        </div>
    )
};
const AMOUNT = () => {
    const {handleSubmit, reset, values,setValue} = useFormService();
    const {callApi, translate} = useService();
    const {withdrawAccountTransaction, getWithdrawBankAccount} = useAccountApi();
    const {router} = useService();
    // @ts-ignore
    const {data, isSuccess,refetch,...a} = getWithdrawBankAccount.useQuery({typeBankAccount: values?.type});
    const convert = useMemo(()=>data?.hasOwnProperty("responseCode") ?[] :data,[data])
    const prefix = i18n.language === "vn" ? 'Vi' : 'En';
    const transactionCode = String(get(convert, 'transactionCode'));
    const listBankAccounts:any = get(convert, 'listBankAccounts') || [];
    const options = useMemo(() => {
        return listBankAccounts.map((item:any) => ({
            ...item,
            label: item.typeBankAccount === typeBankAccount.bank ? item.accountNumber : item.addressDigitalCurrency,
            value: item.id
        }))
    }, [listBankAccounts])
    const submit: any = async (payload: IWithdrawAccountTransactionPayload) => {
        let {status, notify} = await callApi(() => {
            return withdrawAccountTransaction.initiate({
                ...payload,
                transactionCode,
                transId: String(get(router, 'query.id')),
                exchangeRate: 24000,
                currency: "USD"
            });
        });
        notify();
        if (status) {
            refetch();
            reset();
        }
    };
    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
    }

    const val = useMemo(()=>{
        return options.find((item:any)=>{
            return item.id ===values['bankAccountId'];
        }) || "";
    },[values]);

    useEffect(()=>{
        if(data?.hasOwnProperty("responseCode")){
            toast.error(get(data, `message${prefix}`), {
                type: "warning",
            })
        }
    },[data]);

    return (
        <form onSubmit={handleSubmit(submit)}
              className='w-full sm:w-[500px] bg-white shadow rounded mx-auto p-5 space-y-3 my-20 border'>
            <div className={"flex flex-col items-center space-y-3 h-[70px] justify-center"}>
                <label
                    className='font-semibold'>{translate.user(values.type === typeBankAccount.bank ? 'account.bankTransferUsd' : 'account.usdtTrc20')}</label>
            </div>
            <InputField min={1} className={"h-[46px] w-full border focus-visible:outline-none h-[40px] px-2 rounded-md"}
                        type={"number"} name={"amount"}/>
            <SelectField
                name={"bankAccountId"}
                isDisabled={!isSuccess}
                options={options}
                components={{Option}}
                callBack={handleSelect}
                value={val}
            >
            </SelectField>
            <button
                type="submit"
                className={`flex w-full justify-center rounded-md bg-primary px-3 py-1.5 text-sm font-semibold uppercase leading-6 text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600`}
            >
                {translate.user("account.withdraw")}
            </button>
        </form>
    )
}

const WithdrawForm = () => {
    return (
        <div className={"max_sm:px-2"}>
            <AMOUNT/>
        </div>
    );
};

export default WithdrawForm;
