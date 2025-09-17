import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {setting_bank_config} from "../setting_bank_config";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import useSettingBankApi from "@/hooks/useSettingBankApi";
import {isEmpty} from "@firebase/util";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {SelectField} from "@/Fields/SelectField";

const SettingBankFormWithAddUsdt = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = setting_bank_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, addUsdt} = useSettingBankApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);

    const onConfirm = async (payload:any) => {
        let {notify, status} = await callApi(() => {
            return addUsdt.initiate({...payload, type: "USDT"});
        });
        notify();
        if (status) {
            await router.push("/setting-bank")
        }
    }

    const handleAdd = (payload: any) => handleConfirm(() => onConfirm(payload));

    const statusList = [
        {
            id: "No",
            value: "0",
        },
        {
            id: "Yes",
            value: " 1",
        },
    ]
    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleAdd)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`add`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"digitalCurrency"}
                                        name="digitalCurrency"
                                    />
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"addressDigitalCurrency"}
                                        name="addressDigitalCurrency"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField
                                        label={"primaryAccount"}
                                        name="primaryAccount">
                                        {statusList.map((item: any) => {
                                            return (
                                                <option value={item.value}
                                                        key={item.id}>{item.id}</option>
                                            )
                                        })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className={styles["bank-card-image"]}>
                                <div className="mt-2">
                                    <label  className={"text-sm font-medium mt-2"}>{translate.form("bankCardImage")}</label>
                                    <label htmlFor={"qrCodeDigitalCurrency"}
                                           className={styles["bank-card-image__input--file"]}>
                                        {/*<p>{values?.["qrCodeDigitalCurrencyName"]}</p>*/}
                                        <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                                    </label>
                                    <InputField
                                        // label={"qrCodeDigitalCurrency"}
                                        name="qrCodeDigitalCurrency"
                                        type="file"
                                        accept="image/*"
                                        style={{display: 'none'}}
                                    />
                                </div>
                                {
                                    values?.["qrCodeDigitalCurrency"] &&
                                    <div className={styles["bank-card-image--container"]}>
                                        <ImagePlacerHolder value={values?.["qrCodeDigitalCurrency"]}/>
                                    </div>
                                }
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Save
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    );
};

export default SettingBankFormWithAddUsdt;