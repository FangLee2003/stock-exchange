export interface IUserProfile {
    email?: string;
    name?: string;
    phone?: string;
    phoneNumber?: string;
    country?: string;
    city?: string;
    district?: string;
    address?: string;
    identifyName?: string;
    identifyNumber?: string;
    issuePlace?: string;
    issueDate?: string;
    frontIdentityImage?: string;
    behideIdentityImage?: string;
    verifyIdentity?: string;
    bankAccountLists?: Array<any>;
    usdtAccountLists?: Array<any>
}

export interface IUserBasic {
    id: string;
    name: string;
    phoneNumber: string;
    email: string;
    verifyOTP: null;
    requestIb: "INIT" | string;
    isAdmin: 0 | 1 | any;
    linkAvatar: null;
    createdDate: string;
    updatedDate: null | string;
    accountTransactions: null | Array<any>
}

export interface IBankAccount {
    accountName?: string;
    bankName?: string;
    accountNumber?: string;
    typeBankAccount?: string;
    addressDigitalCurrency?: string;
    networkDigitalCurrency?: string;
    qrCodeDigital?: string;
}

export interface IUploadAvatarPayload {
    url: string
}

export interface IChangePasswordPayload {
    email: string,
    password: string,
    currentPassword?: string,
    type: string,
    confirmPassword: string
}
