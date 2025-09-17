import React, {useEffect} from 'react';
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import styles from "../User.module.scss"
import {isEmpty} from "@firebase/util";
import Button from "@/UI/Button";
import get from "lodash.get";
import useKycApi from "@/hooks/useKycApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString} from "@/utils/help";
import {TextAreaField} from "@/Fields/TextAreaField";
import {onCancel} from "@/utils/notify";

const UserFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {reset, handleSubmit, values = {}} = useFormService();
    const {getUserById, update, reject} = useKycApi();
    const {data} = getUserById.useQuery(router.query.detail, {skip: !router.query.detail});

    const onConfirmAccept = async () => {
        let {notify, status} = await callApi(() => {
            return update.initiate({userProfileId: get(values, 'userProfile.id')});
        });
        notify();
        if (status) {
            await router.push("/verify-kyc");
        }
        ;
        toast.dismiss();
    };
    const onConfirmReject = async (payload: any) => {
        if (payload.reason !== "") {
            let {notify, status} = await callApi(() => {
                return reject.initiate({userProfileId: get(values, 'userProfile.id'), reason: payload.reason});
            });
            notify();
            if (status) {
                await router.push("/verify-kyc")
            }
            toast.dismiss();
        }
        toast.warning(translate.notify("reasonMessage"))
    }
    const handleAccept = async (item: any) => {
        toast(
            <ConfirmToast
                message={translate.notify("confirmMessage")}
                onConfirm={onConfirmAccept}
                onCancel={onCancel(translate)}
            />,
            {
                autoClose: false,
                position: toast.POSITION.TOP_CENTER,
                toastId: generateRandomString(5)
            });
    }
    const handleReject = async (item: any) => {
        toast(
            <ConfirmToast
                message={translate.notify("confirmMessage")}
                onConfirm={onConfirmReject}
                onCancel={onCancel}
            >
                <TextAreaField
                    rows={3}
                    className={"focus:outline-none w-full border border-dark rounded-sm px-2 h-[100px]"}
                    name="reason"
                />
            </ConfirmToast>,
            {
                autoClose: false,
                closeOnClick: false,
                position: toast.POSITION.TOP_CENTER,
                toastId: generateRandomString(5)
            });
    }
    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data?.userProfile, ...data})
        }
    }, [data]);
    return (
        <div className={styles["user-information"]}>
            <h2>{translate.user("profile.basicInformation")}</h2>
            <div className={"col-span-2"}>
                <div className={styles["identify-image--container"]}>
                    <ImagePlacerHolder value={values?.["linkAvatar"] ? values?.["linkAvatar"] : '/avatar.jpg'}/>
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
                        label="phone"
                        name="phoneNumber"
                        type={"number"}
                        min={1}
                    />
                </div>
            </div>

            <h2>{translate.user("profile.individualInformation")}</h2>

            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"country"}
                        name="country"
                        placeholder={"Viet Nam"}
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"city"}
                        name="city"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"district"}
                        name="district"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"address"}
                        name="address"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"identifyName"}
                        name="identifyName"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"identifyNumber"}
                        name="identifyNumber"
                        type={"number"}
                        min={1}
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"issueDate"}
                        name="issueDate"
                        placeholder="dd-mm-yyyy"
                    />

                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"issuePlace"}
                        name="issuePlace"
                    />
                </div>
            </div>
            <h2>{translate.user("profile.citizenIdentityCard")}</h2>
            <div className={styles["identify-image"]}>
                <div>
                    <InputField
                        disabled={true}
                        label={"frontIdentityImage"}
                        type="file"
                        name="frontIdentityImage"
                        accept="image/*"
                        style={{display: 'none'}}
                    />
                    <label htmlFor="frontIdentityImage"
                           className={styles["identify-image__input--file"]}>
                        <p>{values?.["frontIdentityImageName"]}</p>
                        <div><i
                            className="bi bi-cloud-arrow-up-fill"></i></div>
                    </label>
                </div>
                {values?.["frontIdentityImage"]
                    && <div className={styles["identify-image--container"]}>
                        <ImagePlacerHolder value={values?.["frontIdentityImage"]}/>
                    </div>
                }

            </div>

            <div className={styles["identify-image"]}>
                <div>
                    <InputField
                        disabled={true}
                        label={"behideIdentityImage"}
                        name="behideIdentityImage"
                        type="file"
                        accept="image/*"
                        style={{display: 'none'}}
                    />
                    <label htmlFor={"behideIdentityImage"}
                           className={styles["identify-image__input--file"]}>
                        <p>{values?.["behideIdentityImageName"]}</p>
                        <div><i className="bi bi-cloud-arrow-up-fill"></i></div>
                    </label>
                </div>
                {
                    values?.["behideIdentityImage"] && <div className={styles["identify-image--container"]}>
                        <ImagePlacerHolder value={values?.["behideIdentityImage"]}/>
                    </div>
                }
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"createdDate"}
                        name="userProfile.createdDate"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"updatedDate"}
                        name="userProfile.updatedDate"
                    />
                </div>
            </div>
            <div className={"max_sm:flex justify-center h-12"}>
                <Button isLoading={false} onClick={handleAccept} type={"button"}
                        className={styles["button--update"]}>
                    Verify
                </Button>
                <Button isLoading={false} onClick={handleReject} type={"button"}
                        className={styles["button--reset"]}>
                    Reject
                </Button>
            </div>
        </div>
    );
};

export default UserFormWithInformation;
