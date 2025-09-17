import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import {finance_config} from "@/components/Verify/Finance/finance.config";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import useFinanceApi from "@/hooks/useFinanceApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm, showCurrency} from "@/utils/help";
import {TransactionType} from "@/utils/types/enums";
import {onCancel} from "@/utils/notify";

const FinanceFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = finance_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update} = useFinanceApi();
    const {data} = getById.useQuery(router.query.detail,{skip:!router.query.detail});

    const onConfirmAccept = async (item: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({transactionCode: get(item, 'transactionCode'), type: "approve"});
        });
        notify();
        if (status) {
            await router.back();
        }
    }

    const onConfirmReject = async (item: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({transactionCode: get(item, 'transactionCode'), type: "reject"});
        });
        notify();
        if (status) {
            await router.back();
        }
    };

    const handleAccept = (payload: any) => handleConfirm(() => onConfirmAccept(payload));

    const handleReject = (payload: any) => handleConfirm(() => onConfirmReject(payload));

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({ ...data})
        }
    }, [data]);
    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form>
                        <div className={styles["user-information"]}>
                            <h2>{translate.user(`finance.${values?.["transactionType"]?.toLowerCase()}Request`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"transactionCode"}
                                        name="transactionCode"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"transactionAccount"}
                                        name="transactionAccount"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"status"}
                                        name="status"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        value={`${showCurrency(values["amount"],"$")}`}
                                        label={"amount"}
                                        name={`amount`}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        value={`${showCurrency(values["exchangeAmount"])}`}
                                        label={"exchangeAmount"}
                                        name="exchangeAmount"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"exchangeRate"}
                                        name="exchangeRate"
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
                            {values["transactionType"] !== TransactionType.WITHDRAW && (
                                <div className={styles["bank-card-image"]}>
                                    <div className={`mt-2`}>
                                        <InputField
                                            disabled={true}
                                            label={"imageTransfer"}
                                            name="imageTransfer"
                                            type="file"
                                            accept="image/*"
                                            style={{display: 'none'}}
                                        />
                                        <label htmlFor={"imageTransfer"}
                                               className={styles["bank-card-image__input--file"]}>
                                            {/*<p>{values?.["imageTransfer"]}</p>*/}
                                            <p></p>
                                            <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                                        </label>
                                    </div>
                                    {
                                        values?.["imageTransfer"] &&
                                        <div className={`${styles["identify-image--container"]} mt-2`}>
                                            <ImagePlacerHolder value={values?.["imageTransfer"]}/>
                                        </div>
                                    }
                                </div>
                            )}
                        </div>
                        {values["transactionType"] !== TransactionType.DEPOSIT && (
                            values?.["type"] === 'BANK' ?
                                <div className={styles["user-information"]}>
                                    <h2 className={`capitalize`}>{`${values?.["type"]?.toLowerCase()} Information`}</h2>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={values["accountName"]}
                                                label="accountName"
                                                name={"accountName"}
                                            />
                                        </div>
                                    </div>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={values["bankName"]}
                                                label="bankName"
                                                name={"bankName"}
                                            />
                                        </div>
                                    </div>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={values["accountNumber"]}
                                                label="accountNumber"
                                                name={"accountNumber"}
                                            />
                                        </div>
                                    </div>
                                </div> :
                                <div className={styles["user-information"]}>
                                    <h2 className={`capitalize`}>{`${values?.["type"]?.toLowerCase()} Information`}</h2>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={values["addressDigitalCurrency"]}
                                                label="addressDigitalCurrency"
                                                name="addressDigitalCurrency"
                                            />
                                        </div>
                                    </div>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={values["networkDigitalCurrency"]}
                                                label="networkDigitalCurrency"
                                                name="networkDigitalCurrency"
                                            />
                                        </div>
                                    </div>
                                    <div className='mb-4'>
                                        <div className="mt-2">
                                            <InputField
                                                disabled={true}
                                                value={""}
                                                label="qrCodeDigital"
                                                name="qrCodeDigital"
                                            />
                                        </div>
                                        {
                                            values["qrCodeDigital"] &&
                                            <div className={`${styles["identify-image--container"]} mt-2`}>
                                                <ImagePlacerHolder value={values["qrCodeDigital"]}/>
                                            </div>
                                        }
                                    </div>
                                </div>
                        )                        }
                        <div className={"max_sm:flex justify-center h-12"}>
                            {values?.["status"] !== 'REJECT' && <>
                                <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleAccept)}
                                        className={styles["button--update"]}>
                                    Accept
                                </Button>
                                <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleReject)}
                                        className={styles["button--reset"]}>
                                    Reject
                                </Button>
                            </>}
                            {/*<Button isLoading={false} type={"submit"} className={styles["button--update"]}>*/}
                            {/*    Accept*/}
                            {/*</Button>*/}
                        </div>
                    </form>
                </div>
            </div>
        </div>

    );
};

export default FinanceFormWithInformation;
