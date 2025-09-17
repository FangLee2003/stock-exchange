export interface ILoginPayload {
    email: string;
    password: string;
}

export interface IForgotPasswordPayload {
    email: string;
}

export interface ResendPayload {
    email: string;
}

export interface IRegisterPayload {
    userName: string;
    email: string;
    phone: string;
    password: string;
    confirmPassword: string;
    referral_code?: string;
}

export interface IGenericResponse<T> {
    responseCode: string;
    messageVi: string;
    messageEn: string;
    data: T;
}

export interface IVerifyOTPPayload {
    email: string;
    otp: string;
}