import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useOrderApi from "@/hooks/useOrderApi";
import {order_config} from "@/components/Order/order.config";

const OrderFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = order_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, updateTransaction, close} = useOrderApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data?.id, ...data})
        }
    }, [data]);
    const onConfirmUpdate = async (payload: any) => {
        // Handle the confirmation action
        let {notify, status} = await callApi(() => {
            return updateTransaction.initiate({...payload})
        });
        notify();
        if (status) {
            await router.back();
        }
        // toast.success('Action confirmed');
    }
    const onConfirmClose = async (payload: any) => {
        // Handle the confirmation action
        let {notify, status} = await callApi(() => {
            return close.initiate({id: get(payload, 'id')})
        });
        notify();
        if (status) {
            await router.back();
        }
        // toast.success('Action confirmed');
    }
    const handleUpdate = (payload: any) => handleConfirm(() => onConfirmUpdate(payload));

    const handleClose = (payload: any) => handleConfirm(() => onConfirmClose(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`detail`)}</h2>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label="id"
                                        name="id"
                                    />
                                </div>
                            </div>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label="transAcctId"
                                        name="transAcctId"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"symbol"}
                                        name="symbol"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"volume"}
                                        name="volume"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"side"}
                                        name="side"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"openPrice"}
                                        name={`openPrice`}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"currentPrice"}
                                        name="currentPrice"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"stopLoss"}
                                        name="stopLoss"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"takeProfit"}
                                        name="takeProfit"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"swap"}
                                        name="swap"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"commission"}
                                        name="commission"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"profit"}
                                        name="profit"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"activationPrice"}
                                        name="activationPrice"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"openTime"}
                                        name="openTime"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"closeTime"}
                                        name="closeTime"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"reason"}
                                        name="reason"
                                    />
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
                            {values?.["updated"] &&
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
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleUpdate)}
                                    className={styles["button--update"]}>
                                Update
                            </Button>
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleClose)}
                                    className={styles["button--reset"]}>
                                Close
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    );
};

export default OrderFormWithInformation;
