import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {isEmpty} from "@firebase/util";
import useSettingCurrencyApi from "@/hooks/useSettingCurrencyApi";
import {setting_currency_config} from "@/components/Setting/Currency/setting_currency_config";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";

const SettingCurrencyFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = setting_currency_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, add} = useSettingCurrencyApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data});
        }
    }, [data]);

    const onConfirm = async (payload:any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/setting-currency")
        }
    }

    const handleAdd = (payload: any) => handleConfirm(() => onConfirm(payload));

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
                                        disabled={true}
                                        label={"currency"}
                                        name="currency"
                                        value={"USD"}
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
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Save
                            </Button>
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

export default SettingCurrencyFormWithAdd;
