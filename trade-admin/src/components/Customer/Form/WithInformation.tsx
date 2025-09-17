import React from 'react';
import styles from "src/components/Verify/Kyc/User.module.scss";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {InputField} from "@/Fields/InputField";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";

const CustomerFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {reset, values, handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    return (
        <div className={styles["user-information"]}>
            <h2>{translate.user("profile.basicInformation")}</h2>
            <div className={"col-span-2"}>
                <div className={styles["identify-image--container"]}>
                    <ImagePlacerHolder value={values?.["linkAvatar"] ? values?.["linkAvatar"]:'/avatar.jpg'}/>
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
                        label={"country"}
                        name="country"
                        placeholder={"Viet Nam"}
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        label={"city"}
                        name="city"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        label={"district"}
                        name="district"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        label={"address"}
                        name="address"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        label={"identifyName"}
                        name="identifyName"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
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
                        label={"issueDate"}
                        name="issueDate"
                        placeholder="dd-mm-yyyy"
                    />

                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        label={"issuePlace"}
                        name="issuePlace"
                    />
                </div>
            </div>
            <h2>{translate.user("profile.citizenIdentityCard")}</h2>
            <div className={styles["identify-image"]}>
                <div>
                    <InputField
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
                        name="createdDate"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={true}
                        label={"updatedDate"}
                        name="updatedDate"
                    />
                </div>
            </div>
        </div>
    );
};

export default CustomerFormWithInformation;
