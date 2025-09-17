import React from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import useGroupTransactionApi from "@/hooks/useGroupTransactionApi";
import {SelectField} from "@/Fields/SelectField";
import {generateRandomString, handleConfirm} from "@/utils/help";
import {onCancel} from "@/utils/notify";
import {listTypeAccount} from "@/config/constants";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";

const GroupTransactionFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {handleSubmit, formState: {isSubmitting}, reset, values} = useFormService();
    const {add} = useGroupTransactionApi();

    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/group-transaction")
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
                                        label={"groupName"}
                                        name="groupName"
                                    />
                                    {/*<SelectGroupTransaction name={"groupName"} label={"groupName"} />*/}
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"initialDeposit"}
                                        name="initialDeposit"
                                        type={"number"}
                                        min={0}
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
                                    <SelectField name={"type"} label={"type"}
                                                 defaultValue={listTypeAccount[0].value}>
                                        {listTypeAccount.map((item: any) => {
                                            return (
                                                <option value={item.value}
                                                        key={item.id}>{item.id}
                                                </option>
                                            )
                                        })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className={styles["bank-card-image"]}>
                                <div className="mt-2">
                                    <label  className={"text-sm font-medium mt-2"}>{translate.form("icon")}</label>
                                    <label htmlFor={"icon"}
                                           className={styles["bank-card-image__input--file"]}>
                                        {/*<p>{values?.["bankCardImageName"]}</p>*/}
                                        <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                                    </label>
                                    <InputField
                                        // label={"bankCardImage"}
                                        name="icon"
                                        type="file"
                                        accept="image/*"
                                        style={{display: 'none'}}
                                    />
                                </div>
                                {
                                    values?.["icon"] &&
                                    <div className={styles["bank-card-image--container"]}>
                                        <ImagePlacerHolder value={values?.["icon"]}/>
                                    </div>
                                }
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

export default GroupTransactionFormWithAdd;
