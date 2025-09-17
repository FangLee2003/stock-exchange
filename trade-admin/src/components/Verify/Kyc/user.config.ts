import {TypeBankAccountForm, TypeProfileTab} from "@/utils/types/enums";

export const profile_config = {
    tabs_verify_kyc: [
        {
            id: "userInformation",
            key: "user.profile.userInformation"
        },
        {
            id: "accountInformation",
            key: "user.profile.accountInformation"
        },
        {
            id: "accountTransaction",
            key: "user.profile.accountTransaction"
        }
    ],
    tabs_customer: [
        {
            id: "userInformation",
            key: "user.profile.userInformation"
        },
        {
            id: "accountInformation",
            key: "user.profile.accountInformation"
        },
        {
            id: "accountTransaction",
            key: "user.profile.accountTransaction"
        }
    ],
    tabs_group_symbol:[
        {
            id: "groupSymbolInformation",
            key: "group_symbol.groupSymbolInformation"
        },
        {
            id: "symbolInformation",
            key: "group_symbol.symbolInformation"
        }
    ],
    defaultValue: {
        name: "",
        phone: "",
        country: "",
        city: "",
        district: "",
        address: "",
        identifyName: "",
        identifyNumber: "",
        issuePlace: "",
        issueDate: "",
        frontIdentityImage: "",
        behideIdentityImage: "",
        bankAccountLists: [],
        usdtAccountLists: [],
        [TypeProfileTab.NAME]: TypeProfileTab.USER_INFORMATION,
        [TypeBankAccountForm.NAME]: TypeBankAccountForm.BANK,
    },
    fields_reset: {
        name: "",
        phone: "",
        country: "",
        city: "",
        district: "",
        address: "",
        identifyName: "",
        identifyNumber: "",
        issuePlace: "",
        issueDate: "",
    },
    bankAccountDefaultValue: {
        bankName: "",
        accountName: "",
        accountNumber: "",
        confirmAccountNumber: ""
    },
    usdtAccountDefaultValue: {
        addressDigitalCurrency: "",
        networkDigitalCurrency: "",
        qrCodeDigital: ""
    },
}

