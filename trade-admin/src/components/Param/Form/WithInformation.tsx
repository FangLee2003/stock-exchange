import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import {param_config} from "../param_config";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useParamApi from "@/hooks/useParamApi";

const ParamFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = param_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, getKeyValue, update} = useParamApi()
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    const param = getKeyValue.useQuery({}, {skip: !router.query.detail})?.data

    const onConfirm = async (item: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({...item});
        });
        notify();
        if (status) {
            await router.push("/param")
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
                    <form>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`request`)}</h2>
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
                                        hidden={true}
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
                            {values?.["status"] !== 'REJECT' && <>
                                <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleUpdate)}
                                        className={styles["button--update"]}>
                                    Update
                                </Button>
                            </>}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default ParamFormWithInformation;
