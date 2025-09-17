import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import useSettingCurrencyApi from "@/hooks/useSettingCurrencyApi";
import {setting_currency_config} from "@/components/Setting/Currency/setting_currency_config";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";

const SettingCurrencyFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = setting_currency_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update, remove} = useSettingCurrencyApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);

    const onConfirmUpdate = async (payload:any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/setting-currency")
        }
    }
    const handleUpdate = (payload: any) => handleConfirm(() => onConfirmUpdate(payload));

    const onConfirmRemove = async (payload:any) => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(payload, 'id')});
        });
        notify();
        if (status) {
            await router.push("/setting-currency")
        }
    }

    const handleRemove = (payload: any) => handleConfirm(() => onConfirmRemove(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleUpdate)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`information`)}</h2>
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
                                        label={"currency"}
                                        name="currency"
                                    />
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"amount"}
                                        name="amount"
                                        type={"number"}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"description"}
                                        name="description"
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
                                {translate.form("update")}
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    )
        ;
};

export default SettingCurrencyFormWithInformation;
