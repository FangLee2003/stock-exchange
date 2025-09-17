import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import {master_config} from "@/components/Verify/Master/master_config";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import useMasterApi from "@/hooks/useMasterApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";

const MasterFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = master_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update} = useMasterApi()
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);

    const onConfirmAccept = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({id: get(payload, 'id'), choice: "approve"});
        });
        notify();
        if (status) {
            await router.push("/master")
        }
    }

    const handleAccept = (payload: any) => handleConfirm(() => onConfirmAccept(payload));

    const onConfirmReject = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({id: get(payload, 'id'), choice: "cancel"});
        });
        notify();
        if (status) {
            await router.push("/master")
        }
    }

    const handleReject = (payload: any) => handleConfirm(() => onConfirmReject(payload));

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
                                        label={"user"}
                                        name="user"
                                    />
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"name"}
                                        name="name"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"email"}
                                        name="email"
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
                                        label={"type"}
                                        name="requestMaster"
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
                            <div className={styles["bank-card-image"]}>
                                <div className='mt-2'>
                                    <InputField
                                        label={"linkAvatar"}
                                        name="linkAvatar"
                                        type="file"
                                        accept="image/*"
                                        style={{display: 'none'}}
                                        disabled={true}
                                    />
                                    <label htmlFor={"imageTransfer"}
                                           className={styles["bank-card-image__input--file"]}>
                                        {/*<p>{values?.["imageTransfer"]}</p>*/}
                                        <p></p>
                                        <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                                    </label>
                                </div>
                                {
                                    values?.["linkAvatar"] &&
                                    <div className={styles["bank-card--container"]}>
                                        <ImagePlacerHolder value={values?.["linkAvatar"]}/>
                                    </div>
                                }
                            </div>
                        </div>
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

export default MasterFormWithInformation;