import React, {useMemo} from 'react';
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import useAccountApi from "@/hooks/useAccountApi";
import {ITransferAccountTransactionPayload} from "@/types/account";
import {InputField} from "@/Fields/InputField";
import {SelectField} from "@/components/Common/Field/SelectField";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";

const AMOUNT = () => {
    const {handleSubmit, reset, values} = useFormService();
    const {callApi, translate} = useService();
    const {transferAccountTransaction, getListAccountInternalTransfer, } = useAccountApi();
    const user = useGetStore(selectUserBasic);
    const {router} = useService();
    const {
        data,
        isSuccess
    } = getListAccountInternalTransfer.useQuery({id: `${router.query?.id}`}, {skip: !router.query?.id});

    const submit: any = async (payload: ITransferAccountTransactionPayload) => {
        let {status, data, notify} = await callApi(() => {
            return transferAccountTransaction.initiate({
                ...payload,
                exchangeRate: user?.exchangeRate,
                currency: "USD"
            });
        });
        notify();
        if (status) {
            reset();
        }
    };
    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
    }

    const options = useMemo(() => {
        return !data ? [] : data.map(item => ({...item, label: item.transactionAccount, value: item.id}))
    }, [data]);

    const val: any = useMemo(() => {
        return options.find((item: any) => {
            return item.id === values['transIdCredit'];
        }) || "";
    }, [values]);
    return (
        <form onSubmit={handleSubmit(submit)}
              className='w-full sm:w-[500px] bg-white shadow rounded mx-auto p-5 space-y-3 my-20 border'>
            <div className={"flex flex-col items-center space-y-3 h-[70px] justify-center"}>
                <label
                    className='font-semibold'>{translate.user('account.internalTransfer')}</label>
            </div>
            <div className={"border rounded-md px-2 py-1 h-[60px]"}>
                <div className={"text-normal"}>{translate.form("transIdDebit")}</div>
                <InputField disabled={true} className={"w-full bg-transparent focus-visible:outline-none my-1"}
                            name={"transactionAccount"} value={values["transactionAccount"]}/>
            </div>
            <SelectField
                name={"transIdCredit"}
                isDisabled={!isSuccess}
                options={options}
                callBack={handleSelect}
                value={val}
            >
            </SelectField>

            <InputField className={"w-full border focus-visible:outline-none h-[46px] px-2 py-1 rounded-md"}
                        type={"number"}
                        min={1} name={"amount"}/>
            <button
                type="submit"
                className={`flex w-full justify-center rounded-md bg-primary px-3 py-1.5 text-sm font-semibold uppercase leading-6 text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600`}
            >
                {translate.user("account.withdraw")}
            </button>
        </form>
    )
}

const TransferForm = () => {
    return (
        <div className={"max_sm:px-2"}>
            <AMOUNT/>
        </div>
    );
};

export default TransferForm;
