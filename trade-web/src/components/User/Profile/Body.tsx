import React, {useEffect, useMemo, useRef} from 'react';
import styles from "@/components/User/User.module.scss";
import ShowBox from "@/components/User/Profile/ShowBox";
import ProfileTabs from "@/components/User/Profile/Tabs";
import UserFormWithInformation from "@/components/User/Form/WithInformation";
import UserFormWithAdditionalBankAccount from "@/components/User/Form/WithAddtionalBankAccount";
import Button from "@/UI/Button";
import {profile_config} from "@/components/User/user.config";
import useGetStore from "@/hooks/useGetStore";
import {selectUserProfile} from "@/services/reducers/userReducer";
import useUserApi from "@/hooks/useUserApi";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {cloneObject} from "@/utils/help";
import {isEmpty} from "@firebase/util";
import {toast} from "react-toastify";
import omit from "lodash.omit";

const UserBodyProfile = () => {
    const {tabs_verify_kyc, defaultValue, fields_reset} = profile_config;
    const userProfile: any = useGetStore(selectUserProfile);
    const hasEditProfile = useMemo(()=>!userProfile?.verifyIdentity || ["REJECT"].includes(userProfile?.verifyIdentity),[userProfile]);
    const refTab = useRef();
    const {updateProfile, getProfile, token} = useUserApi();
    const {callApi, translate} = useService();

    const {
        handleSubmit, reset, setValue,values, resetField,trigger, formState: {isSubmitting,errors}
    } = useFormService();

    async function handleUpdateSubmit(payload: any) {
        const {notify} = await callApi(() => {
            return updateProfile.initiate({
                ...payload,
            })
        });
        toast.info(translate.notify("sentKYC"));
    }

    const changeTabUser = (e:any)=>{
        e.preventDefault();
        trigger();
        // @ts-ignore
        refTab.current.activeTab({id:"userInformation"});
        toast.warning(translate.notify("checkInformation"));
    }

    const changeTabAccount = (e:any)=>{
        e.preventDefault();
        trigger();
        // @ts-ignore
        refTab.current.activeTab({id:"accountInformation"});
        toast.warning(translate.notify("checkAccount"));
    }

    const isUser = useMemo(()=>{
        const check = Object.values(omit(values,['bankAccountLists','usdtAccountLists','phone'])).findIndex((item:any)=>isEmpty(item));
        return check>-1;
    },[values]);
    const isAccount = useMemo(()=>{
        const {bankAccountLists, usdtAccountLists} = cloneObject(values);
        const check = isEmpty(bankAccountLists) && isEmpty(usdtAccountLists);
        return check;
    },[values])

    function onReset() {
        Object.keys(fields_reset).forEach((item: any) => setValue(item, ""))
    }

    useEffect(() => {
        reset({...defaultValue, ...userProfile});
    }, [userProfile]);

    return (
        <div className={styles.box}>
            <ShowBox title={<h1>{translate.user("profile.title")}</h1>} isShow={true}>
                <form onSubmit={isUser ? changeTabUser : (isAccount ? changeTabAccount  :handleSubmit(handleUpdateSubmit))} className={"pt-3"}>
                    <ProfileTabs tab_titles={tabs_verify_kyc} ref={refTab}>
                        <UserFormWithInformation/>
                        <UserFormWithAdditionalBankAccount/>
                    </ProfileTabs>
                    <div className={"max_sm:flex justify-center h-12"}>
                        <Button disabled={!hasEditProfile} isLoading={isSubmitting} type={"submit"} className={styles["button--update"]}>
                            {translate.user((userProfile?.verifyIdentity === "PENDING" || !userProfile?.verifyIdentity) ? "profile.sendEvaluate" : "profile.update")}
                        </Button>
                        <Button disabled={!hasEditProfile} isLoading={isSubmitting} type={"button"} onClick={onReset}
                                className={styles["button--reset"]}>
                            {translate.user("profile.reset")}
                        </Button>
                    </div>
                </form>
            </ShowBox>
        </div>
    );
};

export default UserBodyProfile;
