import React, {ChangeEvent, useMemo} from 'react';
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import {IBankAccount} from "src/types";
import useService from "@/hooks/useService";
import styles from "@/components/User/User.module.scss";
import {TypeBankAccountForm} from "@/types/enums";
import * as yup from "yup";
import UserForm from "@/components/User/Form/UserForm";
import {profile_config} from "@/components/User/user.config";
import pick from "lodash.pick";
import useGetStore from "@/hooks/useGetStore";
import {selectUserProfile} from "@/services/reducers/userReducer";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";

interface AccountFormInterface {
    type: string | TypeBankAccountForm.BANK | TypeBankAccountForm.USDT,
    addForm: (payload: any) => void,
    defaultValue: IBankAccount
}

export type CardAccountProps = {
    account: IBankAccount;
    index: number;
}

function CardAccount({account, index}: CardAccountProps) {
    let regex = /^(..).*(..)$/;
    const {translate} = useService();
    return (
        <div className='flex flex-col gap-4 mb-6 p-6 border border-primary shadow rounded overflow-hidden'>
            <div className='flex flex-row justify-between mb-4'>
                <label className='text-base font-semibold text-dark'>{`${index + 1}. Bank Details`}</label>
            </div>
            {
                account?.typeBankAccount === "BANK" &&
                <div className={"md:grid grid-cols-2"}>
                    <div className={"flex flex-col"}>
                        <label className='text-t-normal'><span
                            className={"w-[100px]"}>{translate.form('bankName')}</span>: {account.bankName}
                        </label>
                        <label className='text-t-normal'><span
                            className={"w-[100px]"}>{translate.form('accountNumber')}</span>: {`${account.accountNumber}`.replace(regex, '**$1$2**')}
                        </label>
                    </div>
                    <div className={"flex flex-col md:items-end"}>
                        <label className='text-t-normal'><span
                            className={"w-[100px]"}>{translate.form('accountName')}</span>: {account.accountName}
                        </label>
                    </div>
                </div>
            }
            {
                account?.typeBankAccount === "USDT" &&
                <div className={"md:grid grid-cols-2"}>
                    <div className={"flex flex-col space-y-4"}>
                        <label className='text-t-normal whitespace-normal'><span
                            className={"w-[100px]"}>{translate.form('addressDigitalCurrency')}</span>: <span>{account.addressDigitalCurrency}</span>
                        </label>
                        <label className='text-t-normal'><span
                            className={"w-[100px]"}>{translate.form('networkDigitalCurrency')}</span>: {account.networkDigitalCurrency}
                        </label>
                    </div>
                    <div className={"flex flex-col space-y-4 lg:items-end items-center my-5"}>
                        <div className={"lg:h-32 w-1/2"}>
                            <ImagePlacerHolder value={account.qrCodeDigital} alt="qrCodeDigital"
                                               className={"object-contain lg:h-32 lg:float-right"}/>
                        </div>
                    </div>
                </div>
            }
        </div>
    );
}

const BankAccountForm = ({type, addForm, defaultValue}: AccountFormInterface) => {
    const {values, formState: {isSubmitting}, handleSubmit, reset} = useFormService();
    const userProfile: any = useGetStore(selectUserProfile);
    const hasEditProfile = useMemo(() => !userProfile?.verifyIdentity || ["REJECT"].includes(userProfile?.verifyIdentity), [userProfile]);
    const {translate} = useService();
    const handleAddAccountSubmit = (payload: IBankAccount) => {
        addForm(pick(payload, Object.keys(defaultValue)));
        reset();
    };

    return (
        <div>
            <div className='md:grid grid-cols-2 gap-4'>
                {Object.keys(defaultValue).map((item: any, index: number) => {
                    if (item === "qrCodeDigital") return <></>
                    return (
                        <div key={index} className='mb-4'>
                            <div className="mt-2">
                                <InputField
                                    disabled={!hasEditProfile}
                                    label={item}
                                    type={item.includes("Number") ? 'number' : 'text'}
                                    name={item}
                                    min={0}
                                />
                            </div>
                        </div>
                    )
                })}
                {type === TypeBankAccountForm.USDT &&
                    <React.Fragment>
                        <div className={styles["identify-image"]}>
                            <div className={"col-span-1"}>
                                <InputField
                                    label="qrCodeDigital"
                                    name="qrCodeDigital"
                                    type="file"
                                    accept="image/*"
                                    style={{display: 'none'}}
                                    disabled={!hasEditProfile}
                                />
                                <label htmlFor="qrCodeDigital"
                                       className={styles["identify-image__input--file"]}>
                                    <p>{values?.["qrCodeDigitalName"]}</p>
                                    <div><i
                                        className="bi bi-cloud-arrow-up-fill"></i></div>
                                </label>
                            </div>
                        </div>
                        <div className={styles["identify-image"]}>
                            {
                                values?.["qrCodeDigital"] &&
                                <div className={`${styles["identify-image--container"]} col-span-1 overflow-auto`}>
                                    <ImagePlacerHolder value={values?.["qrCodeDigital"]}
                                                       className={"object-contain lg:h-32 lg:float-right"}
                                                       alt="qrCodeDigital"/>
                                </div>
                            }
                        </div>
                    </React.Fragment>
                }
            </div>
            <div className='flex flex-row justify-end'>
                <button
                    disabled={!hasEditProfile}
                    onClick={handleSubmit(handleAddAccountSubmit)}
                    type={"button"}
                    className="w-24 float-left text-white bg-primary rounded p-2 mb-2 m-2"
                >
                    {translate.user(type === TypeBankAccountForm.BANK ? "profile.addBank" : "profile.addUsdt")}
                </button>
            </div>
        </div>
    )

}

