import React, {useEffect} from 'react';
import styles from "@/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import useAccountTransactionApi from "@/hooks/useAccountTransactionApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {SelectField} from "@/Fields/SelectField";
import isEmpty from "lodash.isempty";
import useKycApi from "@/hooks/useKycApi";

const AccountTransactionFormWithAddBonus = () => {
    const {translate, router, callApi} = useService();
    const {reset, handleSubmit, setValue, formState: {isSubmitting, errors}, values} = useFormService();

    const {getById} = useAccountTransactionApi()
    const {data} = getById.useQuery(router.query.transId, {skip: !router.query.transId});

    const tradingAccount = `${data?.transactionAccount} (${data?.email})`;

    const statusList = [
        {
            id: "DEDUCT",
            value: "DEDUCT"
        },
        {
            id: "ADD",
            value: "ADD"
        }
    ]

    const {getUserById} = useKycApi()
    const bankData = getUserById.useQuery(data?.userId, {skip: !data?.userId})?.data?.bankAccounts;
    const bankList = bankData?.map((item: any) => ({
        id: item?.accountNumber + " - " + item?.bankName + " - " + item?.accountName,
        value: item?.id
    }));

    const {addBonus} = useAccountTransactionApi();
    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return addBonus.initiate({...payload, transId: router.query.transId});
        });
        notify();
        if (status) {
            await router.push("/account-transaction")
        }
    }

    const handleAdd = (payload: any) => handleConfirm(() => onConfirm(payload));

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleAdd)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`bonusFunds`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"transId"}
                                        name="transId"
                                        value={tradingAccount}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField
                                        name={"bankAccountId"}
                                        label={"bankAccountId"}
                                        defaultValue={bankList && bankList[0]?.value}
                                    >
                                        {
                                            bankList?.map((item: any) => {
                                                return (
                                                    <option value={item.value}
                                                            key={item.id}>{item.id}</option>
                                                )
                                            })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"amount"}
                                        name="amount"
                                        type={`number`}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"currency"}
                                        name="currency"
                                        value={`USD`}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField
                                        name={"status"}
                                        label={"status"}
                                        defaultValue={statusList[0]?.value}
                                    >
                                        {
                                            statusList?.map((item: any) => {
                                                return (
                                                    <option value={item.value}
                                                            key={item.id}>{item.id}</option>
                                                )
                                            })}
                                    </SelectField>
                                </div>
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                {translate.form("save")}
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    );
};

export default AccountTransactionFormWithAddBonus;
