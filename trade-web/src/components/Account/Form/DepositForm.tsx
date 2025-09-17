import React from 'react';
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import useAccountApi from "@/hooks/useAccountApi";
import {IDepositPayload, IQrCodePayload, IReturnBankQrCode, IReturnUsdtQrCode} from "@/types/account";
import {InputField} from "@/Fields/InputField";
import {typeBankAccount} from "@/types/enums";
import get from "lodash.get";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";
import QRCode from "react-qr-code";
const USDT = ({setType}: any) => {
    const {translate, callApi} = useService();
    const {handleSubmit, reset, values, formState: {errors}} = useFormService();
    const {digitalCurrency, qrCodeDigitalCurrency, amount, exchangeRate, imageTransfer}: IReturnUsdtQrCode = values;
    const {depositAccountTransaction} = useAccountApi();
    const submit: any = async (payload: IDepositPayload) => {
        let {status, notify, data: {data}} = await callApi(() => {
            return depositAccountTransaction.initiate(payload);
        });
        if (status) {
            reset({amount: '', form: 'amount', type: values.type})
        }
        notify();
    };
    const copy = () => {
        navigator.clipboard.writeText(digitalCurrency)
    }
    return (
        <form onSubmit={handleSubmit(submit)}
              className='w-full sm:w-[500px] bg-white shadow rounded mx-auto p-5 space-y-3 my-20 border'>
            <div className={"flex flex-col items-center space-y-3"}>
                <label className='font-semibold'>{translate.user("account.usdtTrc20")}</label>
                <label className='text-xs'>{translate.user('account.message.0')}<span
                    className='font-semibold'> {translate.user("account.usdtTrc20")}</span> {translate.user('account.message.1')}
                </label>
                <ImagePlacerHolder src={`${qrCodeDigitalCurrency}`} className='w-full'/>
            </div>

            <div className={"font-medium"}>{translate.user("account.proof")}</div>
            <label htmlFor="imageTransfer"
                   className="w-full h-[50px] flex justify-center items-center text-xs border border-gray-300 rounded-md p-2">
                <div className={"text-xl w-auto px-3 rounded-md"}>
                    {translate.user("account.clickToUpload")} {imageTransfer &&
                    <i className="bi bi-check-lg text-secondary"></i>}
                </div>
            </label>
            <div className={"flex justify-center"}>
                {imageTransfer && <ImagePlacerHolder value={imageTransfer} className={"w-2/3 min-h-[120px]"}/>}
            </div>
            <InputField
                name="imageTransfer"
                type="file"
                accept="image/*"
                style={{display: 'none'}}
            />
            <div className="w-full flex justify-between text-xs border border-gray-300 rounded-md p-2">
                <input
                    id={"copy"}
                    className="flex-grow p-1 focus:outline-none"
                    value={digitalCurrency}
                    readOnly
                />
                <img
                    onClick={copy}
                    src="/copy.png"
                    className="h-8 w-auto ml-2 px-3 py-1 rounded-md hover:bg-neutral-100 focus:outline-none"
                />
            </div>
            <button
                type="submit"
                className={`flex w-full justify-center rounded-md bg-primary px-3 py-1.5 text-sm font-semibold uppercase leading-6 text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600`}
            >
                {translate.user("account.sendRequest")}
            </button>
            <p className='text-t-normal text-[0.6rem] text-center'>{translate.user('account.message.2')}</p>
        </form>
    )
}

