import React from 'react';
import * as yup from "yup";
import UserForm from "@/components/User/Form/UserForm";
import UserProfileTop from "@/components/User/Profile/Top";
import {profile_config} from "@/components/User/user.config";
import useGetStore from "@/hooks/useGetStore";
import useService from "@/hooks/useService";
import styles from "../User.module.scss";
import {selectUserBasic} from "@/services/reducers/userReducer";
import {TypeBankAccountForm, TypeProfileTab} from "@/types/enums";
import withAuthSync from "@/components/Auth/withAuthSync";
import UserBodyProfile from "@/components/User/Profile/Body";
import isEmpty from "lodash.isempty";

const UserProfile = () => {
    const {defaultValue} = profile_config;
    const {translate} = useService();
    const basicInformationSchema = yup.object().shape({
        name: yup.string().max(50,translate.validate("format.max", {length: 50})).required(translate.validate("required")),
        phoneNumber: yup.string().nullable()
    }).when((values:any, schema, options)=>{
        if(!isEmpty(values[0]["phoneNumber"])){
            return schema.shape({
                name: yup.string().max(50,translate.validate("format.max", {length: 50})).required(translate.validate("required")),
                phoneNumber:yup.string().max(20, translate.validate("format.max", { length: 20 })).matches(/^\d{10,}$/, translate.validate("format.phone"))
            })
        }else{
            return schema.shape({
                name: yup.string().max(50,translate.validate("format.max", {length: 50})).required(translate.validate("required")),
                phoneNumber: yup.string().nullable()
            })
        }
    });
    const userInformationSchema = yup.object().shape({
        // name: yup.string().required(translate.validate("required")),
        // phone: yup.string().matches(/^\d{10,}$/, translate.validate("format.phone")).required(translate.validate("required")),
        country: yup.string().max(100,translate.validate("format.max", {length: 100})).required(translate.validate("required")),
        city: yup.string().max(100,translate.validate("format.max", {length: 100})).required(translate.validate("required")),
        district: yup.string().max(100,translate.validate("format.max", {length: 100})).required(translate.validate("required")),
        address: yup.string().max(255,translate.validate("format.max", {length: 255})).required(translate.validate("required")),
        issuePlace: yup.string().max(255,translate.validate("format.max", {length: 255})).required(translate.validate("required")),
        issueDate: yup.string().max(30,translate.validate("format.max", {length: 30})).matches(/^(0[1-9]|[12]\d|3[01])-(0[1-9]|1[0-2])-\d{4}$/, translate.validate("format.check", {field: translate.form("issueDate")})).required(translate.validate("required")),
        frontIdentityImage: yup.string().url().required(translate.validate("required")),
        behideIdentityImage: yup.string().url().required(translate.validate("required")),
        identifyName: yup.string().max(100,translate.validate("format.max", {length: 100})).required(translate.validate("required")),
        identifyNumber: yup.string().max(50,translate.validate("format.max", {length: 50})).required(translate.validate("required")),
        typeProfileTab: yup.string().oneOf([TypeProfileTab.USER_INFORMATION, TypeProfileTab.ACCOUNT_INFORMATION]),
        typeBankAccountForm: yup.string().oneOf([TypeBankAccountForm.BANK, TypeBankAccountForm.USDT]),
    });
    const user = useGetStore(selectUserBasic);

    return (
        <div className={styles.profile}>
            <div>
                <UserForm schema={basicInformationSchema} defaultValue={user}>
                    <UserProfileTop/>
                </UserForm>
                <UserForm schema={userInformationSchema} defaultValue={defaultValue}>
                    <UserBodyProfile/>
                </UserForm>
            </div>
        </div>
    );
};

export default withAuthSync(UserProfile);
