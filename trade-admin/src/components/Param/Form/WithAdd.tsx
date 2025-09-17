import React from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useParamApi from "@/hooks/useParamApi";

const ParamFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {add} = useParamApi();
    const onConfirm = async (item: any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate({...item});
        });
        notify();
        if (status) {
            await router.push("/param")
        }
    }
    const handleAdd = (payload: any) => handleConfirm(() => onConfirm(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`request`)}</h2>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        label="id"
                                        name="id"
                                        hidden={true}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label="tcmarketKey"
                                        name="tcmarketKey"
                                        hidden={true}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label="tcmarketValue"
                                        name="tcmarketValue"
                                        type={"number"}
                                        min={1}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"tcmarketDescription"}
                                        name="tcmarketDescription"
                                    />
                                </div>
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleAdd)}
                                    className={styles["button--update"]}>
                                {translate.form('add')}
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default ParamFormWithAdd;
