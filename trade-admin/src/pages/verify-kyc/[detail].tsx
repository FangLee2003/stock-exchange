import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import UserFormWithInformation from "@/components/Verify/Kyc/Form/WithInformation";
import styles from "@/components/Verify/Kyc/User.module.scss";
import useService from "@/hooks/useService";
import ProfileTabs from "@/components/Verify/Kyc/Tabs";
import {profile_config} from "@/components/Verify/Kyc/user.config";
import UserFormWithAdditionalBankAccount from "@/components/Verify/Kyc/Form/WithAddtionalBankAccount";
import {FormProvider, useForm} from "react-hook-form";
import AccountTransactionTable from "@/components/Transaction/Account/AccountTransactionTable";

const Detail: INextPageWithLayout = () => {
    const {translate, router} = useService();
    const {tabs_verify_kyc, defaultValue, fields_reset} = profile_config;
    const methods = useForm<any>({
        defaultValues: {},
    });
    return (
        <Layout>
            <FormProvider {...methods}>
                <div className={styles.profile}>
                    <div>
                        <div className={styles.box}>
                            <h1>{translate.user("profile.title")}</h1>
                            <form>
                                <ProfileTabs tab_titles={tabs_verify_kyc}>
                                    <UserFormWithInformation/>
                                    <UserFormWithAdditionalBankAccount/>
                                    <AccountTransactionTable/>
                                </ProfileTabs>
                            </form>
                        </div>
                    </div>
                </div>
            </FormProvider>
        </Layout>
    );
};

export default withAuthSync(Detail);