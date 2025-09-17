import React, {useMemo} from 'react';
import PopupField from "@/UI/Popup/PopupField";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {ReactFCWithChildren} from "@/types";
import {ITransactionAccount} from "@/types/account";
import useAccountApi from "@/hooks/useAccountApi";

const ButtonChangeLeverage: ReactFCWithChildren<{
    item: any
}> = ({item}) => {
    const id = "leverage";
    const {translate} = useService();
    const {getListLeverage} = useAccountApi();
    // @ts-ignore
    const {data, isSuccess} = getListLeverage.useQuery("");
    const items: any = useMemo(() => !data ? [] : data, [data])
    const {values, setValue, reset} = useFormService();
    const {callApi} = useService();
    const {changeLeverage} = useAccountApi();
    const {leverageCode}: ITransactionAccount = item;
    const handleChange = async ({leverageCode}: any) => {
        let {notify, data: {data}} = await callApi(() => {
            return changeLeverage.initiate({
                "transTranId": item.id,
                "leverageCode": leverageCode
            });
        });
        notify();
        setValue("isOpen", []);
    }

    const handleClose = () => {
        setValue("isOpen", []);
    }

    return (
        <PopupField id={id} className={"rounded relative"}>
            <button>{translate.user("account.changeLeverage")}</button>
            <div className="fixed inset-0 z-10 bg-white bg-opacity-50 px-5" onClick={handleClose}>
                <div className="flex min-h-full justify-center items-center">
                    <div
                        className="relative transform overflow-hidden rounded-lg bg-white text-left shadow-xl transition-all w-full sm:max-w-lg">
                        {items && items.map((item: any, index: number) => {
                            return (
                                <div key={index} onClick={() => handleChange(item)}
                                     className={`hover:bg-primary text-dark border-b text-left p-1 font-light ${leverageCode === item.leverageCode ? 'bg-primary text-white' : ''}`}>{item.leverageCode}</div>
                            )
                        })}
                    </div>
                </div>
            </div>
        </PopupField>
    );
};

export default ButtonChangeLeverage;