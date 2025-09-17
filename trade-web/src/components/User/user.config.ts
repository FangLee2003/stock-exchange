import {TypeBankAccountForm, TypeProfileTab} from "@/types/enums";

export const profile_config = {
    tabs_verify_kyc: [
        {
            id: "userInformation",
            key: "user.profile.userInformation"
        },
        {
            id: "accountInformation",
            key: "user.profile.accountInformation"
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

