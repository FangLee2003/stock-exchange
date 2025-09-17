import useService from "@/hooks/useService";
import React, {useRef} from "react";
import {profile_config} from "@/components/Verify/Kyc/user.config";
import styles from "@/components/Verify/Kyc/User.module.scss";
import ProfileTabs from "@/components/Verify/Kyc/Tabs";
import GroupSymbolFormWithInformation from "@/components/Verify/GroupSymbol/Form/WithInformation";
import CommonForm from "@/components/CommonForm";
import * as yup from "yup";
import VerifySymbolTable from "@/components/Verify/Symbol/VerifySymbolTable";

const GroupSymbolDetail = () => {
    const {translate, router, callApi} = useService();
    const refTab = useRef();
    const {tabs_group_symbol, defaultValue, fields_reset} = profile_config;

    const schema = yup.object().shape({
        groupSymbol: yup
            .string()
            .required(translate.validate("required")),
        description: yup
            .string()
            .required(translate.validate("required")),
        spreadMin: yup
            .string()
            .required(translate.validate("required")),
        spreadMax: yup
            .string()
            .required(translate.validate("required")),
    });

    return (
        <div className={styles.profile}>
            <div>
                <div className={styles.box}>
                    <div>
                        <ProfileTabs tab_titles={tabs_group_symbol} ref={refTab}>
                            <CommonForm schema={schema} defaultValue={{}}>
                                <GroupSymbolFormWithInformation/>
                            </CommonForm>
                            <VerifySymbolTable type={"grouped"}/>
                        </ProfileTabs>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default GroupSymbolDetail;
