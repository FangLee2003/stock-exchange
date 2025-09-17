import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import useAccountTransactionApi from "@/hooks/useAccountTransactionApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import SelectLeverageCode from "@/components/Transaction/Section/SelectLeverageCode";
import SelectRequestMaster from "@/components/Transaction/Section/SelectRequestMaster";

const AccountTransactionFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update, remove} = useAccountTransactionApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);
    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({transTranId: get(payload, "id"), ...payload});
        });
        notify();
        if (status) {
            await router.push("/account-transaction")
        }
    }

    const handleUpdate = (payload: any) => handleConfirm(() => onConfirm(payload));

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
                    <form onSubmit={handleSubmit(handleUpdate)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`transactionAccount`)}</h2>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label="id"
                                        name="id"
                                        hidden={true}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label="transactionAccount"
                                        name="transactionAccount"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"balance"}
                                        name="balance"
                                        type="number"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"currency"}
                                        name="currency"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectLeverageCode name={"leverageCode"} label={"leverageCode"}/>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectRequestMaster/>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"created"}
                                        name="createdDate"
                                    />
                                </div>
                            </div>
                            {
                                values?.["updatedDate"] &&
                                <div className='mb-4'>
                                    <div className="mt-2">
                                        <InputField
                                            disabled={true}
                                            label={"updated"}
                                            name="updatedDate"
                                        />
                                    </div>
                                </div>
                            }
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Update
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    )
        ;
};

export default AccountTransactionFormWithInformation;