const BANK = () => {
    const {translate, callApi} = useService();
    const {handleSubmit, reset, values} = useFormService();
    const {amount, qrCode, exchangeRate,accountNumber, bankName,imageTransfer}: IReturnBankQrCode = values;
    const {depositAccountTransaction} = useAccountApi();

    const submit: any = async (payload: IDepositPayload) => {
        let {status, notify, data: {data}} = await callApi(() => {
            return depositAccountTransaction.initiate(payload);
        });
        if (status) {
            reset({amount: '', form: 'amount', type: values.type})
        }
        notify();

    };
    return (
        <form
            onSubmit={handleSubmit(submit)}
            className='w-full sm:w-[500px] bg-white shadow rounded mx-auto p-5 space-y-3 my-20 border'>
            <div className={"flex flex-col items-center space-y-3"}>
                <label className='font-semibold'>QR CODE GATEWAY</label>
                <QRCode value={qrCode} className='w-2/3'/>
            </div>
            <InputField disabled={true} containerClassName={"space-y-1"}
                        className={"bg-transparent w-full border-b focus-visible:outline-none"} label={"bankName"}
                        name={"bankName"}/>
            <InputField disabled={true} containerClassName={"space-y-1"}
                        className={"bg-transparent w-full border-b focus-visible:outline-none"} label={"accountName"}
                        name={"accountName"}/>
            <InputField disabled={true} containerClassName={"space-y-1"}
                        className={"bg-transparent w-full border-b focus-visible:outline-none"} label={"accountNumber"}
                        name={"accountNumber"}/>
            <InputField disabled={true} containerClassName={"space-y-1"}
                        className={"bg-transparent w-full border-b focus-visible:outline-none"}
                        label={"transactionCode"}
                        name={"transactionCode"}/>
            <div className={"w-full flex justify-between items-center gap-4 h-[60px]"}>
                <div className={"w-2/5 border flex flex-col items-center py-1 rounded-md"}>
                    <div className={"text-gray"}>USD</div>
                    <div className={"font-medium"}>{amount}</div>
                </div>
                <div>
                    <i className="bi bi-arrow-left-right"></i>
                </div>
                <div className={"w-2/5 border flex flex-col items-center py-1 rounded-md"}>
                    <div className={"text-gray"}>VND</div>
                    <div className={"font-medium"}>{parseInt(String(amount)) * parseInt(String(exchangeRate))}</div>
                </div>
            </div>
            <div className={"font-medium"}>{translate.user("account.proof")}</div>
            <label htmlFor="imageTransfer"
                   className="w-full h-[50px] flex justify-center items-center text-xs border border-gray-300 rounded-md p-2">
                <div className={"text-xl w-auto px-3 rounded-md"}>
                    {translate.user("account.clickToUpload")} {imageTransfer &&
                    <i className="bi bi-check-lg text-secondary"></i>}
                </div>
            </label>
            <div className={"flex justify-center"}>
                {imageTransfer && <ImagePlacerHolder value={imageTransfer} className={"w-2/3 min-h-[120px]"}/>}
            </div>
            <InputField
                name="imageTransfer"
                type="file"
                accept="image/*"
                style={{display: 'none'}}
            />
            <button
                type="submit"
                className={`flex w-full justify-center rounded-md bg-primary px-3 py-1.5 text-sm font-semibold uppercase leading-6 text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600`}
            >
                {translate.user("account.deposit")}
            </button>
        </form>
    )
}

const AMOUNT = () => {
    const {handleSubmit, reset, values,setFocus} = useFormService();
    const {callApi, translate} = useService();
    const {getQrCodeDeposit, getUsdtAccountAdmin} = useAccountApi();
    const {router} = useService();
    const user = useGetStore(selectUserBasic);
    const submit: any = async (payload: IQrCodePayload) => {
        let {status, notify, data: {data}} = await callApi(() => {
            if (values.type === typeBankAccount.bank) {
                return getQrCodeDeposit.initiate(payload);
            }
            return getUsdtAccountAdmin.initiate(payload);
        });
        notify();
        if (status) {
            reset({
                ...values,
                ...payload,
                ...data,
                exchangeRate: user.exchangeRate,
                transId: get(router, 'query.id'),
                form: "next"
            })
        }
    };

    return (
        <form onSubmit={handleSubmit(submit)}
              className='w-full sm:w-[500px] bg-white shadow rounded mx-auto p-5 space-y-3 my-20 border'>
            <div className={"flex flex-col items-center space-y-3 h-[70px] justify-center"}>
                <label
                    className='font-semibold'>{translate.user(values.type === typeBankAccount.bank ? 'account.bankTransferUsd' : 'account.usdtTrc20')}</label>
            </div>
            <InputField
                min={1}
                className={"w-full border focus-visible:outline-none h-[40px] px-2 rounded-md focus:border-secondary"}
                type={"number"}
                name={"amount"}
            />
            <button
                type="submit"
                className={`flex w-full justify-center rounded-md bg-primary px-3 py-1.5 text-sm font-semibold uppercase leading-6 text-white shadow-sm hover:bg-blue-500 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600`}
            >
                {translate.user("account.deposit")}
            </button>
        </form>
    )
}

const DepositForm = () => {
    const {values} = useFormService();
    return (
        <div className={"max_sm:px-2"}>
            {values.form === "amount" ? <AMOUNT/>
                : (
                    <div>
                        {values.type === typeBankAccount.bank && <BANK/>}
                        {values.type === typeBankAccount.usdt && <USDT/>}
                    </div>
                )
            }
        </div>
    );
};

export default DepositForm;