const UserFormWithAdditionalBankAccount = () => {
    const {translate} = useService();
    const {values, setValue, clearErrors} = useFormService();
    const paymentMethods = [
        {
            id: 0,
            type: TypeBankAccountForm.BANK,
        },
        {
            id: 1,
            type: TypeBankAccountForm.USDT,
        },
    ];

    const handleOnchange = (e: ChangeEvent) => {
        setValue(TypeBankAccountForm.NAME, e.target.id);
        clearErrors();
    }

    const addForm = (payload: any) => {
        const rootName = `${values[TypeBankAccountForm.NAME]}Lists`
        setValue(`${rootName}.${values[rootName].length}`, {
            id: "",
            ...payload,
            typeBankAccount: values[TypeBankAccountForm.NAME] === TypeBankAccountForm.BANK ? "BANK" : "USDT",
        });
    };

    const usdtAccountSchema = yup.object().shape({
        addressDigitalCurrency: yup.string().max(150, translate.validate("format.max", {length: 150})).required(translate.validate("required")),
        networkDigitalCurrency: yup.string().max(50, translate.validate("format.max", {length: 50})).required(translate.validate("required")),
        qrCodeDigital: yup.string().required(translate.validate("required"))
    });
    const bankAccountSchema = yup.object({
        bankName: yup.string().max(100, translate.validate("format.max", {length: 100})).required(translate.validate("required")),
        accountName: yup.string().max(50, translate.validate("format.max", {length: 50})).required(translate.validate("required")),
        accountNumber: yup.string().max(50, translate.validate("format.max", {length: 50})).required(translate.validate("required")),
        confirmAccountNumber: yup.string().max(50, translate.validate("format.max", {length: 50})).required(translate.validate("required")).oneOf([yup.ref("accountNumber")], translate.validate("format.verifyAccountNumber"))
    });

    const {bankAccountDefaultValue, usdtAccountDefaultValue} = profile_config;
    const accountSchema = useMemo(() => values[TypeBankAccountForm.NAME] === TypeBankAccountForm.BANK ? bankAccountSchema : usdtAccountSchema, [values[TypeBankAccountForm.NAME]])
    const accountDefaultValue = useMemo(() => values[TypeBankAccountForm.NAME] === TypeBankAccountForm.BANK ? bankAccountDefaultValue : usdtAccountDefaultValue, [values[TypeBankAccountForm.NAME]])
    return (
        <div className='lg:grid grid-cols-5'>
            <div className='col-span-2 group max_lg:flex flex-wrap items-start justify-between'>
                {paymentMethods.map((method, index: number) => (
                    <label key={index}
                           className='inline flex items-center cursor-pointer group mb-6 sm:w-1/2 lg:w-auto'>
                        <input
                            type="radio"
                            name="payment-method"
                            className="h-5 w-5 cursor-pointer appearance-none rounded border border-gray-300 checked:border-blue-500 checked:bg-blue-500 checked:before:bg-blue-500"
                            id={`${method.type}`}
                            checked={values[TypeBankAccountForm.NAME] === method.type}
                            onChange={handleOnchange}
                        />
                        <span className="ml-2 flex text-t-normal group-checked:text-primary">
                            {translate.user(`profile.${method.type}`)}
                        </span>
                    </label>
                ))}
            </div>
            <div className='col-span-3 overflow-auto'>
                {values[`${values[TypeBankAccountForm.NAME]}Lists`].map((item: any, index: any) => {
                    return (
                        <div key={item.id || index}>
                            <CardAccount account={item} index={index}/>
                        </div>
                    )
                })}
                <div
                    className='flex flex-col gap-4 mb-6 p-6 border border-light shadow rounded'>
                    <label className='text-base font-semibold text-dark'>{translate.user("profile.addNewBank")}</label>
                    <UserForm schema={accountSchema} defaultValue={accountDefaultValue}>
                        <BankAccountForm addForm={addForm} type={values[TypeBankAccountForm.NAME]}
                                         defaultValue={accountDefaultValue}/>
                    </UserForm>
                </div>
            </div>
        </div>
    );
};

export default UserFormWithAdditionalBankAccount;
