import React, {useMemo} from 'react';
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import styles from "../User.module.scss"
import useGetStore from "@/hooks/useGetStore";
import {selectUserProfile} from "@/services/reducers/userReducer";

const UserFormWithInformation = () => {
    const {values} = useFormService();
    const {translate} = useService();
    const userProfile: any = useGetStore(selectUserProfile);
    const hasEditProfile = useMemo(()=>!userProfile?.verifyIdentity || ["REJECT"].includes(userProfile?.verifyIdentity),[userProfile]);

    return (
        <div className={styles["user-information"]}>
            {/*<h2>{translate.user("profile.basicInformation")}</h2>*/}
            {/*<div className='mb-4'>*/}
            {/*    <div className="mt-2">*/}
            {/*        <InputField*/}
            {/*            label={"name"}*/}
            {/*            name="name"*/}
            {/*        />*/}
            {/*    </div>*/}
            {/*</div>*/}
            {/*<div className='mb-4'>*/}
            {/*    <div className="mt-2">*/}
            {/*        <InputField*/}
            {/*            label="phone"*/}
            {/*            name="phone"*/}
            {/*            type={"number"}*/}
            {/*            min={0}*/}
            {/*        />*/}
            {/*    </div>*/}
            {/*</div>*/}

            <h2>{translate.user("profile.individualInformation")}</h2>

            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"country"}
                        name="country"
                        placeholder={"Viet Nam"}
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"city"}
                        name="city"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"district"}
                        name="district"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"address"}
                        name="address"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"identifyName"}
                        name="identifyName"
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"identifyNumber"}
                        name="identifyNumber"
                        type={"number"}
                        min={0}
                    />
                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"issueDate"}
                        name="issueDate"
                        placeholder="dd-mm-yyyy"
                    />

                </div>
            </div>
            <div className='mb-4'>
                <div className="mt-2">
                    <InputField
                        disabled={!hasEditProfile}
                        label={"issuePlace"}
                        name="issuePlace"
                    />
                </div>
            </div>
            <h2>{translate.user("profile.citizenIdentityCard")}</h2>
            <div className={styles["identify-image"]}>
                <div>
                    <InputField
                        disabled={!hasEditProfile}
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
                        disabled={!hasEditProfile}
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
        </div>
    );
};

export default UserFormWithInformation;
