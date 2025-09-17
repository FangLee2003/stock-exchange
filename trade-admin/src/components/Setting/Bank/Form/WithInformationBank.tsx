import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {setting_bank_config} from "../setting_bank_config";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import useSettingBankApi from "@/hooks/useSettingBankApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {SelectField} from "@/Fields/SelectField";

const SettingBankFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = setting_bank_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update, remove} = useSettingBankApi();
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
            await router.push("/setting-bank")
        }
    }

    const handleUpdate = (payload: any) => handleConfirm(() => onConfirmUpdate(payload));
    const onConfirmRemove = async (payload:any) => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(payload, 'id')});
        });
        notify();
        if (status) {
            await router.push("/setting-bank")
        }
    }

    const handleRemove = (payload: any) => handleConfirm(() => onConfirmRemove(payload));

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
                                        label={"accountName"}
                                        name="bankAccount"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"accountNumber"}
                                        name="accountNumber"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"bankName"}
                                        name="bankName"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"bankAddress"}
                                        name="bankAddress"
                                    />
                                </div>
                            </div>
                            {/*<div className='mb-4'>*/}
                            {/*    <div className="mt-2">*/}
                            {/*        <InputField*/}
                            {/*            label={"type"}*/}
                            {/*            name="typeBankAccountAdmin"*/}
                            {/*        />*/}
                            {/*    </div>*/}
                            {/*</div>*/}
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
                            <div className={styles["bank-card-image"]}>
                                <div className="mt-2">
                                    <InputField
                                        label={"bankCardImage"}
                                        name="bankCardImage"
                                        type="file"
                                        accept="image/*"
                                        style={{display: 'none'}}
                                    />
                                    <label htmlFor={"bankCardImage"}
                                           className={styles["bank-card-image__input--file"]}>
                                        <p>{values?.["bankCardImageName"]}</p>
                                        <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                                    </label>
                                </div>
                                {
                                    values?.["bankCardImage"] &&
                                    <div className={styles["bank-card-image--container"]}>
                                        <ImagePlacerHolder value={values?.["bankCardImage"]}/>
                                    </div>
                                }
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Update
                            </Button>
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleRemove)}
                                    className={styles["button--reset"]}>
                                Delete
                            </Button>
                            {/*<Button isLoading={false} type={"submit"} className={styles["button--update"]}>*/}
                            {/*    Accept*/}
                            {/*</Button>*/}
                        </div>
                    </form>
                </div>
            </div>
        </div>

    )
        ;
};

export default SettingBankFormWithInformation;
