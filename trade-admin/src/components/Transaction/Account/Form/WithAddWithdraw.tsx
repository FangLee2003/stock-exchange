import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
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
import useFinanceApi from "@/hooks/useFinanceApi";
import useKycApi from "@/hooks/useKycApi";

const AccountTransactionFormWithAddWithdraw = () => {
    const {translate, router, callApi} = useService();
    const {reset, handleSubmit, setValue, formState: {isSubmitting, errors}, values} = useFormService();

    const {getById} = useAccountTransactionApi()
    const {data} = getById.useQuery(router.query.transId, {skip: !router.query.transId});

    const tradingAccount = `${data?.transactionAccount} (${data?.email})`;

    const {getUserById} = useKycApi()
    const bankData = getUserById.useQuery(data?.userId, {skip: !data?.userId})?.data?.bankAccounts;

    const bankList = bankData?.map((item: any) => ({
        id: item?.accountNumber + " - " + item?.bankName + " - " + item?.accountName,
        value: item?.id
    }));

    const {addWithdraw} = useFinanceApi();
    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return addWithdraw.initiate({...payload, transId: router.query.transId, currency: "USD"});
        });
        notify();
        if (status) {
            await router.push("/finance/withdraw")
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
                            <h2>{translate.form(`withdrawFunds`)}</h2>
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

export default AccountTransactionFormWithAddWithdraw;
